package com.example.caltrack

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HomeTab(navController: NavController, viewModel: AppViewModel) {
    val dateText = if (viewModel.currentDate == LocalDate.now()) "Today"
    else viewModel.currentDate.format(DateTimeFormatter.ofPattern("EEE, MMM dd"))

    val calProgress = (viewModel.totalConsumedCalories.toFloat() / viewModel.targetCalories).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = calProgress, animationSpec = tween(1200), label = "calProgress")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("CalTrack", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
                        color = PrimaryGreen)
                    Text("Pakistani Food Tracker", fontSize = 12.sp, color = TextSecondary)
                }
                // Date nav
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.currentDate = viewModel.currentDate.minusDays(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = TextSecondary)
                    }
                    Text(dateText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    IconButton(onClick = { viewModel.currentDate = viewModel.currentDate.plusDays(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextSecondary)
                    }
                }
            }
        }

        // Quote Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(PrimaryGreen.copy(alpha = 0.5f), AccentOrange.copy(alpha = 0.5f))))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(BgCard, Color(0xFF0D2010)),
                                start = Offset(0f, 0f),
                                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                            ),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("✨", fontSize = 24.sp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            viewModel.getQuoteForToday(),
                            color = TextPrimary.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        // Panda Teaser Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate("panda") },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1A2C1A), Color(0xFF0D1F2D))
                            ),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Panda emoji with happiness scale
                        val pandaEmoji = when {
                            viewModel.pandaHappiness < 0.2f -> "😿"
                            viewModel.pandaHappiness < 0.5f -> "😐"
                            viewModel.pandaHappiness < 0.8f -> "😊"
                            else -> "🤩"
                        }
                        Text(pandaEmoji, fontSize = 44.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Your Panda Friend", fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, color = PrimaryGreen)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                viewModel.getPandaTask(),
                                fontSize = 12.sp, color = TextPrimary, lineHeight = 18.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { viewModel.pandaHappiness },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = when {
                                    viewModel.pandaHappiness < 0.3f -> AccentPink
                                    viewModel.pandaHappiness < 0.7f -> AccentOrange
                                    else -> PrimaryGreen
                                },
                                trackColor = BgCardAlt
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Calorie Ring Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BgCard),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Calories Today", fontSize = 14.sp, color = TextSecondary,
                        fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(16.dp))

                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                        Canvas(modifier = Modifier.size(180.dp)) {
                            // Background ring
                            drawArc(
                                color = Color.White.copy(alpha = 0.07f),
                                startAngle = -90f, sweepAngle = 360f,
                                useCenter = false,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 18.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            )
                            // Progress ring gradient
                            val sweep = animatedProgress * 360f
                            drawArc(
                                brush = Brush.sweepGradient(
                                    0f to PrimaryGreen,
                                    0.5f to AccentOrange,
                                    1f to PrimaryGreen
                                ),
                                startAngle = -90f, sweepAngle = sweep,
                                useCenter = false,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 18.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${viewModel.totalConsumedCalories}",
                                fontSize = 36.sp, fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text("/ ${viewModel.targetCalories}", fontSize = 13.sp, color = TextSecondary)
                            Text("kcal", fontSize = 11.sp, color = TextSecondary)
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Macro Pills
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        MacroPill("Protein", "${viewModel.totalProtein}g", AccentPink, "💪")
                        MacroPill("Carbs", "${viewModel.totalCarbs}g", AccentBlue, "⚡")
                        MacroPill("Fat", "${viewModel.totalFat}g", AccentOrange, "🔥")
                    }

                    Spacer(Modifier.height(20.dp))

                    // Build Plate Button
                    Button(
                        onClick = { navController.navigate("food_library") },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(listOf(PrimaryGreen, Color(0xFF00BFA5))),
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Add, null, tint = Color.Black, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Build a Plate", fontWeight = FontWeight.Bold,
                                    color = Color.Black, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
