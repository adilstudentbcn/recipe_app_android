package com.adil.recipebook.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adil.recipebook.api.RetrofitClient
import com.adil.recipebook.data.Meal
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// --- SECTION: UI STATE DEFINITION ---
sealed interface RecipeUiState {
    data object Loading : RecipeUiState
    data class Success(val meals: List<Meal>) : RecipeUiState
    data class Error(val message: String) : RecipeUiState
}

class RecipeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<RecipeUiState>(RecipeUiState.Success(emptyList()))
    val uiState: StateFlow<RecipeUiState> = _uiState

    // --- THE FIX IS HERE ---
    // By using 'mutableStateOf', Compose will automatically redraw the MainActivity
    // the exact millisecond this gets updated by your click!
    var selectedMeal by mutableStateOf<Meal?>(null)

    init {
        getRandomMeals()
    }

    private fun getRandomMeals() {
        viewModelScope.launch {
            _uiState.value = RecipeUiState.Loading
            try {
                val deferredMeals = (1..5).map {
                    async { RetrofitClient.apiService.getRandomMeal() }
                }
                val responses = deferredMeals.awaitAll()
                val mealList = responses.mapNotNull { it.meals?.firstOrNull() }

                _uiState.value = RecipeUiState.Success(mealList)
            } catch (e: Exception) {
                _uiState.value = RecipeUiState.Error("error_internet")
            }
        }
    }

    fun searchRecipes(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch {
            _uiState.value = RecipeUiState.Loading
            try {
                val response = RetrofitClient.apiService.searchMealsByName(query)

                if (response.meals.isNullOrEmpty()) {
                    _uiState.value = RecipeUiState.Error("error_no_recipes|$query")
                } else {
                    _uiState.value = RecipeUiState.Success(response.meals)
                }
            } catch (e: Exception) {
                _uiState.value = RecipeUiState.Error("error_searching")
            }
        }
    }
}