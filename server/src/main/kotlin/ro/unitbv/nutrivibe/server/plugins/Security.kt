package ro.unitbv.nutrivibe.server.plugins

import com.auth0.jwk.JwkProviderBuilder
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.auth.principal
import io.ktor.server.response.respond
import java.net.URI
import java.util.concurrent.TimeUnit

/** Numele schemei de autentificare, folosit in authenticate(FIREBASE_AUTH) { ... } in rute. */
const val FIREBASE_AUTH = "firebase"

/** Utilizatorul extras din token-ul Firebase verificat. uid = id-ul unic al contului din Firebase Auth. */
data class FirebaseUser(val uid: String, val email: String?)

/** Cheile publice cu care Google semneaza token-urile Firebase (format JWK). */
private const val FIREBASE_JWKS_URL =
    "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com"

/**
 * Autentificare: aplicatia mobila se logheaza cu Firebase Auth si primeste un ID token (JWT).
 * Il trimite la fiecare cerere in header-ul "Authorization: Bearer <token>".
 * Serverul verifica semnatura cu cheile publice Google, emitentul (issuer) si audienta (projectId),
 * deci nu are nevoie de nicio cheie secreta.
 */
fun Application.configureSecurity() {
    val projectId = environment.config.property("firebase.projectId").getString()

    val jwkProvider = JwkProviderBuilder(URI(FIREBASE_JWKS_URL).toURL())
        .cached(10, 24, TimeUnit.HOURS)
        .rateLimited(10, 1, TimeUnit.MINUTES)
        .build()

    install(Authentication) {
        jwt(FIREBASE_AUTH) {
            verifier(jwkProvider, "https://securetoken.google.com/$projectId") {
                withAudience(projectId)
                acceptLeeway(5)
            }
            validate { credential ->
                val uid = credential.payload.subject
                if (uid.isNullOrBlank()) null
                else FirebaseUser(uid = uid, email = credential.payload.getClaim("email").asString())
            }
            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Token lipsa sau invalid. Autentifica-te din nou."))
            }
        }
    }
}

/** Utilizatorul curent dintr-o ruta protejata. Ruta e deja in authenticate(), deci principal-ul exista. */
val ApplicationCall.currentUser: FirebaseUser
    get() = principal<FirebaseUser>() ?: throw IllegalStateException("Ruta nu este protejata cu authenticate()")
