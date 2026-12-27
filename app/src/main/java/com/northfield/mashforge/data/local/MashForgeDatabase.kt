package com.northfield.mashforge.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RecipeEntity::class,
        WaterProfileEntity::class,
        BrewSessionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class MashForgeDatabase : RoomDatabase() {
    abstract fun mashForgeDao(): MashForgeDao

    companion object {
        @Volatile
        private var instance: MashForgeDatabase? = null

        fun getInstance(context: Context): MashForgeDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MashForgeDatabase::class.java,
                    "mashforge.db",
                ).build().also { instance = it }
            }
        }
    }
}
