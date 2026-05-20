package com.example.frige_budy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.frige_budy.data.FoodItem
import com.example.frige_budy.viewmodel.GroupedFoodItem
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun FoodItemGroupCard(groupedItem: GroupedFoodItem, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            FoodItemRow(item = groupedItem.mainItem, isMain = true, onDelete = onDelete)
            groupedItem.duplicates.forEach { duplicateItem ->
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
                FoodItemRow(item = duplicateItem, isMain = false, onDelete = {})
            }
        }
    }
}

@Composable
fun FoodItemRow(item: FoodItem, isMain: Boolean, onDelete: () -> Unit) {
    val daysLeft = getDaysUntilExpiration(item.expirationDate)
    val dotColor = getExpirationColor(daysLeft)
    val rowBackgroundColor = if (daysLeft < 0) {
        Color(0xFFFFEBEE)
    } else {
        Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBackgroundColor)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isMain) item.name else "Quantity: ${item.name.substringAfterLast(" ", "1")}",
                fontSize = if (isMain) 18.sp else 16.sp,
                fontWeight = if (isMain) FontWeight.Bold else FontWeight.Normal,
                color = Color.DarkGray
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = formatDaysLeft(daysLeft),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(dotColor)
            )
            if (isMain) {
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete Item",
                        tint = Color.Gray
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(24.dp))
            }
        }
    }
}

fun getDaysUntilExpiration(dateStr: String): Long {
    return try {
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val expirationDate = LocalDate.parse(dateStr, formatter)
        val today = LocalDate.now()
        ChronoUnit.DAYS.between(today, expirationDate)
    } catch (e: Exception) {
        -999
    }
}

fun getExpirationColor(daysLeft: Long): Color {
    return when {
        daysLeft < 0 -> Color.Gray
        daysLeft <= 5 -> Color(0xFFD32F2F)
        daysLeft <= 10 -> Color(0xFFFFA000)
        else -> Color(0xFF388E3C)
    }
}

fun formatDaysLeft(daysLeft: Long): String {
    return when {
        daysLeft < -900 -> "Invalid Date"
        daysLeft < 0 -> "Expired"
        daysLeft == 0L -> "Today"
        daysLeft == 1L -> "1 day left"
        else -> "$daysLeft days left"
    }
}
