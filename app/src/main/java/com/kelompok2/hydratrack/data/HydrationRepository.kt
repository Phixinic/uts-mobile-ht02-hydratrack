package com.kelompok2.hydratrack.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository: satu pintu antara ViewModel dan Room.
 * Layar tidak pernah memanggil DAO secara langsung, semuanya lewat sini.
 */
class HydrationRepository(private val dao: HydrationDao) {

    // READ: seluruh catatan, terbaru di atas (urutan diatur di query DAO)
    val semuaCatatan: Flow<List<HydrationRecordEntity>> = dao.getAllRecords()

    // READ: satu catatan berdasarkan ID (untuk layar Detail dan Form Ubah)
    fun catatanById(id: Int): Flow<HydrationRecordEntity?> = dao.getRecordById(id)

    // FILTER: memilih query DAO yang sesuai dengan filter yang aktif
    fun catatanTersaring(tanggal: String?, jenis: String?): Flow<List<HydrationRecordEntity>> {
        return when {
            tanggal != null && jenis != null -> dao.getFilteredRecords(tanggal, jenis)
            tanggal != null -> dao.getRecordsByDate(tanggal)
            jenis != null -> dao.getRecordsByDrinkType(jenis)
            else -> dao.getAllRecords()
        }
    }

    // CREATE
    suspend fun tambah(catatan: HydrationRecordEntity): Long = dao.insert(catatan)

    // UPDATE
    suspend fun ubah(catatan: HydrationRecordEntity): Int = dao.update(catatan)

    // DELETE
    suspend fun hapus(catatan: HydrationRecordEntity): Int = dao.delete(catatan)
}
