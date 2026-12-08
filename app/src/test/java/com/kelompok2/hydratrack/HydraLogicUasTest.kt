package com.kelompok2.hydratrack

import com.kelompok2.hydratrack.data.HydrationRecordEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji logika validasi dan ringkasan di komputer (tanpa HP).
 * Cara menjalankan: klik kanan file ini > Run 'HydraLogicUasTest'.
 */
class HydraLogicUasTest {

    private val formValid = FormCatatan(
        tanggal = "2026-12-08",
        waktu = "08:30",
        jumlah = "250",
        jenis = "Air putih",
        target = "2000",
        catatan = ""
    )

    @Test
    fun form_valid_tidak_ada_error() {
        assertFalse(validasiForm(formValid).adaError)
    }

    @Test
    fun form_kosong_ditolak() {
        val e = validasiForm(FormCatatan(target = ""))
        assertTrue(e.adaError)
        assertNotNull(e.tanggal)
        assertNotNull(e.waktu)
        assertNotNull(e.jumlah)
        assertNotNull(e.jenis)
        assertNotNull(e.target)
    }

    @Test
    fun jumlah_huruf_negatif_dan_berlebih_ditolak() {
        assertNotNull(validasiForm(formValid.copy(jumlah = "abc")).jumlah)
        assertNotNull(validasiForm(formValid.copy(jumlah = "-100")).jumlah)
        assertNotNull(validasiForm(formValid.copy(jumlah = "3000")).jumlah)
    }

    @Test
    fun tanggal_salah_ditolak() {
        assertNotNull(validasiTanggal("08-12-2026"))
        assertNotNull(validasiTanggal("2026-02-31"))
        assertEquals(null, validasiTanggal("2026-12-08"))
    }

    @Test
    fun catatan_lebih_dari_100_karakter_ditolak() {
        assertNotNull(validasiForm(formValid.copy(catatan = "a".repeat(101))).catatan)
    }

    private fun e(id: Int, tgl: String, jam: String, ml: Int, jenis: String, target: Int = 2000) =
        HydrationRecordEntity(id, tgl, jam, ml, jenis, target, "")

    @Test
    fun ringkasan_memakai_target_catatan_terakhir_hari_ini() {
        val data = listOf(
            e(1, "2026-12-08", "07:00", 500, "Air putih", target = 2000),
            e(2, "2026-12-08", "12:00", 500, "Teh", target = 1000),
            e(3, "2026-12-07", "09:00", 700, "Air putih")
        )
        val r = buatRingkasan(data, "2026-12-08")

        assertEquals(3, r.jumlahCatatan)
        assertEquals(1700, r.totalCairanMl)
        assertEquals("Air putih", r.jenisTerbanyak)
        assertEquals(1000, r.totalHariIniMl)
        assertEquals(1000, r.targetHariIniMl)
        assertEquals(100, r.persenTarget)
        assertEquals(0, r.sisaHariIniMl)
    }

    @Test
    fun ringkasan_database_kosong() {
        val r = buatRingkasan(emptyList(), "2026-12-08")
        assertEquals(0, r.jumlahCatatan)
        assertEquals("-", r.jenisTerbanyak)
        assertEquals(TARGET_DEFAULT, r.targetHariIniMl)
    }
}
