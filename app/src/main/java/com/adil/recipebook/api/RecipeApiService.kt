package com.adil.recipebook.api

import com.adil.recipebook.data.MealResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RecipeApiService {

    // Matches your React Native: searchMealsByName -> /search.php?s=query
    @GET("search.php")
    suspend fun searchMealsByName(
        @Query("s") query: String
    ): MealResponse

    // Matches your React Native: getRandomMeal -> /random.php
    @GET("random.php")
    suspend fun getRandomMeal(): MealResponse

    // Matches your React Native: filterByCategory -> /filter.php?c=category
    @GET("filter.php")
    suspend fun filterByCategory(
        @Query("c") category: String
    ): MealResponse
}