package com.example.caltrack

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlateBuilderScreen(navController: NavController, viewModel: AppViewModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configure Plate", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDark)
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgCard)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val totalPlateCals = viewModel.draftPlate.sumOf { it.totalCalories }.toInt()
                    Column {
                        Text("Plate Total", fontSize = 12.sp, color = TextSecondary)
                        Text("$totalPlateCals kcal", fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp, color = PrimaryGreen)
                    }
                    Button(
                        onClick = {
                            viewModel.savePlateToDiary()
                            navController.popBackStack("main", inclusive = false)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Text("✅  Log Meal", color = Color.Black, fontWeight = FontWeight.Bold,
                            fontSize = 15.sp)
                    }
                }
            }
        },
        containerColor = BgDark
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Meal Name
            item {
                OutlinedTextField(
                    value = viewModel.draftMealName,
                    onValueChange = { viewModel.draftMealName = it },
                    label = { Text("Meal Name", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = PrimaryGreen
                    )
                )
            }

            itemsIndexed(viewModel.draftPlate) { index, plateItem ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BgCard),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(plateItem.foodItem.name, fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp, color = TextPrimary)
                                Text("Base: ${plateItem.foodItem.servingSize}",
                                    fontSize = 12.sp, color = TextSecondary)
                            }
                            IconButton(
                                onClick = { viewModel.removeFromPlate(index) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Close, null, tint = AccentPink,
                                    modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val newMode = !plateItem.isWeightMode
                                    val newAmount = if (newMode) plateItem.foodItem.baseWeight.toString() else "1.0"
                                    viewModel.updatePlateItem(index, plateItem.copy(isWeightMode = newMode, inputAmount = newAmount))
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(if (plateItem.isWeightMode) "Grams" else "Servings",
                                    color = PrimaryGreen, fontSize = 13.sp)
                            }

                            OutlinedTextField(
                                value = plateItem.inputAmount,
                                onValueChange = { viewModel.updatePlateItem(index, plateItem.copy(inputAmount = it)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryGreen,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    cursorColor = PrimaryGreen
                                )
                            )

                            Text("${plateItem.totalCalories.toInt()} kcal",
                                fontWeight = FontWeight.ExtraBold, fontSize = 14.sp,
                                color = PrimaryGreen)
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MacroChip("P ${plateItem.totalProtein.toInt()}g", AccentPink)
                            MacroChip("C ${plateItem.totalCarbs.toInt()}g", AccentBlue)
                            MacroChip("F ${plateItem.totalFat.toInt()}g", AccentOrange)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}
