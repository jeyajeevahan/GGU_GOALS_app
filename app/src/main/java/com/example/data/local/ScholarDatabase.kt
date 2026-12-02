package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [OpportunityEntity::class, PortalStatusEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ScholarDatabase : RoomDatabase() {
    abstract fun opportunityDao(): OpportunityDao

    companion object {
        @Volatile
        private var INSTANCE: ScholarDatabase? = null

        fun getInstance(context: Context): ScholarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ScholarDatabase::class.java,
                    "scholar_pulse_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
