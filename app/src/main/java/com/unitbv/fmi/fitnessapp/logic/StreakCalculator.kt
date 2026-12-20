package com.unitbv.fmi.fitnessapp.logic

import java.time.LocalDate

/**
 * Logica de "streak" (zile consecutive in care s-a atins obiectivul caloric), mutata din
 * DashboardScreen intr-o functie pura, testabila.
 */
object StreakCalculator {

    data class Streak(val count: Int, val lastDate: String)

    /** Obiectivul e atins daca s-a consumat intre 85% si 115% din caloriile tinta. */
    fun isGoalMet(consumed: Int, goal: Int): Boolean =
        goal > 0 && consumed >= (goal * 0.85).toInt() && consumed <= (goal * 1.15).toInt()

    /** Intoarce noul streak sau null daca nu trebuie modificat nimic. */
    fun update(current: Streak, consumedToday: Int, goal: Int, today: LocalDate): Streak? {
        val todayStr = today.toString()
        val yesterdayStr = today.minusDays(1).toString()
        return if (isGoalMet(consumedToday, goal)) {
            when (current.lastDate) {
                todayStr -> null
                yesterdayStr -> Streak(current.count + 1, todayStr)
                else -> Streak(1, todayStr)
            }
        } else if (current.lastDate.isNotEmpty() && current.lastDate != todayStr && current.lastDate != yesterdayStr) {
            Streak(0, "")
        } else {
            null
        }
    }
}
