
package com.kelompok2.hydratrack.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HydrationDao {

    // CREATE: Menambahkan catatan minum
    @Insert
    suspend fun insert(record: HydrationRecordEntity): Long

    // READ: Menampilkan seluruh catatan
    @Query("""
        SELECT * FROM hydration_records
        ORDER BY tanggal DESC, waktu DESC, id DESC
    """)
    fun getAllRecords(): Flow<List<HydrationRecordEntity>>

    // READ: Menampilkan catatan berdasarkan ID
    @Query("""
        SELECT * FROM hydration_records
        WHERE id = :id
    """)
    fun getRecordById(id: Int): Flow<HydrationRecordEntity?>

    // UPDATE: Mengubah catatan minum
    @Update
    suspend fun update(record: HydrationRecordEntity): Int

    // DELETE: Menghapus catatan minum
    @Delete
    suspend fun delete(record: HydrationRecordEntity): Int

    // FILTER: Berdasarkan tanggal
    @Query("""
        SELECT * FROM hydration_records
        WHERE tanggal = :tanggal
        ORDER BY waktu DESC, id DESC
    """)
    fun getRecordsByDate(
        tanggal: String
    ): Flow<List<HydrationRecordEntity>>

    // FILTER: Berdasarkan jenis minuman
    @Query("""
        SELECT * FROM hydration_records
        WHERE jenisMinuman = :jenisMinuman
        ORDER BY tanggal DESC, waktu DESC, id DESC
    """)
    fun getRecordsByDrinkType(
        jenisMinuman: String
    ): Flow<List<HydrationRecordEntity>>

    // FILTER: Berdasarkan tanggal dan jenis minuman
    @Query("""
        SELECT * FROM hydration_records
        WHERE tanggal = :tanggal
        AND jenisMinuman = :jenisMinuman
        ORDER BY waktu DESC, id DESC
    """)
    fun getFilteredRecords(
        tanggal: String,
        jenisMinuman: String
    ): Flow<List<HydrationRecordEntity>>
}
