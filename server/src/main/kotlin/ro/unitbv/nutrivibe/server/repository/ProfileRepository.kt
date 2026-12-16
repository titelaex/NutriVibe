package ro.unitbv.nutrivibe.server.repository

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert
import ro.unitbv.nutrivibe.server.db.ProfilesTable
import ro.unitbv.nutrivibe.server.db.dbQuery
import ro.unitbv.nutrivibe.server.model.ProfileDto

class ProfileRepository(private val db: Database) {

    suspend fun get(uid: String): ProfileDto? = dbQuery(db) {
        ProfilesTable.selectAll().where { ProfilesTable.uid eq uid }.singleOrNull()?.toProfile()
    }

    /** Insereaza sau actualizeaza (upsert) profilul utilizatorului. */
    suspend fun save(uid: String, p: ProfileDto): ProfileDto = dbQuery(db) {
        ProfilesTable.upsert {
            it[ProfilesTable.uid] = uid
            it[firstName] = p.firstName
            it[lastName] = p.lastName
            it[age] = p.age
            it[gender] = p.gender
            it[height] = p.height
            it[weight] = p.weight
            it[activityLevel] = p.activityLevel
            it[workoutsPerWeek] = p.workoutsPerWeek
            it[goal] = p.goal
            it[goalRhythm] = p.goalRhythm
            it[bodyType] = p.bodyType
            it[dietaryRestrictions] = p.dietaryRestrictions
            it[allergies] = p.allergies
            it[medicalConditions] = p.medicalConditions
            it[bmi] = p.bmi
            it[bmr] = p.bmr
            it[tdee] = p.tdee
            it[dailyCalories] = p.dailyCalories
            it[proteinGrams] = p.proteinGrams
            it[carbGrams] = p.carbGrams
            it[fatGrams] = p.fatGrams
            it[fiberGrams] = p.fiberGrams
            it[calorieStreak] = p.calorieStreak
            it[lastStreakDate] = p.lastStreakDate
        }
        p
    }

    private fun ResultRow.toProfile() = ProfileDto(
        firstName = this[ProfilesTable.firstName],
        lastName = this[ProfilesTable.lastName],
        age = this[ProfilesTable.age],
        gender = this[ProfilesTable.gender],
        height = this[ProfilesTable.height],
        weight = this[ProfilesTable.weight],
        activityLevel = this[ProfilesTable.activityLevel],
        workoutsPerWeek = this[ProfilesTable.workoutsPerWeek],
        goal = this[ProfilesTable.goal],
        goalRhythm = this[ProfilesTable.goalRhythm],
        bodyType = this[ProfilesTable.bodyType],
        dietaryRestrictions = this[ProfilesTable.dietaryRestrictions],
        allergies = this[ProfilesTable.allergies],
        medicalConditions = this[ProfilesTable.medicalConditions],
        bmi = this[ProfilesTable.bmi],
        bmr = this[ProfilesTable.bmr],
        tdee = this[ProfilesTable.tdee],
        dailyCalories = this[ProfilesTable.dailyCalories],
        proteinGrams = this[ProfilesTable.proteinGrams],
        carbGrams = this[ProfilesTable.carbGrams],
        fatGrams = this[ProfilesTable.fatGrams],
        fiberGrams = this[ProfilesTable.fiberGrams],
        calorieStreak = this[ProfilesTable.calorieStreak],
        lastStreakDate = this[ProfilesTable.lastStreakDate],
    )
}
