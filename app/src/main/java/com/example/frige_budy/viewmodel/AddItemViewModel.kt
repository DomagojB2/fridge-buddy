package com.example.frige_budy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frige_budy.data.FoodItem
import com.example.frige_budy.data.FoodItemRepository
import kotlinx.coroutines.launch

class AddItemViewModel : ViewModel() {

    var foodItemState by mutableStateOf(FoodItem())
        private set

    private val repository = FoodItemRepository()

    fun onNameChange(newName: String) {
        foodItemState = foodItemState.copy(name = newName)
    }

    fun onExpirationDateChange(newDate: String) {
        foodItemState = foodItemState.copy(expirationDate = newDate)
    }

    fun onTypeChange(newType: String) {
        foodItemState = foodItemState.copy(type = newType)
    }

    fun onFridgeStateChange(newState: Boolean) {
        foodItemState = foodItemState.copy(fridge = newState)
    }

    fun saveItem() {
        viewModelScope.launch {
            if (foodItemState.name.isNotBlank()) {
                repository.addItem(foodItemState)
                foodItemState = FoodItem()
            }
        }
    }
}
