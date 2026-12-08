package com.kelompok2.hydratrack

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kelompok2.hydratrack.data.AppDatabase
import com.kelompok2.hydratrack.data.HydrationRecordEntity
import com.kelompok2.hydratrack.data.HydrationRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Uji Room di HP/emulator tanpa perlu layar.
 * Memakai database di memori, jadi data asli di aplikasi tidak tersentuh.
 * Cara menjalankan: klik kanan file ini > Run 'HydrationRepositoryTest'.
 */
@RunWith(AndroidJUnit4::class)
class HydrationRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: HydrationRepository

    private fun contoh(
        tanggal: String = "2026-12-08",
        waktu: String = "08:00",
        jumlah: Int = 250,
        jenis: String = "Air putih"
    ) = HydrationRecordEntity(
        tanggal = tanggal,
        waktu = waktu,
        jumlahMl = jumlah,
        jenisMinuman = jenis,
        targetPribadi = 2000,
        catatan = "data uji"
    )

    @Before
    fun buatDatabase() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        repo = HydrationRepository(db.hydrationDao())
    }

    @After
    fun tutupDatabase() {
        db.close()
    }

    @Test
    fun create_lalu_readAll() = runBlocking {
        repo.tambah(contoh(waktu = "08:00"))
        repo.tambah(contoh(waktu = "12:00", jumlah = 300))

        val semua = repo.semuaCatatan.first()
        assertEquals(2, semua.size)
        assertEquals("12:00", semua[0].waktu) // terbaru di atas
    }

    @Test
    fun readById_mengembalikan_data_yang_benar() = runBlocking {
        val id = repo.tambah(contoh(jumlah = 450)).toInt()

        val hasil = repo.catatanById(id).first()
        assertEquals(450, hasil?.jumlahMl)
    }

    @Test
    fun update_mengubah_data() = runBlocking {
        val id = repo.tambah(contoh(jumlah = 250)).toInt()
        val lama = repo.catatanById(id).first()!!

        repo.ubah(lama.copy(jumlahMl = 500, jenisMinuman = "Teh"))

        val baru = repo.catatanById(id).first()
        assertEquals(500, baru?.jumlahMl)
        assertEquals("Teh", baru?.jenisMinuman)
    }

    @Test
    fun delete_menghapus_data() = runBlocking {
        val id = repo.tambah(contoh()).toInt()
        val data = repo.catatanById(id).first()!!

        repo.hapus(data)

        assertNull(repo.catatanById(id).first())
        assertEquals(0, repo.semuaCatatan.first().size)
    }

    @Test
    fun filter_tanggal_dan_jenis() = runBlocking {
        repo.tambah(contoh(tanggal = "2026-12-08", jenis = "Air putih"))
        repo.tambah(contoh(tanggal = "2026-12-08", jenis = "Teh"))
        repo.tambah(contoh(tanggal = "2026-12-09", jenis = "Air putih"))

        assertEquals(2, repo.catatanTersaring("2026-12-08", null).first().size)
        assertEquals(2, repo.catatanTersaring(null, "Air putih").first().size)
        assertEquals(1, repo.catatanTersaring("2026-12-08", "Teh").first().size)
        assertEquals(3, repo.catatanTersaring(null, null).first().size)
    }

    @Test
    fun ringkasan_dari_database() = runBlocking {
        repo.tambah(contoh(waktu = "07:00", jumlah = 250, jenis = "Air putih"))
        repo.tambah(contoh(waktu = "12:00", jumlah = 300, jenis = "Teh"))
        repo.tambah(contoh(waktu = "16:00", jumlah = 500, jenis = "Air putih"))

        val r = buatRingkasan(repo.semuaCatatan.first(), "2026-12-08")
        assertEquals(3, r.jumlahCatatan)
        assertEquals(1050, r.totalCairanMl)
        assertEquals("Air putih", r.jenisTerbanyak)
        assertEquals(52, r.persenTarget)
    }
}
