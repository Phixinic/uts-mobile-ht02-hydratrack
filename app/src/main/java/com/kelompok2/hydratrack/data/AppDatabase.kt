package com.kelompok2.hydratrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.security.MessageDigest

@Database(entities = [HydrationRecordEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun hydrationDao(): HydrationDao

    companion object {
        private val instances = mutableMapOf<String, AppDatabase>()

        // null = database lokal lama (Guest). Akun Firebase punya file sendiri.
        fun databaseName(uid: String?): String {
            if (uid == null) return "hydratrack_database"
            require(uid.isNotBlank())
            val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray(Charsets.UTF_8))
            val hex = digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
            return "hydratrack_account_$hex"
        }

        fun getDatabase(context: Context, uid: String? = null): AppDatabase = synchronized(this) {
            val name = databaseName(uid)
            instances.getOrPut(name) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, name).build()
            }
        }
    }
}
