package com.example.caltrack

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DiaryTab(navController: NavController, viewModel: AppViewModel) {
    val dateText = if (viewModel.currentDate == LocalDate.now()) "Today"
    else viewModel.currentDate.format(DateTimeFormatter.ofPattern("EEE, MMM dd"))

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Food Diary", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                Text(dateText, fontSize = 14.sp, color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
            }
        }

        // Summary Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF003822), Color(0xFF001A2C))),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Today", color = TextSecondary, fontSize = 12.sp)
                        Text("${viewModel.totalConsumedCalories} kcal",
                            color = PrimaryGreen, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MiniMacro("P", "${viewModel.totalProtein}g", AccentPink)
                        MiniMacro("C", "${viewModel.totalCarbs}g", AccentBlue)
                        MiniMacro("F", "${viewModel.totalFat}g", AccentOrange)
                    }
                }
            }
        }

        item {
            Text("Logged Meals", fontSize = 15.sp, fontWeight = FontWeight.Bold,
                color = TextSecondary)
        }

        if (viewModel.todayMeals.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🍽️", fontSize = 56.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("No meals logged yet", color = TextSecondary, fontSize = 16.sp,
                        textAlign = TextAlign.Center)
                    Text("Ready to track your Pakistani meals?",
                        color = TextSecondary.copy(alpha = 0.6f), fontSize = 13.sp,
                        textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { navController.navigate("food_library") },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Text("Build a Plate", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            items(viewModel.todayMeals) { combo ->
                MealCard(combo)
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
fun MealCard(combo: ConsumedMealCombo) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                            .background(PrimaryGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) { Text("🍱", fontSize = 20.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(combo.mealName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                        Text("${combo.items.size} items", fontSize = 12.sp, color = TextSecondary)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${combo.totalCalories.toInt()} kcal",
                        fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = PrimaryGreen)
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        null, tint = TextSecondary, modifier = Modifier.size(20.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.07f))
                    Spacer(Modifier.height(8.dp))
                    combo.items.forEach { plateItem ->
                        val unitText = if (plateItem.isWeightMode) "g" else "srv"
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("• ${plateItem.foodItem.name}", fontSize = 13.sp, color = TextPrimary,
                                modifier = Modifier.weight(1f))
                            Text("${plateItem.amount} $unitText",
                                fontSize = 13.sp, color = TextSecondary)
                            Spacer(Modifier.width(8.dp))
                            Text("${plateItem.totalCalories.toInt()} kcal",
                                fontSize = 13.sp, color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.07f))
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        MacroChip("💪 ${combo.totalProtein.toInt()}g P", AccentPink)
                        MacroChip("⚡ ${combo.totalCarbs.toInt()}g C", AccentBlue)
                        MacroChip("🔥 ${combo.totalFat.toInt()}g F", AccentOrange)
                    }
                }
            }
        }
    }
}
