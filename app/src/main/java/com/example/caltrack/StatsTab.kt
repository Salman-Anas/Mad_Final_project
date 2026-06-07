package com.example.caltrack

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StatsTab(viewModel: AppViewModel) {
    val calTarget = viewModel.targetCalories.toFloat()
    val proteinTarget = viewModel.targetProtein.toFloat()
    val fatTarget = viewModel.targetFat.toFloat()
    val carbTarget = (calTarget * 0.45f / 4f) // rough

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            Text("Nutrition Stats", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
            Text("Today's breakdown", fontSize = 13.sp, color = TextSecondary)
        }

        // Big stat cards
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BigStatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "🔥",
                    label = "Calories",
                    value = "${viewModel.totalConsumedCalories}",
                    target = "${viewModel.targetCalories}",
                    progress = (viewModel.totalConsumedCalories / calTarget).coerceIn(0f, 1f),
                    color = PrimaryGreen
                )
                BigStatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "💪",
                    label = "Protein",
                    value = "${viewModel.totalProtein}g",
                    target = "${viewModel.targetProtein}g",
                    progress = (viewModel.totalProtein / proteinTarget).coerceIn(0f, 1f),
                    color = AccentPink
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BigStatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "⚡",
                    label = "Carbs",
                    value = "${viewModel.totalCarbs}g",
                    target = "${carbTarget.toInt()}g",
                    progress = (viewModel.totalCarbs / carbTarget).coerceIn(0f, 1f),
                    color = AccentBlue
                )
                BigStatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "🥑",
                    label = "Fat",
                    value = "${viewModel.totalFat}g",
                    target = "${viewModel.targetFat}g",
                    progress = (viewModel.totalFat / fatTarget).coerceIn(0f, 1f),
                    color = AccentOrange
                )
            }
        }

        // Macro Distribution Chart (visual bar chart)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BgCard),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Macro Distribution", fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(16.dp))

                    val totalMacroG = (viewModel.totalProtein + viewModel.totalCarbs + viewModel.totalFat).toFloat()
                        .coerceAtLeast(1f)

                    MacroBar("Protein", viewModel.totalProtein.toFloat(), totalMacroG, AccentPink, "💪")
                    Spacer(Modifier.height(10.dp))
                    MacroBar("Carbs", viewModel.totalCarbs.toFloat(), totalMacroG, AccentBlue, "⚡")
                    Spacer(Modifier.height(10.dp))
                    MacroBar("Fat", viewModel.totalFat.toFloat(), totalMacroG, AccentOrange, "🥑")
                }
            }
        }

        // Target Settings
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BgCard),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Daily Targets", fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(12.dp))

                    TargetSliderRow(
                        label = "🔥 Calorie Goal",
                        value = viewModel.targetCalories.toFloat(),
                        range = 1200f..4000f,
                        displayText = "${viewModel.targetCalories} kcal",
                        color = PrimaryGreen,
                        onValueChange = { viewModel.targetCalories = it.toInt() }
                    )
                    Spacer(Modifier.height(12.dp))
                    TargetSliderRow(
                        label = "💪 Protein Goal",
                        value = viewModel.targetProtein.toFloat(),
                        range = 40f..300f,
                        displayText = "${viewModel.targetProtein}g",
                        color = AccentPink,
                        onValueChange = { viewModel.targetProtein = it.toInt() }
                    )
                    Spacer(Modifier.height(12.dp))
                    TargetSliderRow(
                        label = "🥑 Fat Goal",
                        value = viewModel.targetFat.toFloat(),
                        range = 20f..200f,
                        displayText = "${viewModel.targetFat}g",
                        color = AccentOrange,
                        onValueChange = { viewModel.targetFat = it.toInt() }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
