package com.example.frige_budy.viewmodel

import com.example.frige_budy.data.FoodItem

data class GroupedFoodItem(
    val mainItem: FoodItem,
    val duplicates: List<FoodItem> = emptyList()
)
