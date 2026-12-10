package com.kelompok2.hydratrack

import com.kelompok2.hydratrack.data.HydrationRecordEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class UrutanRiwayatTest {

    private fun c(id: Int, tanggal: String, waktu: String, ml: Int) =
        HydrationRecordEntity(id, tanggal, waktu, ml, "Air putih", 2000, "")

    private val data = listOf(
        c(1, "2026-12-09", "08:00", 250),
        c(2, "2026-12-10", "07:00", 500),
        c(3, "2026-12-09", "20:00", 500),
        c(4, "2026-12-10", "07:00", 200)
    )

    @Test
    fun terbaruDulu() {
        assertEquals(listOf(4, 2, 3, 1), urutkanCatatan(data, UrutanRiwayat.TERBARU).map { it.id })
    }

    @Test
    fun terlamaDulu() {
        assertEquals(listOf(1, 3, 2, 4), urutkanCatatan(data, UrutanRiwayat.TERLAMA).map { it.id })
    }

    @Test
    fun volumeTerbesarDulu_samaVolumeYangTerbaruDulu() {
        assertEquals(listOf(2, 3, 1, 4), urutkanCatatan(data, UrutanRiwayat.VOLUME).map { it.id })
    }

    @Test
    fun daftarKosongTetapKosong() {
        assertEquals(emptyList<HydrationRecordEntity>(), urutkanCatatan(emptyList(), UrutanRiwayat.VOLUME))
    }
}
