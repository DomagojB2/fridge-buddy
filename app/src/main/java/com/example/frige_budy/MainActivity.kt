package com.example.frige_budy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.frige_budy.ui.theme.Frige_budyTheme
import com.example.frige_budy.viewmodel.FridgeViewModel
import com.example.frige_budy.viewmodel.PantryViewModel
import com.example.frige_budy.viewmodel.RecipeViewModel

class MainActivity : ComponentActivity() {

    private val fridgeViewModel: FridgeViewModel by viewModels()
    private val pantryViewModel: PantryViewModel by viewModels()
    private val recipeViewModel: RecipeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Frige_budyTheme {
                AppNavigation(
                    fridgeViewModel = fridgeViewModel,
                    pantryViewModel = pantryViewModel,
                    recipeViewModel = recipeViewModel
                )
            }
        }
    }
}

@Composable
fun AppNavigation(
    fridgeViewModel: FridgeViewModel,
    pantryViewModel: PantryViewModel,
    recipeViewModel: RecipeViewModel
) {
    var currentScreen by remember { mutableStateOf("home") }

    val onNavigate: (String) -> Unit = { screen ->
        currentScreen = screen
    }

    val onBack = {
        when (currentScreen) {
            "fridge", "pantry", "add_item", "recipes" -> onNavigate("home")
            else -> {
                if (currentScreen.startsWith("recipe_details/")) {
                    onNavigate("recipes")
                }
            }
        }
    }

    BackHandler(enabled = currentScreen != "home") {
        onBack()
    }

    when {
        currentScreen == "home" -> {
            HomeScreen(
                onNavigateToAdd = { onNavigate("add_item") },
                onNavigateToFridge = { onNavigate("fridge") },
                onNavigateToPantry = { onNavigate("pantry") },
                onNavigateToRecipes = { onNavigate("recipes") },
                fridgeViewModel = fridgeViewModel,
                pantryViewModel = pantryViewModel,
                recipeViewModel = recipeViewModel
            )
        }
        currentScreen == "add_item" -> {
            AddItemScreen(onBack = onBack)
        }
        currentScreen == "fridge" -> {
            FridgeScreen(
                onBack = onBack,
                viewModel = fridgeViewModel
            )
        }
        currentScreen == "pantry" -> {
            PantryScreen(
                onBack = onBack,
                viewModel = pantryViewModel
            )
        }
        currentScreen == "recipes" -> {
            RecipeScreen(
                onBack = onBack,
                onRecipeClick = { recipe -> onNavigate("recipe_details/${recipe.id}") },
                recipeViewModel = recipeViewModel
            )
        }
        currentScreen.startsWith("recipe_details/") -> {
            val recipeId = currentScreen.removePrefix("recipe_details/")
            RecipeDetailScreen(
                recipeId = recipeId,
                onBack = onBack,
                recipeViewModel = recipeViewModel
            )
        }
    }
}
