package ro.unitbv.nutrivibe.server

import io.ktor.server.application.Application
import ro.unitbv.nutrivibe.server.db.DatabaseFactory
import ro.unitbv.nutrivibe.server.plugins.Repositories
import ro.unitbv.nutrivibe.server.plugins.configureMonitoring
import ro.unitbv.nutrivibe.server.plugins.configureRouting
import ro.unitbv.nutrivibe.server.plugins.configureSecurity
import ro.unitbv.nutrivibe.server.plugins.configureSerialization
import ro.unitbv.nutrivibe.server.plugins.configureStatusPages
import ro.unitbv.nutrivibe.server.repository.MealRepository
import ro.unitbv.nutrivibe.server.repository.ProfileRepository
import ro.unitbv.nutrivibe.server.repository.RecipeRepository
import ro.unitbv.nutrivibe.server.service.ProductService

/**
 * Punctul de intrare al modulului Ktor. EngineMain (din build.gradle.kts) citeste
 * application.yaml, porneste serverul Netty si apeleaza aceasta functie.
 * Fiecare configure* instaleaza un plugin Ktor, in ordinea in care sunt necesare.
 */
fun Application.module() {
    val database = DatabaseFactory.init(environment.config.property("database.url").getString())
    val repositories = Repositories(
        profiles = ProfileRepository(database),
        meals = MealRepository(database),
        recipes = RecipeRepository(database),
        products = ProductService(ProductService.createClient()),
    )

    configureSerialization()
    configureMonitoring()
    configureStatusPages()
    configureSecurity()
    configureRouting(repositories)
}
