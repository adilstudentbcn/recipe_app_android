package com.adil.recipebook.ui.theme

import androidx.compose.ui.graphics.Color


// In Android Jetpack Compose, we use "0xFF" before the hex code.
// "0x" tells the computer this is a hexadecimal (base-16) number.
// "FF" stands for the "Alpha" channel, which controls transparency. "FF" means 100% solid (no transparency).
// The last 6 characters are the exact color codes from your React Native app's colors.js file!

val PrimaryPurple = Color(0xFF6A1B9A)         // The main brand color (for buttons and icons)
val BackgroundLightPurple = Color(0xFFF3E5F5) // The soft background color for the whole screen
val TextDarkPurple = Color(0xFF4A148C)        // Used for recipe titles and main reading text
val BorderPurple = Color(0xFFD1C4E9)          // Used for subtle lines, dividers, or borders
val TextLightPurple = Color(0xFFBA68C8)       // Used for secondary text, like "30 mins" or hints
val CardWhite = Color(0xFFFFFFFF)             // Pure white for the background of the recipe cards