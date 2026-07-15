package com.adil.recipebook.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Here we define our custom colors for the app's theme
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryPurple,
    background = BackgroundLightPurple,
    surface = CardWhite,
    onPrimary = CardWhite,
    onBackground = TextDarkPurple,
    onSurface = TextDarkPurple,
    secondary = TextLightPurple
)

// Here we map our custom colors to the Material Design system
private val LightColorScheme = lightColorScheme(
    primary = PrimaryPurple,          // Main buttons and active states
    background = BackgroundLightPurple, // The screen background
    surface = CardWhite,              // The background of Cards and Sheets
    onPrimary = CardWhite,            // The color of text/icons sitting ON TOP of the primary color
    onBackground = TextDarkPurple,    // The color of text sitting ON TOP of the background
    onSurface = TextDarkPurple,       // The color of text sitting ON TOP of cards
    secondary = TextLightPurple       // Secondary accents (like the '30 mins' text)
)

@Composable
fun RecipeBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set dynamicColor to FALSE!
    // This forces Android to use OUR Purple theme instead of the user's phone wallpaper colors.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}