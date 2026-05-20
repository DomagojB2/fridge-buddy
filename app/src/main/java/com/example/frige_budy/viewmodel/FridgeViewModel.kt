package com.example.frige_budy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frige_budy.data.FoodItemRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class FridgeViewModel : ViewModel() {

    private val repository = FoodItemRepository()

    private fun parseDate(dateStr: String): LocalDate {
        return try {
            LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        } catch (e: DateTimeParseException) {
            LocalDate.MAX
        }
    }

    val fridgeItems: StateFlow<List<GroupedFoodItem>> =
        repository.getItemsInFridge()
            .map { items ->
                items.groupBy { it.name.lowercase().trim() }
                    .mapNotNull { entry ->
                        if (entry.value.isNotEmpty()) {
                            val sortedItems = entry.value.sortedBy { parseDate(it.expirationDate) }
                            GroupedFoodItem(
                                mainItem = sortedItems.first(),
                                duplicates = sortedItems.drop(1)
                            )
                        } else {
                            null
                        }
                    }
                    .sortedBy { parseDate(it.mainItem.expirationDate) }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun deleteFoodItemGroup(groupedItem: GroupedFoodItem) {
        viewModelScope.launch {
            repository.deleteFoodItem(groupedItem.mainItem.id)
            groupedItem.duplicates.forEach { duplicate ->
                repository.deleteFoodItem(duplicate.id)
            }
        }
    }
}
