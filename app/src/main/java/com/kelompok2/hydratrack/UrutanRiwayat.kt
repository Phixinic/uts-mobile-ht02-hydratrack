package com.kelompok2.hydratrack

import com.kelompok2.hydratrack.data.HydrationRecordEntity

/** Pilihan urutan daftar di layar Riwayat. */
enum class UrutanRiwayat(val label: String) {
    TERBARU("Terbaru"),
    TERLAMA("Terlama"),
    VOLUME("Volume terbesar")
}

/**
 * Mengurutkan catatan tanpa query baru ke Room.
 * Tanggal (yyyy-MM-dd) dan waktu (HH:mm) aman dibandingkan sebagai teks
 * karena formatnya tetap. Id dipakai sebagai penentu jika waktunya sama.
 */
fun urutkanCatatan(
    daftar: List<HydrationRecordEntity>,
    urutan: UrutanRiwayat
): List<HydrationRecordEntity> {
    val terlamaDulu = compareBy<HydrationRecordEntity>({ it.tanggal }, { it.waktu }, { it.id })
    return when (urutan) {
        UrutanRiwayat.TERBARU -> daftar.sortedWith(terlamaDulu.reversed())
        UrutanRiwayat.TERLAMA -> daftar.sortedWith(terlamaDulu)
        UrutanRiwayat.VOLUME -> daftar.sortedWith(
            compareByDescending<HydrationRecordEntity> { it.jumlahMl }.then(terlamaDulu.reversed())
        )
    }
}
