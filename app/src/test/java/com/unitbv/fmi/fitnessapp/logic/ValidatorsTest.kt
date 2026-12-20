package com.unitbv.fmi.fitnessapp.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    @Test fun `email valid trece`() = assertNull(Validators.email("ana.pop@student.unitbv.ro"))
    @Test fun `email fara domeniu e respins`() = assertNotNull(Validators.email("ana@"))
    @Test fun `email gol e respins`() = assertNotNull(Validators.email("  "))

    @Test fun `parola scurta e respinsa`() = assertNotNull(Validators.password("12345"))
    @Test fun `parola de 6 caractere trece`() = assertNull(Validators.password("123456"))

    @Test fun `varsta in afara intervalului`() = assertNotNull(Validators.intInRange("9", 10..120, "Vârsta"))
    @Test fun `varsta text e respinsa`() = assertNotNull(Validators.intInRange("abc", 10..120, "Vârsta"))
    @Test fun `varsta valida`() = assertNull(Validators.intInRange("25", 10..120, "Vârsta"))

    @Test fun `greutate cu virgula e acceptata`() {
        assertNull(Validators.floatInRange("72,5", 30f..300f, "Greutatea"))
        assertEquals(72.5f, Validators.parseFloat("72,5"))
    }

    @Test fun `macro optional gol e valid`() = assertNull(Validators.optionalNonNegativeInt(""))
    @Test fun `macro negativ e respins`() = assertNotNull(Validators.optionalNonNegativeInt("-3"))
}
