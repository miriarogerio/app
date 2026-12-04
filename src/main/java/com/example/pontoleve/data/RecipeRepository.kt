package com.example.pontoleve.data

import com.exemplo.receitas.model.MealCategory
import com.exemplo.receitas.model.Recipe
import com.exemplo.receitas.model.RecipeFilter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow


interface RecipeRepository {
    val recipes: StateFlow<List<Recipe>>
    suspend fun saveRecipe(recipe: Recipe): Result<Recipe>
    suspend fun searchRecipes(filter: RecipeFilter): List<Recipe>
}

class InMemoryRecipeRepository : RecipeRepository {

    private val _recipes = MutableStateFlow(
        listOf(
            Recipe(
                id = "1",
                category = MealCategory.CAFE_DA_MANHA,
                title = "OVO FRITO",
                ingredients = listOf(
                    "1 ovo (de preferência fresco ou temperatura ambiente)",
                    "1 colher (chá) de gordura (óleo vegetal, azeite de oliva ou manteiga)",
                    "Sal a gosto"
                ),
                preparation = "1. Aqueça a frigideira em fogo baixo.\n2. Quebre o ovo e despeje delicadamente.\n3. Tempere e cozinhe até firmar.",
                videoUri = null,
                calories = 90,
                semTempero = setOf("CHEIRO_VERDE"),
                intolerancias = setOf("LACTOSE", "FRUTOSE")
            ),
            Recipe(
                id = "2",
                category = MealCategory.CAFE_DA_MANHA,
                title = "OVO COZIDO",
                ingredients = listOf(
                    "2 ovos",
                    "Água suficiente para cobrir",
                    "Sal a gosto"
                ),
                preparation = "1. Coloque os ovos na água fervente.\n2. Cozinhe pelo tempo desejado e resfrie.",
                videoUri = null,
                calories = 80,
                semTempero = setOf("CHEIRO_VERDE"),
                intolerancias = setOf("LACTOSE", "FRUTOSE")
            )
        )
    )
    override val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    override suspend fun saveRecipe(recipe: Recipe): Result<Recipe> {
        // Simula gravação no banco de dados
        delay(400)
        val newRecipe = recipe.copy(
            id = recipe.id.ifBlank { "rec_${System.currentTimeMillis()}" }
        )
        _recipes.value = listOf(newRecipe) + _recipes.value
        return Result.success(newRecipe)
    }

    override suspend fun searchRecipes(filter: RecipeFilter): List<Recipe> {
        // Simula consulta no banco (ex: SELECT * FROM receitas WHERE ...)
        delay(500)
        return _recipes.value.filter { item ->
            val matchesCategory = filter.category == null || item.category == filter.category

            val matchesQuery = filter.query.isBlank() ||
                    item.title.contains(filter.query, ignoreCase = true) ||
                    item.ingredients.any { it.contains(filter.query, ignoreCase = true) }

            val matchesCalories = filter.maxCalories == null ||
                    (item.calories != null && item.calories <= filter.maxCalories)

            // Se o usuário marcou "SEM TEMPERO -> CHEIRO_VERDE", a receita não pode conter CHEIRO_VERDE como restrição conflitante
            val matchesTempero = filter.semTempero.none { it in item.semTempero }

            // Se o usuário marcou intolerância (ex: LACTOSE), a receita deve ser compatível (não exigir/conter o item)
            val matchesIntolerancia = filter.intolerancias.none { it in item.intolerancias }

            matchesCategory && matchesQuery && matchesCalories && matchesTempero && matchesIntolerancia
        }
    }
}