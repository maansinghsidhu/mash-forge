package com.northfield.mashforge.data.local

import com.northfield.mashforge.domain.model.BrewRecipe
import com.northfield.mashforge.domain.model.PresetData
import com.northfield.mashforge.domain.model.WaterIonProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class MashForgeRepository(
    private val dao: MashForgeDao,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun ensureSeeded() {
        val existingRecipes = dao.getAllRecipes()
        if (existingRecipes.isEmpty()) {
            val now = System.currentTimeMillis()
            dao.upsertRecipes(
                PresetData.starterRecipes.mapIndexed { idx, recipe ->
                    val updated = recipe.copy(updatedAtEpochMs = now - idx * 1000L)
                    RecipeEntity(
                        id = updated.id,
                        name = updated.name,
                        styleName = updated.styleName,
                        payloadJson = json.encodeToString(updated),
                        updatedAtEpochMs = updated.updatedAtEpochMs,
                        isPreset = updated.isPreset,
                    )
                },
            )
        }
        val existingWaters = dao.getAllWaterProfiles()
        if (existingWaters.isEmpty()) {
            val now = System.currentTimeMillis()
            dao.upsertWaterProfiles(
                PresetData.waterProfiles.mapIndexed { idx, profile ->
                    WaterProfileEntity(
                        id = profile.id,
                        name = profile.name,
                        calciumPpm = profile.calciumPpm,
                        magnesiumPpm = profile.magnesiumPpm,
                        sodiumPpm = profile.sodiumPpm,
                        chloridePpm = profile.chloridePpm,
                        sulfatePpm = profile.sulfatePpm,
                        bicarbonatePpm = profile.bicarbonatePpm,
                        updatedAtEpochMs = now - idx * 1000L,
                    )
                },
            )
        }
    }

    fun observeRecipes(): Flow<List<BrewRecipe>> =
        dao.observeRecipes().map { rows ->
            rows.mapNotNull { entity ->
                runCatching { json.decodeFromString<BrewRecipe>(entity.payloadJson) }.getOrNull()
            }
        }

    fun observeWaterProfiles(): Flow<List<WaterIonProfile>> =
        dao.observeWaterProfiles().map { rows ->
            rows.map {
                WaterIonProfile(
                    id = it.id,
                    name = it.name,
                    calciumPpm = it.calciumPpm,
                    magnesiumPpm = it.magnesiumPpm,
                    sodiumPpm = it.sodiumPpm,
                    chloridePpm = it.chloridePpm,
                    sulfatePpm = it.sulfatePpm,
                    bicarbonatePpm = it.bicarbonatePpm,
                )
            }
        }

    fun observeBrewSessions(): Flow<List<BrewSessionEntity>> = dao.observeBrewSessions()

    suspend fun saveRecipe(recipe: BrewRecipe) {
        val stamped = recipe.copy(updatedAtEpochMs = System.currentTimeMillis())
        dao.upsertRecipe(
            RecipeEntity(
                id = stamped.id,
                name = stamped.name,
                styleName = stamped.styleName,
                payloadJson = json.encodeToString(stamped),
                updatedAtEpochMs = stamped.updatedAtEpochMs,
                isPreset = stamped.isPreset,
            ),
        )
    }

    suspend fun deleteCustomRecipe(id: String) {
        dao.deleteCustomRecipe(id)
    }

    suspend fun saveWaterProfile(profile: WaterIonProfile) {
        dao.upsertWaterProfile(
            WaterProfileEntity(
                id = profile.id,
                name = profile.name,
                calciumPpm = profile.calciumPpm,
                magnesiumPpm = profile.magnesiumPpm,
                sodiumPpm = profile.sodiumPpm,
                chloridePpm = profile.chloridePpm,
                sulfatePpm = profile.sulfatePpm,
                bicarbonatePpm = profile.bicarbonatePpm,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun logBrewSession(session: BrewSessionEntity) {
        dao.upsertBrewSession(session)
    }

    suspend fun deleteBrewSession(id: String) {
        dao.deleteBrewSession(id)
    }

    suspend fun getAllRecipesSnapshot(): List<BrewRecipe> =
        dao.getAllRecipes().mapNotNull { runCatching { json.decodeFromString<BrewRecipe>(it.payloadJson) }.getOrNull() }

    suspend fun getAllWaterProfilesSnapshot(): List<WaterIonProfile> =
        dao.getAllWaterProfiles().map {
            WaterIonProfile(
                id = it.id,
                name = it.name,
                calciumPpm = it.calciumPpm,
                magnesiumPpm = it.magnesiumPpm,
                sodiumPpm = it.sodiumPpm,
                chloridePpm = it.chloridePpm,
                sulfatePpm = it.sulfatePpm,
                bicarbonatePpm = it.bicarbonatePpm,
            )
        }

    suspend fun getAllSessionsSnapshot(): List<BrewSessionEntity> = dao.getAllBrewSessions()
}
