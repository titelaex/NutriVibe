package com.unitbv.fmi.fitnessapp.data.remote

import com.unitbv.fmi.fitnessapp.data.remote.dto.ExerciseDto
import com.unitbv.fmi.fitnessapp.data.remote.dto.QuoteDto
import retrofit2.http.GET

/**
 * API-uri publice folosite de ecranul de antrenamente. Nu primesc token-ul Firebase
 * (au clientul OkHttp "public" din NetworkModule), ca sa nu trimitem date de logare altor servicii.
 */
interface ExerciseApi {
    /** https://github.com/yuhonas/free-exercise-db */
    @GET("yuhonas/free-exercise-db/main/dist/exercises.json")
    suspend fun getExercises(): List<ExerciseDto>
}

interface QuoteApi {
    @GET("quotes/random")
    suspend fun getRandomQuote(): QuoteDto
}
