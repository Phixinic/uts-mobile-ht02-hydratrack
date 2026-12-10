package com.kelompok2.hydratrack

import com.kelompok2.hydratrack.data.HydrationRecordEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Data contoh untuk demo dan pengujian: 7 hari terakhir (termasuk hari ini),
 * 2-4 catatan per hari dengan jenis minuman yang bervariasi.
 * Fungsi murni (tanpa Room), jadi bisa diuji di komputer.
 * Semua id = 0 supaya Room membuat id baru, data lama tidak tertimpa.
 */
fun buatDataSimulasi(hariIni: String, target: Int = TARGET_DEFAULT): List<HydrationRecordEntity> {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    val kalender = Calendar.getInstance().apply { time = format.parse(hariIni)!! }

    // Pola per hari: (waktu, jumlah mL, jenis, catatan). Hari ke-0 = 6 hari lalu.
    val pola = listOf(
        listOf(Triple("06:30", 250, "Air putih") to "Bangun tidur", Triple("12:15", 330, "Teh") to "Habis makan", Triple("19:00", 500, "Air putih") to ""),
        listOf(Triple("07:00", 200, "Susu") to "Sarapan", Triple("13:00", 600, "Air putih") to "Cuaca panas"),
        listOf(Triple("06:45", 300, "Air putih") to "", Triple("10:30", 250, "Jus") to "", Triple("16:00", 500, "Air putih") to "Setelah olahraga", Triple("21:00", 200, "Teh") to "Sebelum tidur"),
        listOf(Triple("08:00", 250, "Air putih") to "", Triple("14:30", 330, "Lainnya") to "Kopi susu"),
        listOf(Triple("06:30", 500, "Air putih") to "Bangun tidur", Triple("12:00", 250, "Jus") to "", Triple("18:30", 600, "Air putih") to ""),
        listOf(Triple("07:15", 250, "Teh") to "", Triple("11:00", 500, "Air putih") to "", Triple("15:45", 200, "Susu") to ""),
        listOf(Triple("06:40", 300, "Air putih") to "Bangun tidur", Triple("09:30", 250, "Teh") to "", Triple("12:30", 500, "Air putih") to "Habis makan")
    )

    kalender.add(Calendar.DAY_OF_MONTH, -(pola.size - 1))
    val hasil = mutableListOf<HydrationRecordEntity>()
    for (hari in pola) {
        val tanggal = format.format(kalender.time)
        for ((isi, catatan) in hari) {
            val (waktu, jumlah, jenis) = isi
            hasil += HydrationRecordEntity(
                id = 0,
                tanggal = tanggal,
                waktu = waktu,
                jumlahMl = jumlah,
                jenisMinuman = jenis,
                targetPribadi = target,
                catatan = catatan
            )
        }
        kalender.add(Calendar.DAY_OF_MONTH, 1)
    }
    return hasil
}
