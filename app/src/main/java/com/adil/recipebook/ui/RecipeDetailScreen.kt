package com.adil.recipebook.ui

import android.annotation.SuppressLint
import android.util.Log
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import android.view.ViewGroup
import android.content.Context
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(viewModel: RecipeViewModel, onBackClick: () -> Unit) {
    val meal = viewModel.selectedMeal

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(meal?.title ?: "Recipe Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (meal == null) {
            Text("Error loading meal.", modifier = Modifier.padding(paddingValues))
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
                Text(text = "Category: ${meal.category}", color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))

                Text(text = "Instructions", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = meal.instructions ?: "No instructions provided.")

                Spacer(modifier = Modifier.height(24.dp))

                // --- NEW EMBEDDED YOUTUBE PLAYER ---
                if (!meal.youtubeUrl.isNullOrBlank()) {
                    Text(text = "Video Tutorial", style = MaterialTheme.typography.titleLarge)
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
    val videoId = when {
        youtubeUrl.contains("v=") -> youtubeUrl.substringAfter("v=").substringBefore("&")
        youtubeUrl.contains("youtu.be/") -> youtubeUrl.substringAfter("youtu.be/").substringBefore("?")
        else -> ""
    }

    if (videoId.isEmpty()) {
        Text("Invalid YouTube URL", color = MaterialTheme.colorScheme.error)
        return
    }

    val videoData = """
        <html>
        <head>
            <style>
                body { margin: 0; padding: 0; width: 100%; height: 100%; }
                iframe { width: 100%; height: 100%; border: none; }
            </style>
        </head>
        <body>
            <iframe src="https://www.youtube.com/embed/$videoId" frameborder="0" allowfullscreen></iframe>
        </body>
        </html>
    """.trimIndent()

    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                }
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()

                loadData(videoData, "text/html", "utf-8")
            }
        }
    )
}