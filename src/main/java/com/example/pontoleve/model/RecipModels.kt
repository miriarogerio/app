package com.exemplo.receitas.model

enum class MealCategory(val label: String) {
    CAFE_DA_MANHA("CAFÉ DA MANHÃ"),
    ALMOCO("ALMOÇO"),
    LANCHE("LANCHE"),
    JANTA("JANTA")
}

data class RecipeFilter(
    val category: MealCategory? = null,
    val query: String = "",
    val maxCalories: Int? = null,
    val semTempero: Set<String> = emptySet(),       // Ex: "SAL", "ALHO", "CEBOLA", "CHEIRO_VERDE"
    val intolerancias: Set<String> = emptySet()     // Ex: "LACTOSE", "GLÚTEN", "FRUTOSE", "CAFEINA"
)

/**
 * Representa uma receita no app e está pronta para virar:
 * - @Entity no Room (banco local)
 * - JSON / DTO no Retrofit (API / banco remoto)
 */
data class Recipe(
    val id: String = "",
    val category: MealCategory = MealCategory.CAFE_DA_MANHA,
    val title: String = "",
    val ingredients: List<String> = emptyList(),
    val preparation: String = "",
    val videoUri: String? = null,
    val calories: Int? = null,
    val semTempero: Set<String> = emptySet(),
    val intolerancias: Set<String> = emptySet()
)
