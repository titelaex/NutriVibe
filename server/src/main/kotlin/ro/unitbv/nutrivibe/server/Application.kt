package ro.unitbv.nutrivibe.server

import io.ktor.server.application.Application
import ro.unitbv.nutrivibe.server.plugins.configureMonitoring
import ro.unitbv.nutrivibe.server.plugins.configureRouting
import ro.unitbv.nutrivibe.server.plugins.configureSecurity
import ro.unitbv.nutrivibe.server.plugins.configureSerialization
import ro.unitbv.nutrivibe.server.plugins.configureStatusPages

/**
 * Punctul de intrare al modulului Ktor. EngineMain (din build.gradle.kts) citeste
 * application.yaml, porneste serverul Netty si apeleaza aceasta functie.
 * Fiecare configure* instaleaza un plugin Ktor, in ordinea in care sunt necesare.
 */
fun Application.module() {
    configureSerialization()
    configureMonitoring()
    configureStatusPages()
    configureSecurity()
    configureRouting()
}
