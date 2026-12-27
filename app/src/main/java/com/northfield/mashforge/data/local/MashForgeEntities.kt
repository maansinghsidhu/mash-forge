package com.northfield.mashforge.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val styleName: String,
    val payloadJson: String,
    val updatedAtEpochMs: Long,
    val isPreset: Boolean,
)

@Entity(tableName = "water_profiles")
data class WaterProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val calciumPpm: Double,
    val magnesiumPpm: Double,
    val sodiumPpm: Double,
    val chloridePpm: Double,
    val sulfatePpm: Double,
    val bicarbonatePpm: Double,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "brew_sessions")
data class BrewSessionEntity(
    @PrimaryKey val id: String,
    val recipeId: String,
    val recipeName: String,
    val originalGravitySg: Double,
    val correctedFinalGravitySg: Double,
    val abvPercent: Double,
    val predictedMashPh: Double,
    val moreySrm: Double,
    val notes: String,
    val loggedAtEpochMs: Long,
)
