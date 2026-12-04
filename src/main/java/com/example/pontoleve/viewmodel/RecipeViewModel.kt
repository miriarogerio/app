package com.example.pontoleve.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pontoleve.data.InMemoryRecipeRepository
import com.example.pontoleve.data.RecipeRepository
import com.exemplo.receitas.model.MealCategory
import com.exemplo.receitas.model.Recipe
import com.exemplo.receitas.model.RecipeFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class RecipeUiState(
    // Formulário de cadastro / gravação
    val category: MealCategory = MealCategory.CAFE_DA_MANHA,
    val title: String = "",
    val ingredientsText: String = "",
    val preparation: String = "",
    val videoUri: String? = null,
    val isSaving: Boolean = false,
    val recipeSavedSuccess: Boolean = false,
    val errorMessage: String? = null,

    // Busca e filtros
    val filter: RecipeFilter = RecipeFilter(category = MealCategory.CAFE_DA_MANHA),
    val isFilterDrawerOpen: Boolean = false,
    val isSearching: Boolean = false,
    val searchResults: List<Recipe> = emptyList(),
    val selectedRecipeDetail: Recipe? = null
)

class RecipeViewModel(
    private val repository: RecipeRepository = InMemoryRecipeRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeUiState())
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    init {
        performSearch()
    }

    fun onCategorySelected(category: MealCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun onTitleChanged(value: String) {
        _uiState.update { it.copy(title = value) }
    }

    fun onIngredientsChanged(value: String) {
        _uiState.update { it.copy(ingredientsText = value) }
    }

    fun onPreparationChanged(value: String) {
        _uiState.update { it.copy(preparation = value) }
    }

    fun onVideoRecorded(uriString: String?) {
        if (uriString != null) {
            _uiState.update { it.copy(videoUri = uriString, errorMessage = null) }
        }
    }

    fun saveRecipe() {
        val current = _uiState.value
        if (current.title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Informe o nome do prato.") }
            return
        }

        val ingredientList = current.ingredientsText
            .lines()
            .map { it.removePrefix("•").removePrefix("-").trim() }
            .filter { it.isNotEmpty() }

        val recipe = Recipe(
            category = current.category,
            title = current.title.trim().uppercase(),
            ingredients = ingredientList,
            preparation = current.preparation.trim(),
            videoUri = current.videoUri
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = repository.saveRecipe(recipe)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        recipeSavedSuccess = true
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "Erro ao salvar receita no banco."
                    )
                }
            }
        }
    }

    fun resetFormAfterSave() {
        _uiState.update {
            it.copy(
                title = "",
                ingredientsText = "",
                preparation = "",
                videoUri = null,
                recipeSavedSuccess = false,
                errorMessage = null
            )
        }
    }

    // --- Busca e Filtros ---
    fun selectSearchCategoryAndOpenSearch(category: MealCategory) {
        _uiState.update {
            it.copy(filter = it.filter.copy(category = category))
        }
        performSearch()
    }

    fun onSearchCategoryChanged(category: MealCategory) {
        _uiState.update {
            it.copy(filter = it.filter.copy(category = category))
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update {
            it.copy(filter = it.filter.copy(query = query))
        }
    }

    fun toggleFilterDrawer(open: Boolean) {
        _uiState.update { it.copy(isFilterDrawerOpen = open) }
    }

    fun onMaxCaloriesChanged(caloriesText: String) {
        val parsed = caloriesText.filter { it.isDigit() }.toIntOrNull()
        _uiState.update {
            it.copy(filter = it.filter.copy(maxCalories = parsed))
        }
    }

    fun toggleSemTempero(item: String) {
        _uiState.update { state ->
            val updated = state.filter.semTempero.toMutableSet().apply {
                if (contains(item)) remove(item) else add(item)
            }
            state.copy(filter = state.filter.copy(semTempero = updated))
        }
    }

    fun toggleIntolerancia(item: String) {
        _uiState.update { state ->
            val updated = state.filter.intolerancias.toMutableSet().apply {
                if (contains(item)) remove(item) else add(item)
            }
            state.copy(filter = state.filter.copy(intolerancias = updated))
        }
    }

    fun performSearch() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true, isFilterDrawerOpen = false) }
            val results = repository.searchRecipes(_uiState.value.filter)
            _uiState.update {
                it.copy(
                    isSearching = false,
                    searchResults = results
                )
            }
        }
    }

    fun openRecipeDetail(recipe: Recipe?) {
        _uiState.update { it.copy(selectedRecipeDetail = recipe) }
    }
}