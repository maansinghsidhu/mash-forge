package com.northfield.mashforge.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MashForgeDao {

    @Query("SELECT * FROM recipes ORDER BY isPreset ASC, updatedAtEpochMs DESC LIMIT 200")
    fun observeRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes ORDER BY isPreset ASC, updatedAtEpochMs DESC LIMIT 200")
    suspend fun getAllRecipes(): List<RecipeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecipe(entity: RecipeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecipes(entities: List<RecipeEntity>)

    @Query("DELETE FROM recipes WHERE id = :id AND isPreset = 0")
    suspend fun deleteCustomRecipe(id: String)

    @Query("SELECT * FROM water_profiles ORDER BY updatedAtEpochMs DESC LIMIT 100")
    fun observeWaterProfiles(): Flow<List<WaterProfileEntity>>

    @Query("SELECT * FROM water_profiles ORDER BY updatedAtEpochMs DESC LIMIT 100")
    suspend fun getAllWaterProfiles(): List<WaterProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWaterProfile(entity: WaterProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWaterProfiles(entities: List<WaterProfileEntity>)

    @Query("SELECT * FROM brew_sessions ORDER BY loggedAtEpochMs DESC LIMIT 200")
    fun observeBrewSessions(): Flow<List<BrewSessionEntity>>

    @Query("SELECT * FROM brew_sessions ORDER BY loggedAtEpochMs DESC LIMIT 200")
    suspend fun getAllBrewSessions(): List<BrewSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBrewSession(entity: BrewSessionEntity)

    @Query("DELETE FROM brew_sessions WHERE id = :id")
    suspend fun deleteBrewSession(id: String)
}
