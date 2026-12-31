package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ProjectEntity
import com.example.data.model.SavedAssetEntity

@Database(
    entities = [ProjectEntity::class, SavedAssetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MarketMindDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun savedAssetDao(): SavedAssetDao

    companion object {
        @Volatile
        private var INSTANCE: MarketMindDatabase? = null

        fun getInstance(context: Context): MarketMindDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MarketMindDatabase::class.java,
                    "marketmind_studio.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
