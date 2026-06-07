package com.example.caltrack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.*

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: AppViewModel = viewModel()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.loadDatabase(context) }

    NavHost(navController = navController, startDestination = "main") {
        composable("main") { MainTabsScreen(navController, viewModel) }
        composable("food_library") { FoodLibraryScreen(navController, viewModel) }
        composable("plate_builder") { PlateBuilderScreen(navController, viewModel) }
        composable("panda") { PandaScreen(navController, viewModel) }
    }
}

@Composable
fun MainTabsScreen(navController: NavController, viewModel: AppViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("🏠 Home", "🍽️ Diary", "📊 Stats", "🐼 Panda")

    Column(modifier = Modifier.fillMaxSize().background(BgDark)) {
        // Custom Tab Row with margin at top to lower it
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(BgCard)
                .padding(top = 32.dp, bottom = 0.dp) // Added more top padding
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = BgCard,
                contentColor = PrimaryGreen,
                indicator = { tabPositions ->
                    Box(
                        Modifier
                            .tabIndicatorOffset(tabPositions[selectedTab])
                            .height(3.dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(
                                Brush.horizontalGradient(listOf(PrimaryGreen, AccentOrange))
                            )
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            if (index == 3) navController.navigate("panda")
                            else selectedTab = index
                        },
                        text = {
                            Text(
                                title,
                                fontSize = 13.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) PrimaryGreen else TextSecondary
                            )
                        }
                    )
                }
            }
        }

        // Tab Content
        when (selectedTab) {
            0 -> HomeTab(navController, viewModel)
            1 -> DiaryTab(navController, viewModel)
            2 -> StatsTab(viewModel)
        }
    }
}
