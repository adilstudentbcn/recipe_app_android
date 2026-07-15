package com.adil.recipebook.ui

// --- SECTION: IMPORTS ---
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.adil.recipebook.R
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

// --- SECTION: MAIN SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(viewModel: RecipeViewModel, onBackClick: () -> Unit) {
    val meal = viewModel.selectedMeal

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(meal?.title ?: stringResource(R.string.recipe_details)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (meal == null) return@Scaffold

        // verticalScroll enables the screen to move if the content is longer than the phone screen.
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState())) {

            // AsyncImage handles loading network images automatically (a professional standard).
            AsyncImage(model = meal.image, contentDescription = meal.title, modifier = Modifier.fillMaxWidth().height(300.dp), contentScale = ContentScale.Crop)

            Column(modifier = Modifier.padding(16.dp)) {

                // --- CATEGORY BADGE ---
                Surface(color = MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.medium) {
                    Text(text = meal.category ?: "Recipe", modifier = Modifier.padding(16.dp, 8.dp), style = MaterialTheme.typography.labelLarge)
                }

                // --- QUICK STATS ---
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Weight(1f) tells these cards to split the screen 50/50, perfect for responsive design.
                    StatCard("30 mins", "Prep Time", Icons.Default.AccessTime, Modifier.weight(1f))
                    StatCard("4 Servings", "Yield", Icons.Default.Person, Modifier.weight(1f))
                }

                // --- INGREDIENTS SECTION ---
                val ingredientsList = meal.getFormattedIngredients()
                if (ingredientsList.isNotEmpty()) {
                    // State: 'isExpanded' is the "memory" of our UI. When this changes, the UI redraws.
                    var isExpanded by remember { mutableStateOf(true) }

                    Row(modifier = Modifier.fillMaxWidth().clickable { isExpanded = !isExpanded }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.List, "List", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ingredients", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, "Toggle")
                    }

                    // AnimatedVisibility adds a professional "slide" effect when toggling.
                    AnimatedVisibility(visible = isExpanded) {
                        Column { ingredientsList.forEachIndexed { i, ing -> IngredientRow(i + 1, ing) } }
                    }
                }

                // --- INSTRUCTIONS ---
                Text(text = "Instructions", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 16.dp))

                // Regex uses pattern matching to chop one big paragraph into a clean list of steps.
                val steps = meal.instructions?.split(Regex("(?<=\\.)\\s+|(?=\\d+\\.)"))?.filter { it.isNotBlank() } ?: emptyList()
                steps.forEachIndexed { index, step ->
                    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                            // Circular number badges provide instant visual hierarchy.
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) {
                                Box(contentAlignment = Alignment.Center) { Text("${index + 1}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary) }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = step.trim(), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                // --- VIDEO SECTION ---
                if (!meal.youtubeUrl.isNullOrBlank()) {
                    Text(text = "Video Tutorial", style = MaterialTheme.typography.titleLarge)
                    YoutubeEmbedPlayer(meal.youtubeUrl)
                }
            }
        }
    }
}

// --- SECTION: CUSTOM COMPONENTS (The "Lego Bricks") ---

@Composable
fun StatCard(text: String, label: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, label, tint = MaterialTheme.colorScheme.primary)
            Text(text, style = MaterialTheme.typography.titleMedium)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
fun IngredientRow(number: Int, ingredient: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            // CircleShape + 0.1f alpha = Modern, soft UI design.
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), modifier = Modifier.size(28.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text("$number", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(ingredient, modifier = Modifier.weight(1f))
            Icon(Icons.Default.CheckCircle, "Check", tint = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
fun YoutubeEmbedPlayer(youtubeUrl: String) {
    // We isolate the unique video ID because the player can't load a full URL, only the ID.
    val videoId = youtubeUrl.substringAfter("v=", "").substringBefore("&")
    if (videoId.isEmpty()) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Remember ensures the YouTube player isn't re-initialized every single time the screen refreshes.
    val playerView = remember {
        YouTubePlayerView(context).apply {
            lifecycleOwner.lifecycle.addObserver(this)
            addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                override fun onReady(youTubePlayer: YouTubePlayer) { youTubePlayer.loadVideo(videoId, 0f) }
            })
        }
    }

    // DisposableEffect tells Android: "When this screen closes, kill the player to save battery."
    DisposableEffect(lifecycleOwner) {
        onDispose { playerView.release(); lifecycleOwner.lifecycle.removeObserver(playerView) }
    }

    AndroidView(modifier = Modifier.fillMaxWidth().height(250.dp), factory = { playerView })
}