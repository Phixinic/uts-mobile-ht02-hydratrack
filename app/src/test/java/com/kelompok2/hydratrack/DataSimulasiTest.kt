package com.kelompok2.hydratrack

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Memastikan data simulasi selalu lolos validasi form yang sama dengan input pengguna. */
class DataSimulasiTest {

    private val data = buatDataSimulasi("2026-12-11")

    @Test
    fun mencakupTujuhHariSampaiHariIni() {
        val tanggal = data.map { it.tanggal }.distinct().sorted()
        assertEquals(7, tanggal.size)
        assertEquals("2026-12-05", tanggal.first())
        assertEquals("2026-12-11", tanggal.last())
    }

    @Test
    fun melewatiPergantianBulan() {
        val tanggal = buatDataSimulasi("2027-01-02").map { it.tanggal }.distinct().sorted()
        assertEquals("2026-12-27", tanggal.first())
        assertEquals("2027-01-02", tanggal.last())
    }

    @Test
    fun semuaCatatanLolosValidasi() {
        data.forEach {
            val form = FormCatatan(it.tanggal, it.waktu, it.jumlahMl.toString(), it.jenisMinuman, it.targetPribadi.toString(), it.catatan)
            assertTrue("Tidak valid: $it", !validasiForm(form).adaError)
            assertEquals(0, it.id)
        }
    }

    @Test
    fun semuaJenisMinumanTerpakai() {
        assertTrue(data.map { it.jenisMinuman }.toSet().containsAll(daftarJenisMinuman))
    }

    @Test
    fun ringkasanHariIniTerisi() {
        val r = buatRingkasan(data, "2026-12-11")
        assertEquals(3, r.aktivitasHariIni)
        assertEquals(1050, r.totalHariIniMl)
    }
}
