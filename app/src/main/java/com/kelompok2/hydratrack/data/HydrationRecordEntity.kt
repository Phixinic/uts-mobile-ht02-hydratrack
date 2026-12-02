
package com.kelompok2.hydratrack.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hydration_records")
data class HydrationRecordEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val tanggal: String,

    val waktu: String,

    val jumlahMl: Int,

    val jenisMinuman: String,

    val targetPribadi: Int,

    val catatan: String = ""
)
