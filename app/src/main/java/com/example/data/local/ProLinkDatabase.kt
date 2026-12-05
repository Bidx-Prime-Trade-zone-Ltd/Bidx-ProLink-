package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        DirectoryProfessionalEntity::class,
        PortfolioPhotoEntity::class,
        ReviewRecordEntity::class,
        ProfileChangeRequestEntity::class,
        WorkRequestEntity::class,
        WorkMessageEntity::class,
        WorkInvoiceEntity::class,
        SupportMessageEntity::class,
        SupportTicketEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ProLinkDatabase : RoomDatabase() {
    abstract fun dao(): ProLinkDao

    companion object {
        @Volatile
        private var INSTANCE: ProLinkDatabase? = null

        fun getInstance(context: Context): ProLinkDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ProLinkDatabase::class.java,
                    "bidx_prolink_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
