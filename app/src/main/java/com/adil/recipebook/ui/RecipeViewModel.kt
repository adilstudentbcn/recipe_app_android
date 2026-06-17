package com.adil.recipebook.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adil.recipebook.api.RetrofitClient
import com.adil.recipebook.data.Meal
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// This defines the 3 states required
sealed interface RecipeUiState {
    object Loading : RecipeUiState
    data class Success(val meals: List<Meal>) : RecipeUiState
    data class Error(val message: String) : RecipeUiState
}

class RecipeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<RecipeUiState>(RecipeUiState.Success(emptyList()))
    val uiState: StateFlow<RecipeUiState> = _uiState
    // Remembers which meal the user clicked on to show in the details screen
    var selectedMeal: Meal? = null

    init {
        // Load some random meals when the app starts
        getRandomMeals()
    }

    private fun getRandomMeals() {
        viewModelScope.launch {
            _uiState.value = RecipeUiState.Loading
            try {
                // Fire off 5 separate requests to the API at the exact same time!
                val deferredMeals = (1..5).map {
                    async { RetrofitClient.apiService.getRandomMeal() }
                }

                // Wait for all 5 to finish downloading
                val responses = deferredMeals.awaitAll()

                // Extract the 1 meal from each response and combine them into a single list
                val mealList = responses.mapNotNull { it.meals?.firstOrNull() }

                _uiState.value = RecipeUiState.Success(mealList)
            } catch (e: Exception) {
                _uiState.value = RecipeUiState.Error("Failed to connect to the internet.")
            }
        }
    }

    // This is called when the user hits "Search" on their keyboard
    fun searchRecipes(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch {
            _uiState.value = RecipeUiState.Loading
            try {
                val response = RetrofitClient.apiService.searchMealsByName(query)
                if (response.meals.isNullOrEmpty()) {
                    _uiState.value = RecipeUiState.Error("No recipes found for '$query'")
                } else {
                    _uiState.value = RecipeUiState.Success(response.meals)
                }
            } catch (e: Exception) {
                _uiState.value = RecipeUiState.Error("Error searching recipes.")
            }
        }
    }
}