package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PersonalProfile::class,
        PieceItem::class,
        WorkLog::class,
        AdjustmentRecord::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FactoryDatabase : RoomDatabase() {
    abstract fun factoryDao(): FactoryDao

    companion object {
        @Volatile
        private var INSTANCE: FactoryDatabase? = null

        fun getInstance(context: Context): FactoryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FactoryDatabase::class.java,
                    "gongjitong_personal.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
