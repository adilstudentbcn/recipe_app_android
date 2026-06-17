package com.adil.recipebook.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// This matches the wrapper the API sends: { "meals": [ ... ] }

data class MealResponse(
    @Json(name = "meals") val meals: List<Meal>?
)

// This matches the actual recipe details

data class Meal(
    @Json(name = "idMeal") val id: String,
    @Json(name = "strMeal") val title: String,
    @Json(name = "strMealThumb") val image: String?,
    @Json(name = "strCategory") val category: String?,
    @Json(name = "strArea") val area: String?,
    @Json(name = "strInstructions") val instructions: String?,
    @Json(name = "strYoutube") val youtubeUrl: String?
)