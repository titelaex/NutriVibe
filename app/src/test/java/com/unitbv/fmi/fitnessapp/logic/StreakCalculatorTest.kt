package com.unitbv.fmi.fitnessapp.logic

import com.unitbv.fmi.fitnessapp.logic.StreakCalculator.Streak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {
    private val today = LocalDate.of(2026, 12, 20)

    @Test fun `obiectiv atins dupa ziua de ieri continua streak-ul`() {
        val result = StreakCalculator.update(Streak(3, "2026-12-19"), consumedToday = 2000, goal = 2000, today = today)
        assertEquals(Streak(4, "2026-12-20"), result)
    }

    @Test fun `obiectiv atins dupa o pauza porneste de la 1`() {
        val result = StreakCalculator.update(Streak(5, "2026-12-10"), 1900, 2000, today)
        assertEquals(Streak(1, "2026-12-20"), result)
    }

    @Test fun `deja numarat azi nu se schimba`() =
        assertNull(StreakCalculator.update(Streak(2, "2026-12-20"), 2000, 2000, today))

    @Test fun `pauza fara obiectiv reseteaza`() {
        val result = StreakCalculator.update(Streak(5, "2026-12-15"), 500, 2000, today)
        assertEquals(Streak(0, ""), result)
    }

    @Test fun `intervalul 85-115 la suta`() {
        assertEquals(true, StreakCalculator.isGoalMet(1700, 2000))
        assertEquals(false, StreakCalculator.isGoalMet(1699, 2000))
        assertEquals(false, StreakCalculator.isGoalMet(2301, 2000))
    }
}
