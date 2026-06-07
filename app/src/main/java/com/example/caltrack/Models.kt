package com.example.caltrack

import java.util.UUID
import java.time.LocalDate

data class FoodItem(
    val name: String,
    val category: String,
    val servingSize: String,
    val baseWeight: Double,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double
)

data class PlateItem(
    val id: String = UUID.randomUUID().toString(),
    val foodItem: FoodItem,
    val isWeightMode: Boolean = false,
    val inputAmount: String = "1.0"
) {
    val amount get() = inputAmount.toDoubleOrNull() ?: 0.0
    val ratio get() = if (isWeightMode) amount / foodItem.baseWeight else amount
    val totalCalories get() = foodItem.calories * ratio
    val totalProtein get() = foodItem.protein * ratio
    val totalCarbs get() = foodItem.carbs * ratio
    val totalFat get() = foodItem.fat * ratio
}

data class ConsumedMealCombo(
    val id: String = UUID.randomUUID().toString(),
    val date: LocalDate,
    val mealName: String,
    val items: List<PlateItem>
) {
    val totalCalories get() = items.sumOf { it.totalCalories }
    val totalProtein get() = items.sumOf { it.totalProtein }
    val totalCarbs get() = items.sumOf { it.totalCarbs }
    val totalFat get() = items.sumOf { it.totalFat }
}
