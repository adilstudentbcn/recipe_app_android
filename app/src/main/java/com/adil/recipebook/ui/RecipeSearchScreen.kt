package com.adil.recipebook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.adil.recipebook.R
import com.adil.recipebook.data.Meal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeSearchScreen(viewModel: RecipeViewModel, onMealClick: (Meal) -> Unit) {
    // Observe the state from the ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // Remember what the user types in the search bar
    var searchQuery by remember { mutableStateOf("") }

    // To hide the keyboard when they hit search (Session 7 topic)
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(modifier = Modifier.fillMaxSize()) {
        // --- THE SEARCH BAR (SESSION 7) ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text(stringResource(R.string.search_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search_icon_desc)) },
            singleLine = true,
            // Configure the keyboard to show a "Search" button
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            // What happens when they click the Search button
            keyboardActions = KeyboardActions(
                onSearch = {
                    viewModel.searchRecipes(searchQuery)
                    keyboardController?.hide() // Hide keyboard
                }
            )
        )

        // --- THE UI STATE HANDLING ---
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            when (val state = uiState) {
                is RecipeUiState.Loading -> {
                    CircularProgressIndicator()
                }
                is RecipeUiState.Error -> {
                    val errorMessage = when {
                        state.message == "error_internet" -> stringResource(R.string.error_internet)
                        state.message.startsWith("error_no_recipes|") -> {
                            val query = state.message.substringAfter("|")
                            stringResource(R.string.error_no_recipes, query)
                        }
                        state.message == "error_searching" -> stringResource(R.string.error_searching)
                        else -> state.message
                    }
                    Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
                }
                is RecipeUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(state.meals, key = { it.id }) { meal ->
                            RecipeCard(meal = meal, onClick = { onMealClick(meal) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeCard(meal: Meal, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Coil image loader fetching the image from the internet
            AsyncImage(
                model = meal.image,
                contentDescription = meal.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = meal.title,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = meal.category ?: stringResource(R.string.unknown_category),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}