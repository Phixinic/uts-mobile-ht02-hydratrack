package com.kelompok2.hydratrack.viewmodel

import android.app.Application
import android.database.sqlite.SQLiteException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok2.hydratrack.ErrorForm
import com.kelompok2.hydratrack.FormCatatan
import com.kelompok2.hydratrack.RingkasanDashboard
import com.kelompok2.hydratrack.TARGET_DEFAULT
import com.kelompok2.hydratrack.UrutanRiwayat
import com.kelompok2.hydratrack.urutkanCatatan
import com.kelompok2.hydratrack.buatRingkasan
import com.kelompok2.hydratrack.buatDataSimulasi
import com.kelompok2.hydratrack.data.AppDatabase
import com.kelompok2.hydratrack.data.HydrationRecordEntity
import com.kelompok2.hydratrack.data.HydrationRepository
import com.kelompok2.hydratrack.validasiForm
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Filter yang sedang aktif di layar Riwayat. null = tidak difilter.
data class FilterRiwayat(
    val tanggal: String? = null,
    val jenis: String? = null
) {
    val aktif: Boolean get() = tanggal != null || jenis != null
}

/**
 * Satu ViewModel dipakai bersama oleh keempat layar.
 * Layar hanya membaca StateFlow dan memanggil fungsi di sini,
 * tidak pernah menyentuh Room secara langsung.
 */
class HydrationViewModel(application: Application, accountUid: String?) : AndroidViewModel(application) {

    // Konstruktor lama tetap tersedia untuk pengujian/Guest.
    constructor(application: Application) : this(application, null)

    private val repository =
        HydrationRepository(AppDatabase.getDatabase(application, accountUid).hydrationDao())

    // ===== DATA UNTUK DASHBOARD =====

    val semuaCatatan: StateFlow<List<HydrationRecordEntity>> =
        repository.semuaCatatan
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Dihitung ulang otomatis setiap kali isi database berubah
    val ringkasan: StateFlow<RingkasanDashboard> =
        repository.semuaCatatan
            .map { buatRingkasan(it, tanggalHariIni()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RingkasanDashboard())

    // ===== DATA UNTUK RIWAYAT + FILTER =====

    private val _filter = MutableStateFlow(FilterRiwayat())
    val filter: StateFlow<FilterRiwayat> = _filter.asStateFlow()

    private val _urutan = MutableStateFlow(UrutanRiwayat.TERBARU)
    val urutan: StateFlow<UrutanRiwayat> = _urutan.asStateFlow()

    // Setiap filter berubah, query lama dibatalkan dan diganti query baru.
    // Hasilnya lalu diurutkan sesuai pilihan urutan (tanpa query ulang).
    @OptIn(ExperimentalCoroutinesApi::class)
    val riwayat: StateFlow<List<HydrationRecordEntity>> =
        _filter
            .flatMapLatest { f -> repository.catatanTersaring(f.tanggal, f.jenis) }
            .combine(_urutan) { daftar, u -> urutkanCatatan(daftar, u) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun aturUrutan(urutan: UrutanRiwayat) {
        _urutan.value = urutan
    }

    fun aturFilterTanggal(tanggal: String?) {
        _filter.value = _filter.value.copy(tanggal = tanggal?.takeIf { it.isNotBlank() })
    }

    fun aturFilterJenis(jenis: String?) {
        _filter.value = _filter.value.copy(jenis = jenis?.takeIf { it.isNotBlank() })
    }

    fun hapusFilter() {
        _filter.value = FilterRiwayat()
    }

    // ===== DATA UNTUK DETAIL DAN FORM UBAH =====

    fun catatanById(id: Int): Flow<HydrationRecordEntity?> = repository.catatanById(id)

    // ===== PESAN HASIL OPERASI (untuk Snackbar) =====

    private val _pesan = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val pesan: SharedFlow<String> = _pesan.asSharedFlow()

    // ===== FORM TAMBAH / UBAH =====

    // Isi awal form tambah: tanggal dan jam sekarang, target dari catatan terakhir
    fun formBaru(): FormCatatan = FormCatatan(
        tanggal = tanggalHariIni(),
        waktu = jamSekarang(),
        target = (semuaCatatan.value.firstOrNull()?.targetPribadi ?: TARGET_DEFAULT).toString()
    )

    // Isi awal form ubah: data lama dari database
    fun formDari(catatan: HydrationRecordEntity): FormCatatan = FormCatatan(
        tanggal = catatan.tanggal,
        waktu = catatan.waktu,
        jumlah = catatan.jumlahMl.toString(),
        jenis = catatan.jenisMinuman,
        target = catatan.targetPribadi.toString(),
        catatan = catatan.catatan
    )

    /**
     * Validasi lalu simpan.
     * id = 0  -> CREATE (catatan baru)
     * id > 0  -> UPDATE (catatan dengan id tersebut)
     * Mengembalikan ErrorForm. Jika tidak ada error, data disimpan
     * dan selesai() dipanggil, misalnya untuk kembali ke layar sebelumnya.
     */
    fun simpan(id: Int, form: FormCatatan, selesai: () -> Unit = {}): ErrorForm {
        val error = validasiForm(form)
        if (error.adaError) return error

        val catatan = HydrationRecordEntity(
            id = id,
            tanggal = form.tanggal.trim(),
            waktu = form.waktu.trim(),
            jumlahMl = form.jumlah.trim().toInt(),
            jenisMinuman = form.jenis,
            targetPribadi = form.target.trim().toInt(),
            catatan = form.catatan.trim()
        )

        viewModelScope.launch {
            try {
                if (id == 0) {
                    repository.tambah(catatan)
                    _pesan.emit("Catatan berhasil disimpan")
                } else {
                    repository.ubah(catatan)
                    _pesan.emit("Perubahan berhasil disimpan")
                }
                selesai()
            } catch (e: SQLiteException) {
                _pesan.emit("Gagal menyimpan catatan")
            }
        }
        return error
    }

    // DELETE: dipanggil SETELAH pengguna menekan "Hapus" di dialog konfirmasi
    fun hapus(catatan: HydrationRecordEntity, selesai: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.hapus(catatan)
                _pesan.emit("Catatan berhasil dihapus")
                selesai()
            } catch (e: SQLiteException) {
                _pesan.emit("Gagal menghapus catatan")
            }
        }
    }

    // DATA SIMULASI: menambah catatan contoh 7 hari terakhir untuk demo.
    // Data lama tidak dihapus; semua id = 0 sehingga Room membuat id baru.
    fun isiDataSimulasi(selesai: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val data = buatDataSimulasi(tanggalHariIni())
                data.forEach { repository.tambah(it) }
                _pesan.emit("${data.size} catatan contoh berhasil ditambahkan")
                selesai()
            } catch (e: SQLiteException) {
                _pesan.emit("Gagal menambahkan data simulasi")
            }
        }
    }

    companion object {
        fun tanggalHariIni(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun jamSekarang(): String =
            SimpleDateFormat("HH:mm", Locale.US).format(Date())
    }
}
