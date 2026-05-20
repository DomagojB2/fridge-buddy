package com.example.frige_budy.data


data class FoodItem (
    var id: String ="",
    var name: String="",
    var expirationDate: String="",
    var type: String="",
    var fridge: Boolean=true
)