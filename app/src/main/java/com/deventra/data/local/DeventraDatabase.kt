package com.deventra.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Database lokal Room milik Deventra (file `deventra.db` di penyimpanan internal aplikasi).
 * Saat ini berisi satu tabel: [TicketEntity] (`cached_tickets`).
 *
 * Bila struktur tabel berubah, [version] harus dinaikkan dan migrasi disiapkan.
 */
@Database(entities = [TicketEntity::class], version = 1, exportSchema = false)
abstract class DeventraDatabase : RoomDatabase() {

    abstract fun ticketDao(): TicketDao

    companion object {
        private const val FILE_NAME = "deventra.db"

        @Volatile
        private var instance: DeventraDatabase? = null

        /** Satu objek database untuk seluruh aplikasi (membuka database itu mahal). */
        fun get(context: Context): DeventraDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DeventraDatabase::class.java,
                    FILE_NAME
                ).build().also { instance = it }
            }
    }
}
