package com.adil.recipebook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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
                // This is the Navigation Engine!
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "search_screen") {

                    // SCREEN 1: The Search Screen
                    composable("search_screen") {
                        RecipeSearchScreen(
                            viewModel = viewModel,
                            onMealClick = { clickedMeal ->
                                viewModel.selectedMeal = clickedMeal // Save the clicked meal
                                navController.navigate("detail_screen") // Jump to Screen 2
                            }
                        )
                    }

                    // SCREEN 2: The Detail Screen
                    composable("detail_screen") {
                        RecipeDetailScreen(
                            viewModel = viewModel,
                            onBackClick = {
                                navController.popBackStack() // Go back to Search
                            }
                        )
                    }
                }
            }
        }
    }
}