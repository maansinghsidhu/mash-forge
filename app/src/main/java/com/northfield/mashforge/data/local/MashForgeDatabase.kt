package com.northfield.mashforge.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.util.WeakHashMap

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
        private val instances = WeakHashMap<Context, MashForgeDatabase>()

        fun getInstance(context: Context): MashForgeDatabase {
            val appContext = context.applicationContext ?: context
            return synchronized(instances) {
                instances.getOrPut(appContext) {
                    Room.databaseBuilder(
                        appContext,
                        MashForgeDatabase::class.java,
                        "mashforge.db",
                    ).build()
                }
            }
        }
    }
}
