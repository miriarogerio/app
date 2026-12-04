package com.example.pontoleve

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pontoleve.ui.theme.screens.AddRecipeScreen
import com.example.pontoleve.ui.theme.screens.CategoryHomeScreen
import com.example.pontoleve.ui.theme.screens.RecipeDetailScreen
import com.example.pontoleve.ui.theme.screens.SearchRecipesScreen
import com.example.pontoleve.viewmodel.RecipeViewModel

private enum class AppRoute {
    CATEGORY_HOME,
    SEARCH,
    ADD_RECIPE
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val viewModel: RecipeViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsState()
                var currentRoute by remember { mutableStateOf(AppRoute.CATEGORY_HOME) }

                val selectedDetail = uiState.selectedRecipeDetail
                if (selectedDetail != null) {
                    RecipeDetailScreen(
                        recipe = selectedDetail,
                        onOpenFiltersClick = {
                            currentRoute = AppRoute.SEARCH
                            viewModel.toggleFilterDrawer(true)
                        },
                        onBackClick = { viewModel.openRecipeDetail(null) }
                    )
                    return@MaterialTheme
                }

                when (currentRoute) {
                    AppRoute.CATEGORY_HOME -> {
                        CategoryHomeScreen(
                            onCategoryClick = { category ->
                                viewModel.selectSearchCategoryAndOpenSearch(category)
                                currentRoute = AppRoute.SEARCH
                            },
                            onAddRecipeClick = {
                                viewModel.resetFormAfterSave()
                                currentRoute = AppRoute.ADD_RECIPE
                            },
                            onOpenFiltersClick = {
                                currentRoute = AppRoute.SEARCH
                                viewModel.toggleFilterDrawer(true)
                            },
                            onBackClick = { /* já está na tela inicial de categorias */ }
                        )
                    }

                    AppRoute.SEARCH -> {
                        SearchRecipesScreen(
                            uiState = uiState,
                            onSearchCategoryChanged = viewModel::onSearchCategoryChanged,
                            onQueryChanged = viewModel::onSearchQueryChanged,
                            onSearchClick = viewModel::performSearch,
                            onToggleFilterDrawer = viewModel::toggleFilterDrawer,
                            onMaxCaloriesChanged = viewModel::onMaxCaloriesChanged,
                            onToggleSemTempero = viewModel::toggleSemTempero,
                            onToggleIntolerancia = viewModel::toggleIntolerancia,
                            onRecipeClick = viewModel::openRecipeDetail,
                            onBackClick = { currentRoute = AppRoute.CATEGORY_HOME }
                        )
                    }

                    AppRoute.ADD_RECIPE -> {
                        AddRecipeScreen(
                            uiState = uiState,
                            onCategorySelected = viewModel::onCategorySelected,
                            onTitleChanged = viewModel::onTitleChanged,
                            onIngredientsChanged = viewModel::onIngredientsChanged,
                            onPreparationChanged = viewModel::onPreparationChanged,
                            onVideoRecorded = viewModel::onVideoRecorded,
                            onSaveClick = viewModel::saveRecipe,
                            onExploreNewRecipesClick = {
                                viewModel.resetFormAfterSave()
                                currentRoute = AppRoute.CATEGORY_HOME
                            },
                            onOpenFiltersClick = {
                                currentRoute = AppRoute.SEARCH
                                viewModel.toggleFilterDrawer(true)
                            },
                            onBackClick = { currentRoute = AppRoute.CATEGORY_HOME }
                        )
                    }
                }
            }
        }
    }
}