package com.adil.recipebook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adil.recipebook.ui.RecipeDetailScreen
import com.adil.recipebook.ui.RecipeSearchScreen
import com.adil.recipebook.ui.RecipeViewModel
import com.adil.recipebook.ui.theme.RecipeBookTheme

class MainActivity : ComponentActivity() {

    private val viewModel: RecipeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RecipeBookTheme {
                // Read the selected meal state directly from our ViewModel
                val currentSelectedMeal = viewModel.selectedMeal

                if (currentSelectedMeal == null) {
                    // Show search if no recipe has been selected yet
                    RecipeSearchScreen(
                        viewModel = viewModel,
                        onMealClick = { clickedMeal ->
                            viewModel.selectedMeal = clickedMeal
                        }
                    )
                } else {
                    // Swap directly to the detail screen if a recipe is active
                    RecipeDetailScreen(
                        viewModel = viewModel,
                        onBackClick = {
                            viewModel.selectedMeal = null
                        }
                    )
                }
            }
        }
    }
}