package com.unitbv.fmi.fitnessapp.data.repository

import com.unitbv.fmi.fitnessapp.models.Recipe
import com.unitbv.fmi.fitnessapp.models.RecipeCategory.BREAKFAST
import com.unitbv.fmi.fitnessapp.models.RecipeCategory.DINNER
import com.unitbv.fmi.fitnessapp.models.RecipeCategory.LUNCH
import com.unitbv.fmi.fitnessapp.models.RecipeCategory.SNACKS

/** Retetele cu care porneste aplicatia (mutate din RecipesScreen). */
object DefaultRecipes {
    val list = listOf(
        Recipe("r1", "Omletă cu spanac și brânză", 320, 24, 5, 22, BREAKFAST, listOf("3 ouă", "50 g spanac", "30 g brânză"), "Bate ouăle, adaugă spanacul și brânza. Gătește la foc mic 5 minute.", "Ușor", 10),
        Recipe("r2", "Ovăz cu fructe de pădure", 280, 8, 45, 6, BREAKFAST, listOf("50 g ovăz", "200 ml lapte", "80 g fructe de pădure"), "Fierbe ovăzul în lapte. Adaugă fructele de pădure proaspete deasupra.", "Ușor", 5),
        Recipe("r3", "Iaurt grecesc cu miere și nuci", 350, 18, 30, 18, BREAKFAST, listOf("200 g iaurt grecesc", "1 lingură miere", "20 g nuci"), "Amestecă iaurtul grecesc cu miere și nuci mărunțite.", "Ușor", 2),
        Recipe("r4", "Piept de pui la grătar cu orez", 450, 40, 50, 8, LUNCH, listOf("150 g piept de pui", "70 g orez basmati"), "Rumenește puiul pe grătar. Servește cu orez basmati fiert.", "Mediu", 25),
        Recipe("r5", "Somon la cuptor cu sparanghel", 520, 35, 10, 35, LUNCH, listOf("150 g somon", "100 g sparanghel", "ulei de măsline"), "Asezonează somonul și sparanghelul, bagă la cuptor 20 min la 180°C.", "Ușor", 25),
        Recipe("r6", "Salată Caesar cu pui", 380, 30, 15, 22, LUNCH, listOf("salată romană", "100 g pui", "crutoane", "parmezan"), "Amestecă salata, crutoanele, parmezanul, puiul și dressingul.", "Ușor", 15),
        Recipe("r7", "Supă cremă de roșii", 200, 5, 30, 8, DINNER, listOf("500 g roșii", "2 căței de usturoi", "busuioc"), "Fierbe roșiile cu usturoi și busuioc. Blendează până devine cremă.", "Mediu", 30),
        Recipe("r8", "Friptură de vită cu legume", 600, 45, 20, 35, DINNER, listOf("180 g vită", "legume de sezon"), "Gătește vita la foc mare. Trage legumele la tigaie.", "Mediu", 35),
        Recipe("r9", "Salată grecească", 320, 12, 15, 25, DINNER, listOf("roșii", "castraveți", "ceapă", "măsline", "feta"), "Taie roșii, castraveți, ceapă. Adaugă măsline și brânză feta.", "Ușor", 10),
        Recipe("r10", "Un măr și migdale (30g)", 250, 7, 25, 15, SNACKS, listOf("1 măr", "30 g migdale"), "Gustare simplă, bogată în vitamine și grăsimi sănătoase.", "Ușor", 1),
        Recipe("r11", "Baton proteic", 200, 20, 20, 5, SNACKS, listOf("1 baton proteic"), "Gata de consumat după antrenament.", "Ușor", 1),
        Recipe("r12", "Smoothie verde cu spanac", 150, 4, 30, 1, SNACKS, listOf("spanac", "1 banană", "1 măr", "apă"), "Blendează spanac, banană, măr și apă.", "Ușor", 5)
    )
}
