package com.unitbv.fmi.fitnessapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.unitbv.fmi.fitnessapp.data.local.dao.MealDao
import com.unitbv.fmi.fitnessapp.data.local.dao.ProfileDao
import com.unitbv.fmi.fitnessapp.data.local.dao.RecipeDao
import com.unitbv.fmi.fitnessapp.data.local.dao.WorkoutDao
import com.unitbv.fmi.fitnessapp.data.local.entity.MealEntity
import com.unitbv.fmi.fitnessapp.data.local.entity.ProfileEntity
import com.unitbv.fmi.fitnessapp.data.local.entity.RecipeEntity
import com.unitbv.fmi.fitnessapp.data.local.entity.WorkoutEntity

/**
 * Baza de date Room a aplicatiei = sursa unica de adevar pe telefon (offline-first).
 * @Database listeaza entitatile (tabelele) si versiunea schemei. Implementarea
 * (AppDatabase_Impl) este generata de KSP la compilare.
 */
@Database(
    entities = [MealEntity::class, RecipeEntity::class, WorkoutEntity::class, ProfileEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mealDao(): MealDao
    abstract fun recipeDao(): RecipeDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun profileDao(): ProfileDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "nutrivibe.db")
                // datele sunt doar cache local (sursa de adevar finala e serverul),
                // deci la o schimbare de schema e sigur sa recream baza
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
