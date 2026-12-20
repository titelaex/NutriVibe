package com.unitbv.fmi.fitnessapp.logic

/**
 * Validari pure (fara Android) -> pot fi testate cu JUnit simplu.
 * Fiecare functie intoarce null daca valoarea e valida, altfel mesajul de eroare
 * afisat sub camp (supportingText) cu isError = true.
 */
object Validators {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun email(value: String): String? = when {
        value.isBlank() -> "Introdu adresa de email."
        !EMAIL_REGEX.matches(value.trim()) -> "Adresa de email nu este validă."
        else -> null
    }

    fun password(value: String): String? = when {
        value.isEmpty() -> "Introdu parola."
        value.length < 6 -> "Parola trebuie să aibă cel puțin 6 caractere."
        else -> null
    }

    fun required(value: String, field: String): String? =
        if (value.isBlank()) "$field este obligatoriu." else null

    fun intInRange(value: String, range: IntRange, field: String): String? {
        val number = value.trim().toIntOrNull()
        return when {
            value.isBlank() -> "$field este obligatoriu."
            number == null -> "Introdu un număr întreg."
            number !in range -> "$field trebuie să fie între ${range.first} și ${range.last}."
            else -> null
        }
    }

    fun floatInRange(value: String, range: ClosedFloatingPointRange<Float>, field: String): String? {
        val number = value.trim().replace(',', '.').toFloatOrNull()
        return when {
            value.isBlank() -> "$field este obligatorie."
            number == null -> "Introdu un număr valid."
            number !in range -> "$field trebuie să fie între ${range.start.toInt()} și ${range.endInclusive.toInt()}."
            else -> null
        }
    }

    /** Camp numeric optional (macro-uri): gol = 0, altfel intreg >= 0. */
    fun optionalNonNegativeInt(value: String, max: Int = 10_000): String? {
        if (value.isBlank()) return null
        val number = value.trim().toIntOrNull() ?: return "Număr invalid."
        return if (number !in 0..max) "Maxim $max." else null
    }

    fun parseFloat(value: String): Float? = value.trim().replace(',', '.').toFloatOrNull()
}
