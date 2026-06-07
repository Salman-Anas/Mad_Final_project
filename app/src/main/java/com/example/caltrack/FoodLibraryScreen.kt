package com.example.caltrack

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodLibraryScreen(navController: NavController, viewModel: AppViewModel) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredItems = remember(searchQuery, viewModel.foodDatabase) {
        if (searchQuery.isBlank()) viewModel.foodDatabase.groupBy { it.category }
        else viewModel.foodDatabase
            .filter { it.name.contains(searchQuery, ignoreCase = true) || it.category.contains(searchQuery, ignoreCase = true) }
            .groupBy { it.category }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Food Library", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDark)
            )
        },
        bottomBar = {
            AnimatedVisibility(visible = viewModel.draftPlate.isNotEmpty()) {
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
                        val itemsSelected = viewModel.draftPlate.size
                        Column {
                            Text("$itemsSelected item${if (itemsSelected != 1) "s" else ""} selected",
                                color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text(
                                "${viewModel.draftPlate.sumOf { it.totalCalories }.toInt()} kcal",
                                color = PrimaryGreen, fontSize = 13.sp
                            )
                        }
                        Button(
                            onClick = { navController.navigate("plate_builder") },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Text("Configure Plate →", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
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
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Bar
            item {
                Spacer(Modifier.height(8.dp))
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text("Search biryani, daal, paratha...", color = TextSecondary, fontSize = 14.sp)
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null, tint = TextSecondary)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, null, tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = BgCard,
                        unfocusedContainerColor = BgCard,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = PrimaryGreen
                    )
                )
            }

            // Result count
            if (searchQuery.isNotBlank()) {
                item {
                    val count = filteredItems.values.sumOf { it.size }
                    Text(
                        "$count result${if (count != 1) "s" else ""} for \"$searchQuery\"",
                        fontSize = 13.sp, color = TextSecondary,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            // Food categories
            filteredItems.forEach { (category, items) ->
                item {
                    var expanded by remember { mutableStateOf(searchQuery.isNotBlank()) }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BgCard),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expanded = !expanded }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(PrimaryGreen.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) { Text("🥘", fontSize = 18.sp) }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(category, fontWeight = FontWeight.Bold,
                                            color = TextPrimary, fontSize = 14.sp)
                                        Text("${items.size} items", fontSize = 12.sp, color = TextSecondary)
                                    }
                                }
                                Icon(
                                    if (expanded) Icons.Default.KeyboardArrowUp
                                    else Icons.Default.KeyboardArrowDown,
                                    null, tint = TextSecondary
                                )
                            }

                            AnimatedVisibility(visible = expanded) {
                                Column {
                                    items.forEach { item ->
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { viewModel.addToPlate(item) }
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.name, fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp, color = TextPrimary)
                                                Text(item.servingSize, fontSize = 12.sp, color = TextSecondary)
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text("${item.calories.toInt()} kcal",
                                                    fontSize = 12.sp, color = PrimaryGreen,
                                                    fontWeight = FontWeight.SemiBold)
                                                Box(
                                                    modifier = Modifier.size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(PrimaryGreen.copy(alpha = 0.15f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Add, null,
                                                        tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔍", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("No results for \"$searchQuery\"", color = TextSecondary, fontSize = 15.sp)
                        Text("Try a different name or category", color = TextSecondary.copy(alpha = 0.6f), fontSize = 13.sp)
                    }
                }
            }

            item { Spacer(Modifier.height(100.dp)) }
        }
    }
}
