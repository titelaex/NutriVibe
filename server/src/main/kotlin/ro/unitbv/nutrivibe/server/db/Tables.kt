package ro.unitbv.nutrivibe.server.db

import org.jetbrains.exposed.v1.core.Table

/** Profilul fiecarui utilizator. Cheia primara este uid-ul din Firebase Auth. */
object ProfilesTable : Table("profiles") {
    val uid = varchar("uid", 128)
    val firstName = varchar("first_name", 100)
    val lastName = varchar("last_name", 100)
    val age = integer("age")
    val gender = varchar("gender", 20)
    val height = float("height")
    val weight = float("weight")
    val activityLevel = varchar("activity_level", 40)
    val workoutsPerWeek = integer("workouts_per_week")
    val goal = varchar("goal", 40)
    val goalRhythm = float("goal_rhythm")
    val bodyType = varchar("body_type", 20)
    val dietaryRestrictions = text("dietary_restrictions")
    val allergies = text("allergies")
    val medicalConditions = text("medical_conditions")
    val bmi = float("bmi")
    val bmr = integer("bmr")
    val tdee = integer("tdee")
    val dailyCalories = integer("daily_calories")
    val proteinGrams = integer("protein_grams")
    val carbGrams = integer("carb_grams")
    val fatGrams = integer("fat_grams")
    val fiberGrams = integer("fiber_grams")
    val calorieStreak = integer("calorie_streak")
    val lastStreakDate = varchar("last_streak_date", 20)

    override val primaryKey = PrimaryKey(uid)
}

/**
 * Mesele inregistrate de utilizator. timestamp = momentul mesei in milisecunde (epoch).
 * id-ul (UUID) este generat de aplicatie, ca o masa adaugata offline sa aiba acelasi id
 * si in Room si pe server (sincronizarea devine un simplu PUT idempotent).
 */
object MealsTable : Table("meals") {
    val id = varchar("id", 64)
    val uid = varchar("uid", 128).index()
    val name = varchar("name", 200)
    val grams = integer("grams")
    val calories = integer("calories")
    val protein = integer("protein")
    val carbs = integer("carbs")
    val fats = integer("fats")
    val type = varchar("type", 40)
    val timestamp = long("timestamp")

    override val primaryKey = PrimaryKey(id)
}

/** Retetele comunitatii. authorUid = cine a publicat-o; doar autorul o poate modifica/sterge. */
object RecipesTable : Table("recipes") {
    val id = varchar("id", 64)
    val authorUid = varchar("author_uid", 128)
    val name = varchar("name", 200)
    val calories = integer("calories")
    val protein = integer("protein")
    val carbs = integer("carbs")
    val fats = integer("fats")
    val category = varchar("category", 40)
    val ingredients = text("ingredients") // un ingredient pe linie
    val instructions = text("instructions")
    val difficulty = varchar("difficulty", 20)
    val prepTime = integer("prep_time")

    override val primaryKey = PrimaryKey(id)
}
