package com.example.frige_budy

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.frige_budy.viewmodel.FridgeViewModel
import com.example.frige_budy.viewmodel.PantryViewModel
import com.example.frige_budy.viewmodel.RecipeViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun AddItem(onClick: () -> Unit) {
    Button(
        shape = RoundedCornerShape(26.dp),
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF85B3F1)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp, top = 30.dp)
    ) {
        Text(
            "Add new item",
            color = Color.Black,
            fontSize = 16.sp
        )
    }
}

@Composable
fun BigButtonStoreg(
    painter: Painter,
    label: String,
    itemCount: Int,
    expiryWarning: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1.9f)
                .clip(RoundedCornerShape(20.dp))
                .clickable { onClick() }
        ) {
            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, start = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = Color.Black,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = "Items: $itemCount",
                color = Color.DarkGray,
                fontSize = 14.sp
            )
            if (!expiryWarning.isNullOrEmpty()) {
                Text(
                    text = "⚠️ $expiryWarning expires soon",
                    color = Color(0xFFD32F2F),
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun BigButtonRecipe(
    painter: Painter,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1.9f)
                .clip(RoundedCornerShape(20.dp))
                .clickable { onClick() }
        ) {
            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, start = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = Color.Black,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}

private fun getDaysUntilExpirationMain(dateStr: String): Long {
    return try {
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val expirationDate = LocalDate.parse(dateStr, formatter)
        val today = LocalDate.now()
        ChronoUnit.DAYS.between(today, expirationDate)
    } catch (e: Exception) {
        -999
    }
}

@Composable
fun HomeScreen(
    onNavigateToAdd: () -> Unit,
    onNavigateToFridge: () -> Unit,
    onNavigateToPantry: () -> Unit,
    onNavigateToRecipes: () -> Unit,
    fridgeViewModel: FridgeViewModel,
    pantryViewModel: PantryViewModel,
    recipeViewModel: RecipeViewModel
) {
    val fridgeItemsState by fridgeViewModel.fridgeItems.collectAsState()
    val pantryItemsState by pantryViewModel.pantryItems.collectAsState()

    val soonToExpireItemFridge = fridgeItemsState
        .map { it.mainItem }
        .filter {
            val daysLeft = getDaysUntilExpirationMain(it.expirationDate)
            daysLeft in 0..5
        }
        .minByOrNull { getDaysUntilExpirationMain(it.expirationDate) }

    val soonToExpireItemPantry = pantryItemsState
        .map { it.mainItem }
        .filter {
            val daysLeft = getDaysUntilExpirationMain(it.expirationDate)
            daysLeft in 0..5
        }
        .minByOrNull { getDaysUntilExpirationMain(it.expirationDate) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF0F2F5)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 80.dp
                )
        ) {
            AddItem(onClick = onNavigateToAdd)

            BigButtonStoreg(
                painter = painterResource(R.drawable.frizider_home_page),
                label = "Fridge",
                itemCount = fridgeItemsState.sumOf { it.duplicates.size + 1 },
                expiryWarning = soonToExpireItemFridge?.name,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToFridge
            )

            BigButtonStoreg(
                painter = painterResource(R.drawable.spajz_home_page),
                label = "Pantry",
                itemCount = pantryItemsState.sumOf { it.duplicates.size + 1 },
                expiryWarning = soonToExpireItemPantry?.name,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToPantry
            )

            BigButtonRecipe(
                painter = painterResource(R.drawable.recepti_home_page),
                label = "Recipes",
                modifier = Modifier.weight(1f),
                onClick = onNavigateToRecipes
            )
        }
    }
}
