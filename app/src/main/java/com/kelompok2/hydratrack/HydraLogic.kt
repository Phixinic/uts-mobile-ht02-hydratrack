package com.kelompok2.hydratrack

object HydraRules {
    const val MIN_ML = 1
    const val MAX_ML = 2000
    const val MIN_TARGET = 500
    const val MAX_TARGET = 5000
}

val daftarJenisMinuman = listOf("Air putih", "Teh", "Jus", "Susu", "Lainnya")

fun validasiWaktu(input: String): String? {
    if (input.isBlank()) return "Waktu minum wajib diisi"
    val formatJam = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
    if (!formatJam.matches(input.trim())) return "Format waktu harus JJ:MM, contoh 08:30"
    return null
}

fun validasiJumlah(input: String): String? {
    if (input.isBlank()) return "Jumlah air wajib diisi"
    val angka = input.trim().toIntOrNull() ?: return "Jumlah harus berupa angka bulat"
    if (angka < HydraRules.MIN_ML) return "Jumlah harus lebih dari 0 mL"
    if (angka > HydraRules.MAX_ML) return "Maksimal ${HydraRules.MAX_ML} mL per catatan"
    return null
}

fun validasiJenis(jenis: String): String? {
    return if (jenis.isBlank()) "Pilih jenis minuman" else null
}

fun validasiTarget(input: String): String? {
    if (input.isBlank()) return "Target harian wajib diisi"
    val angka = input.trim().toIntOrNull() ?: return "Target harus berupa angka bulat"
    if (angka < HydraRules.MIN_TARGET || angka > HydraRules.MAX_TARGET) {
        return "Target harus antara ${HydraRules.MIN_TARGET}–${HydraRules.MAX_TARGET} mL"
    }
    return null
}

// PERHITUNGAN & RINGKASAN

fun hitungTotal(daftar: List<CatatanMinum>): Int {
    return daftar.sumOf { it.jumlahMl }
}

fun hitungProgres(total: Int, target: Int): Int {
    if (target <= 0) return 0
    return total * 100 / target
}

fun pesanProgres(persen: Int): String {
    return when {
        persen == 0 -> "Belum ada catatan minum. Yuk mulai minum!"
        persen < 50 -> "Masih jauh dari target, jangan lupa minum ya."
        persen < 100 -> "Sudah lebih dari setengah target, lanjutkan!"
        else -> "Target pribadi hari ini tercapai! 🎉"
    }
}

fun hitungRataRata(daftar: List<CatatanMinum>): Int {
    if (daftar.isEmpty()) return 0
    return hitungTotal(daftar) / daftar.size
}

fun hitungSisa(total: Int, target: Int): Int {
    return (target - total).coerceAtLeast(0)
}

// ===== UAS: VALIDASI FORM DAN RINGKASAN DARI DATABASE =====

const val TARGET_DEFAULT = 2000
const val MAKS_CATATAN = 100

// Tanggal disimpan sebagai teks "TTTT-BB-HH" agar urutannya benar saat di-ORDER BY
fun validasiTanggal(input: String): String? {
    if (input.isBlank()) return "Tanggal wajib diisi"
    val formatTanggal = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    if (!formatTanggal.matches(input.trim())) return "Format tanggal harus TTTT-BB-HH, contoh 2026-12-08"
    val parser = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { isLenient = false }
    return try {
        parser.parse(input.trim())
        null
    } catch (e: java.text.ParseException) {
        "Tanggal tidak ada di kalender"
    }
}

fun validasiCatatan(input: String): String? {
    return if (input.length > MAKS_CATATAN) "Catatan maksimal $MAKS_CATATAN karakter" else null
}

// Isi formulir tambah/ubah. Semua berupa teks karena berasal dari TextField.
data class FormCatatan(
    val tanggal: String = "",
    val waktu: String = "",
    val jumlah: String = "",
    val jenis: String = "",
    val target: String = TARGET_DEFAULT.toString(),
    val catatan: String = ""
)

// Pesan error per kolom. null = kolom itu valid.
data class ErrorForm(
    val tanggal: String? = null,
    val waktu: String? = null,
    val jumlah: String? = null,
    val jenis: String? = null,
    val target: String? = null,
    val catatan: String? = null
) {
    val adaError: Boolean
        get() = listOf(tanggal, waktu, jumlah, jenis, target, catatan).any { it != null }
}

// Memakai ulang fungsi validasi UTS, ditambah tanggal dan catatan
fun validasiForm(form: FormCatatan): ErrorForm = ErrorForm(
    tanggal = validasiTanggal(form.tanggal),
    waktu = validasiWaktu(form.waktu),
    jumlah = validasiJumlah(form.jumlah),
    jenis = validasiJenis(form.jenis),
    target = validasiTarget(form.target),
    catatan = validasiCatatan(form.catatan)
)

// Ringkasan untuk layar Dashboard
data class RingkasanDashboard(
    val jumlahCatatan: Int = 0,          // jumlah aktivitas minum (semua data)
    val totalCairanMl: Int = 0,          // total cairan tercatat (semua data)
    val jenisTerbanyak: String = "-",    // jenis minuman paling sering dicatat
    val totalHariIniMl: Int = 0,
    val aktivitasHariIni: Int = 0,
    val targetHariIniMl: Int = TARGET_DEFAULT,
    val persenTarget: Int = 0,           // persentase target pribadi hari ini
    val sisaHariIniMl: Int = TARGET_DEFAULT,
    val pesan: String = pesanProgres(0)
)

fun jenisTerbanyak(daftar: List<com.kelompok2.hydratrack.data.HydrationRecordEntity>): String {
    if (daftar.isEmpty()) return "-"
    return daftar.groupingBy { it.jenisMinuman }
        .eachCount()
        .maxBy { it.value }
        .key
}

/**
 * Menghitung seluruh ringkasan dari isi database.
 * Target hari ini = target pada catatan TERAKHIR hari ini,
 * karena target disimpan per catatan sesuai Entity HT-02.
 */
fun buatRingkasan(
    daftar: List<com.kelompok2.hydratrack.data.HydrationRecordEntity>,
    hariIni: String
): RingkasanDashboard {
    val catatanHariIni = daftar.filter { it.tanggal == hariIni }
    val totalHariIni = catatanHariIni.sumOf { it.jumlahMl }
    val target = catatanHariIni
        .maxWithOrNull(compareBy({ it.waktu }, { it.id }))
        ?.targetPribadi ?: TARGET_DEFAULT
    val persen = hitungProgres(totalHariIni, target)

    return RingkasanDashboard(
        jumlahCatatan = daftar.size,
        totalCairanMl = daftar.sumOf { it.jumlahMl },
        jenisTerbanyak = jenisTerbanyak(daftar),
        totalHariIniMl = totalHariIni,
        aktivitasHariIni = catatanHariIni.size,
        targetHariIniMl = target,
        persenTarget = persen,
        sisaHariIniMl = hitungSisa(totalHariIni, target),
        pesan = pesanProgres(persen)
    )
}
