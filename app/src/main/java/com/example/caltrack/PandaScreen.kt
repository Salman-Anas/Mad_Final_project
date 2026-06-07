package com.example.caltrack

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PandaScreen(navController: NavController, viewModel: AppViewModel) {
    val happiness = viewModel.pandaHappiness
    val task = viewModel.getPandaTask()

    // Bounce animation
    val infiniteTransition = rememberInfiniteTransition(label = "panda")
    val bounceY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (happiness > 0.7f) -14f else if (happiness > 0.4f) -6f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )
    val scaleAnim by infiniteTransition.animateFloat(
        initialValue = 0.97f, targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "scale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "glow"
    )

    val pandaEmoji = when {
        happiness < 0.1f -> "😭"
        happiness < 0.25f -> "😿"
        happiness < 0.5f -> "😐"
        happiness < 0.7f -> "😊"
        happiness < 0.9f -> "😁"
        else -> "🥳"
    }

    val pandaMoodLabel = when {
        happiness < 0.1f -> "STARVING"
        happiness < 0.25f -> "Very Sad"
        happiness < 0.5f -> "Hungry"
        happiness < 0.7f -> "Content"
        happiness < 0.9f -> "Happy!"
        else -> "OVERJOYED!!"
    }

    val bgGradient = when {
        happiness < 0.3f -> Brush.verticalGradient(listOf(Color(0xFF1A0A0A), Color(0xFF0D0D0D)))
        happiness < 0.6f -> Brush.verticalGradient(listOf(Color(0xFF1A1200), Color(0xFF0D0D0D)))
        else -> Brush.verticalGradient(listOf(Color(0xFF0D2010), Color(0xFF0A1A1A)))
    }

    val moodColor = when {
        happiness < 0.3f -> AccentPink
        happiness < 0.6f -> AccentOrange
        else -> PrimaryGreen
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panda Companion", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDark)
            )
        },
        containerColor = BgDark
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(bgGradient)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item { Spacer(Modifier.height(24.dp)) }

            // Main Panda Display
            item {
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .offset(y = bounceY.dp)
                        .scale(scaleAnim),
                    contentAlignment = Alignment.Center
                ) {
                    // Glow circle behind panda
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .clip(CircleShape)
                            .background(moodColor.copy(alpha = glowAlpha * 0.2f))
                    )
                    Text(pandaEmoji, fontSize = 120.sp)
                }
            }

            // Mood Label
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(moodColor.copy(alpha = 0.2f), moodColor.copy(alpha = 0.05f))
                                )
                            )
                            .border(1.dp, moodColor.copy(alpha = 0.4f), RoundedCornerShape(30.dp))
                            .padding(horizontal = 24.dp, vertical = 8.dp)
                    ) {
                        Text(
                            pandaMoodLabel,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = moodColor,
                            letterSpacing = 2.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Happiness: ${(happiness * 100).toInt()}%",
                        fontSize = 14.sp, color = TextSecondary
                    )
                }
            }

            // Happiness Bar
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BgCard),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Happiness Meter", fontWeight = FontWeight.Bold,
                                fontSize = 14.sp, color = TextPrimary)
                            Text("${(happiness * 100).toInt()}/100",
                                fontWeight = FontWeight.Bold, color = moodColor)
                        }
                        Spacer(Modifier.height(12.dp))
                        val animH by animateFloatAsState(targetValue = happiness, animationSpec = tween(1200), label = "animHappiness")
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth().height(18.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animH).height(18.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            when {
                                                happiness < 0.3f -> listOf(AccentPink, Color(0xFFFF1744))
                                                happiness < 0.6f -> listOf(AccentOrange, Color(0xFFFFD600))
                                                else -> listOf(PrimaryGreen, Color(0xFF00E5FF))
                                            }
                                        )
                                    )
                            )
                            // Emoji markers
                            Row(
                                modifier = Modifier.fillMaxWidth().height(18.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(5) {
                                    Box(modifier = Modifier.size(4.dp).clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.3f)))
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("😭 Empty", fontSize = 10.sp, color = TextSecondary)
                            Text("🥳 Goal!", fontSize = 10.sp, color = TextSecondary)
                        }
                    }
                }
            }

            // Daily Task from Panda
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, moodColor.copy(alpha = 0.3f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(moodColor.copy(alpha = 0.07f), BgCard)
                                ),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Text("📋  Today's Mission", fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp, color = moodColor)
                            Spacer(Modifier.height(10.dp))
                            Text(task, fontSize = 15.sp, color = TextPrimary, lineHeight = 24.sp)
                        }
                    }
                }
            }

            // Today's nutrition summary for panda context
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BgCard),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("What Panda sees today", fontWeight = FontWeight.Bold,
                            fontSize = 14.sp, color = TextPrimary)
                        Spacer(Modifier.height(16.dp))
                        PandaNutrientRow("🔥 Calories", viewModel.totalConsumedCalories.toFloat(),
                            viewModel.targetCalories.toFloat(), "kcal", PrimaryGreen)
                        Spacer(Modifier.height(10.dp))
                        PandaNutrientRow("💪 Protein", viewModel.totalProtein.toFloat(),
                            viewModel.targetProtein.toFloat(), "g", AccentPink)
                        Spacer(Modifier.height(10.dp))
                        PandaNutrientRow("🥑 Fat", viewModel.totalFat.toFloat(),
                            viewModel.targetFat.toFloat(), "g", AccentOrange)
                    }
                }
            }

            // Feed Panda button
            item {
                Button(
                    onClick = { navController.navigate("food_library") },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(moodColor, moodColor.copy(alpha = 0.7f))
                                ),
                                RoundedCornerShape(18.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🍽️", fontSize = 20.sp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Feed the Panda!",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = if (happiness > 0.6f) Color.Black else Color.White
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}
