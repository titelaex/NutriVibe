package com.unitbv.fmi.fitnessapp.data.remote

import com.unitbv.fmi.fitnessapp.data.remote.dto.MealDto
import com.unitbv.fmi.fitnessapp.data.remote.dto.ProductDto
import com.unitbv.fmi.fitnessapp.data.remote.dto.ProfileDto
import com.unitbv.fmi.fitnessapp.data.remote.dto.RecipeDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Interfata Retrofit pentru serverul nostru Ktor. Retrofit genereaza implementarea.
 * Functiile sunt `suspend`: Retrofit face cererea pe thread-urile OkHttp (fundal),
 * iar corutina care o apeleaza este suspendata pana vine raspunsul.
 * Token-ul Firebase este adaugat automat de AuthInterceptor.
 */
interface NutriVibeApi {

    @GET("api/profile")
    suspend fun getProfile(): ProfileDto

    @PUT("api/profile")
    suspend fun saveProfile(@Body profile: ProfileDto): ProfileDto

    @GET("api/meals")
    suspend fun getMeals(@Query("date") date: String, @Query("tz") timeZone: String): List<MealDto>

    @POST("api/meals")
    suspend fun addMeal(@Body meal: MealDto): MealDto

    /** Creeaza sau inlocuieste masa cu id-ul generat in aplicatie (idempotent). */
    @PUT("api/meals/{id}")
    suspend fun saveMeal(@Path("id") id: String, @Body meal: MealDto): MealDto

    @DELETE("api/meals/{id}")
    suspend fun deleteMeal(@Path("id") id: String): Response<Unit>

    @GET("api/recipes")
    suspend fun getRecipes(@Query("category") category: String? = null): List<RecipeDto>

    @GET("api/recipes/{id}")
    suspend fun getRecipe(@Path("id") id: String): RecipeDto

    @POST("api/recipes")
    suspend fun addRecipe(@Body recipe: RecipeDto): RecipeDto

    /** Creeaza sau modifica reteta (doar autorul o poate modifica). */
    @PUT("api/recipes/{id}")
    suspend fun saveRecipe(@Path("id") id: String, @Body recipe: RecipeDto): RecipeDto

    @DELETE("api/recipes/{id}")
    suspend fun deleteRecipe(@Path("id") id: String): Response<Unit>

    /** Valorile nutritionale ale unui produs scanat (serverul le ia de la OpenFoodFacts). */
    @GET("api/products/{barcode}")
    suspend fun getProduct(@Path("barcode") barcode: String): ProductDto
}
