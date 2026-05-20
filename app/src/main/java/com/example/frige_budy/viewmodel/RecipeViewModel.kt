package com.example.frige_budy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frige_budy.data.Recipe
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.firestore.snapshots
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class RecipeViewModel() : ViewModel() {

    private val dbCollection = Firebase.firestore.collection("recipe")

    private val _allRecipes = dbCollection.snapshots()
        .map { snapshot ->
            snapshot.toObjects<Recipe>().filter { it.id.isNotBlank() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _filterIngredient = MutableStateFlow("")

    val recipes: StateFlow<List<Recipe>> = combine(_allRecipes, _filterIngredient) { all, filter ->
        if (filter.isBlank()) {
            all
        } else {
            all.filter { recipe ->
                recipe.ingredients.any { ingredient ->
                    ingredient.contains(filter, ignoreCase = true)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _availableIngredients = MutableStateFlow<List<String>>(emptyList())
    val availableIngredients: StateFlow<List<String>> = _availableIngredients.asStateFlow()

    fun initialize(
        fridgeItemsFlow: StateFlow<List<GroupedFoodItem>>,
        pantryItemsFlow: StateFlow<List<GroupedFoodItem>>
    ) {
        viewModelScope.launch {
            combine(fridgeItemsFlow, pantryItemsFlow) { fridgeItems, pantryItems ->
                val fridgeNames = fridgeItems.map { it.mainItem.name.trim() }
                val pantryNames = pantryItems.map { it.mainItem.name.trim() }
                (fridgeNames + pantryNames).map { it.lowercase() }.toSet().sorted()
            }.collect { uniqueIngredients ->
                _availableIngredients.value = uniqueIngredients
            }
        }
    }

    fun filterByIngredient(ingredient: String) {
        _filterIngredient.value = ingredient
    }

    fun clearFilter() {
        _filterIngredient.value = ""
    }

    private val _selectedRecipe = MutableStateFlow<Recipe?>(null)
    val selectedRecipe: StateFlow<Recipe?> = _selectedRecipe.asStateFlow()

    fun getRecipeById(recipeId: String) {
        if (_selectedRecipe.value?.id == recipeId) return
        viewModelScope.launch {
            try {
                val document = dbCollection.document(recipeId).get().await()
                _selectedRecipe.value = document.toObject(Recipe::class.java)
            } catch (e: Exception) {
                e.printStackTrace()
                _selectedRecipe.value = null
            }
        }
    }

}
