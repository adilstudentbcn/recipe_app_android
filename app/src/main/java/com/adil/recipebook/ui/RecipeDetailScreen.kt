package com.adil.recipebook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.adil.recipebook.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView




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
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { paddingValues ->
        if (meal == null) {
            Text(stringResource(R.string.error_loading_meal), modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            AsyncImage(
                model = meal.image,
                contentDescription = meal.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.category_label, meal.category ?: ""),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(text = stringResource(R.string.instructions_title), style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = meal.instructions ?: stringResource(R.string.no_instructions))

                Spacer(modifier = Modifier.height(24.dp))

                // --- NEW EMBEDDED YOUTUBE PLAYER ---
                if (!meal.youtubeUrl.isNullOrBlank()) {
                    Text(text = stringResource(R.string.video_tutorial), style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))

                    YoutubeEmbedPlayer(youtubeUrl = meal.youtubeUrl)
                }
            }
        }
    }
}

// This custom component turns the standard URL into an embedded video player



@Composable
fun YoutubeEmbedPlayer(youtubeUrl: String) {
    // Extract ID (e.g., v=mTvlmY4vCug -> mTvlmY4vCug)
    val videoId = youtubeUrl.substringAfter("v=", "").substringBefore("&")
    if (videoId.isEmpty()) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Create and remember the YouTubePlayerView
    val playerView = remember {
        YouTubePlayerView(context).apply {
            // Add lifecycle observer to manage the player automatically
            lifecycleOwner.lifecycle.addObserver(this)

            addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                override fun onReady(youTubePlayer: YouTubePlayer) {
                    youTubePlayer.loadVideo(videoId, 0f)
                }
            })
        }
    }

    // Cleanup when the Composable leaves the screen
    DisposableEffect(lifecycleOwner) {
        onDispose {
            playerView.release()
            lifecycleOwner.lifecycle.removeObserver(playerView)
        }
    }

    // Embed the View into Jetpack Compose
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        factory = { playerView }
    )
}