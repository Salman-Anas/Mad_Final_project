package com.example.caltrack

import android.content.Context
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import java.io.BufferedReader
import java.io.InputStreamReader
import java.time.LocalDate

class AppViewModel : ViewModel() {
    var targetCalories by mutableIntStateOf(2000)
    var targetProtein by mutableIntStateOf(120)  // grams
    var targetFat by mutableIntStateOf(65)       // grams
    var consumedMeals = mutableStateListOf<ConsumedMealCombo>()
    var currentDate by mutableStateOf(LocalDate.now())

    var draftPlate = mutableStateListOf<PlateItem>()
    var draftMealName by mutableStateOf("Breakfast Combo")

    val todayMeals: List<ConsumedMealCombo> get() = consumedMeals.filter { it.date == currentDate }
    val totalConsumedCalories: Int get() = todayMeals.sumOf { it.totalCalories }.toInt()
    val totalProtein: Int get() = todayMeals.sumOf { it.totalProtein }.toInt()
    val totalCarbs: Int get() = todayMeals.sumOf { it.totalCarbs }.toInt()
    val totalFat: Int get() = todayMeals.sumOf { it.totalFat }.toInt()

    var foodDatabase by mutableStateOf<List<FoodItem>>(emptyList())

    // Panda happiness: 0f (sad) to 1f (very happy)
    val pandaHappiness: Float
        get() {
            val calRatio = totalConsumedCalories.toFloat() / targetCalories.toFloat()
            return calRatio.coerceIn(0f, 1f)
        }

    // Dynamic panda task based on what macros are lacking
    fun getPandaTask(): String {
        val proteinRatio = totalProtein.toFloat() / targetProtein
        val fatRatio = totalFat.toFloat() / targetFat
        val calRatio = totalConsumedCalories.toFloat() / targetCalories
        return when {
            calRatio == 0f -> "🐼 Panda is starving! Log your first meal now!"
            calRatio < 0.3f -> "🌱 Panda is very hungry — eat more today to wake him up!"
            proteinRatio < 0.4f -> "💪 Panda needs PROTEIN — add daal, chicken or eggs!"
            fatRatio < 0.4f -> "🥑 Panda wants healthy fats — try nuts, ghee or avocado!"
            calRatio < 0.6f -> "🍚 Keep eating! Panda is getting there — add a snack!"
            proteinRatio < 0.7f -> "🥩 Boost protein to make Panda jump with joy!"
            calRatio < 0.9f -> "🎉 Almost there! One more meal to fully feed Panda!"
            calRatio >= 1f -> "🎊 Panda is OVERJOYED! You hit your goal today!"
            else -> "😊 Panda is happy — keep it up!"
        }
    }

    private val quotes = listOf(
        "\"Let food be thy medicine and medicine be thy food.\" — Hippocrates",
        "\"Take care of your body. It's the only place you have to live.\" — Jim Rohn",
        "\"To eat is a necessity, but to eat intelligently is an art.\" — La Rochefoucauld",
        "\"The food you eat can be either the safest & most powerful form of medicine, or the slowest form of poison.\"",
        "\"Your diet is a bank account. Good food choices are good investments.\" — Bethenny Frankel",
        "\"Don't eat less, eat right.\"",
        "\"Every time you eat is an opportunity to nourish your body.\"",
        "\"Small steps every day lead to big results.\"",
        "\"Strive for progress, not perfection.\""
    )

    fun getQuoteForToday(): String = quotes[(currentDate.toEpochDay() % quotes.size).toInt()]

    fun loadDatabase(context: Context) {
        if (foodDatabase.isNotEmpty()) return
        val items = mutableListOf<FoodItem>()
        try {
            val inputStream = context.resources.openRawResource(R.raw.food_db)
            val reader = BufferedReader(InputStreamReader(inputStream))
            reader.readLine()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val tokens = line!!.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)".toRegex())
                if (tokens.size >= 8) {
                    val servingStr = tokens[2]
                    val extractedWeight = servingStr.takeWhile { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 100.0
                    items.add(
                        FoodItem(
                            name = tokens[0].trim('"'),
                            category = tokens[1],
                            servingSize = servingStr,
                            baseWeight = extractedWeight,
                            calories = tokens[3].toDoubleOrNull() ?: 0.0,
                            protein = tokens[4].toDoubleOrNull() ?: 0.0,
                            carbs = tokens[5].toDoubleOrNull() ?: 0.0,
                            fat = tokens[6].toDoubleOrNull() ?: 0.0
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        foodDatabase = items
    }

    fun addToPlate(food: FoodItem) { draftPlate.add(PlateItem(foodItem = food)) }
    fun updatePlateItem(index: Int, newItem: PlateItem) { draftPlate[index] = newItem }
    fun removeFromPlate(index: Int) { draftPlate.removeAt(index) }

    fun savePlateToDiary() {
        if (draftPlate.isNotEmpty()) {
            consumedMeals.add(
                ConsumedMealCombo(date = currentDate, mealName = draftMealName, items = draftPlate.toList())
            )
            draftPlate.clear()
            draftMealName = "Combo Meal"
        }
    }
}
