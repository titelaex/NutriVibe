package ro.unitbv.nutrivibe.server.db

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

/**
 * Conectarea la baza de date a serverului (H2, salvata intr-un fisier local)
 * si crearea tabelelor daca nu exista.
 */
object DatabaseFactory {
    fun init(jdbcUrl: String): Database {
        val database = Database.connect(url = jdbcUrl, driver = "org.h2.Driver")
        transaction(database) {
            SchemaUtils.create(ProfilesTable, MealsTable, RecipesTable)
        }
        return database
    }
}

/**
 * Ruleaza o tranzactie pe Dispatchers.IO: JDBC e blocant, asa ca nu trebuie
 * sa ocupe thread-urile Netty care servesc cererile HTTP.
 */
suspend fun <T> dbQuery(database: Database, block: () -> T): T =
    withContext(Dispatchers.IO) { transaction(database) { block() } }
