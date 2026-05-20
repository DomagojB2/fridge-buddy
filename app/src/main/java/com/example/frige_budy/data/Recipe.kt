package com.example.frige_budy.data

data class Recipe(
    var id: String = "",
    var name: String = "",
    var description: String = "",
    var imageUrl: String = "",
    var ingredients: List<String> = emptyList(),
    var rating: Double = 0.0
)
