package com.example.nutrigenie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NutriGenieApp() }
    }
}

// ---------------- MODEL ----------------

data class Meal(
    val title: String,
    val food: String,
    val recipe: String,
    val calories: Int
)

// ---------------- MAIN ----------------

@Composable
fun NutriGenieApp() {

    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var diet by remember { mutableStateOf("Veg") }
    var allergy by remember { mutableStateOf("") }

    var showResult by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF5F9CFF), Color(0xFF6DE1D2))
                )
            )
            .verticalScroll(scroll)
            .padding(16.dp)
    ) {

        Text("NutriGenie AI", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Text("Advanced Smart Diet Planner", color = Color.White)

        Spacer(modifier = Modifier.height(16.dp))

        // INPUT
        Card(shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {

                Text("User Details", fontWeight = FontWeight.Bold)

                OutlinedTextField(weight, { weight = it }, label = { Text("Weight (kg)") })
                OutlinedTextField(height, { height = it }, label = { Text("Height (cm)") })

                Spacer(modifier = Modifier.height(10.dp))

                Text("Diet Preference")

                Row {
                    SelectButton("Veg", diet == "Veg") { diet = "Veg" }
                    SelectButton("Vegan", diet == "Vegan") { diet = "Vegan" }
                    SelectButton("NonVeg", diet == "NonVeg") { diet = "NonVeg" }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(allergy, { allergy = it }, label = { Text("Allergy") })

                if (error.isNotEmpty()) {
                    Text(error, color = Color.Red)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        if (weight.isBlank() || height.isBlank()) {
                            error = "Enter all details"
                        } else {
                            error = ""
                            showResult = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Generate AI Diet")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // RESULT
        if (showResult) {

            val bmi = calculateBMI(weight, height)
            val category = getBMICategory(bmi)
            val plan = generateSmartDiet(category, diet)
            val totalCalories = plan.sumOf { it.calories }

            Card(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Text("Health Dashboard", fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("BMI: $bmi")
                    Text("Category: $category")

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = (bmi.toFloatOrNull()?.div(40f) ?: 0f),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Personalized Diet Plan", fontWeight = FontWeight.Bold)

                    plan.forEach {
                        AnimatedMealCard(it)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Total Calories: $totalCalories kcal", fontWeight = FontWeight.Bold)

                    if (allergy.isNotEmpty()) {
                        Text("⚠ Avoid: $allergy", color = Color.Red)
                    }
                }
            }
        }
    }
}

// ---------------- ANIMATED CARD ----------------

@Composable
fun AnimatedMealCard(meal: Meal) {

    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Text(
                "${meal.title} - ${meal.food}",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { expanded = !expanded }
            )

            Text("Calories: ${meal.calories} kcal")

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(animationSpec = tween(300)) + expandVertically(),
                exit = fadeOut(animationSpec = tween(200))
            ) {
                Column {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Recipe:")
                    Text(meal.recipe)
                }
            }
        }
    }
}

// ---------------- BUTTON ----------------

@Composable
fun SelectButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color(0xFF4CAF50) else Color.LightGray
        ),
        modifier = Modifier.padding(end = 8.dp)
    ) {
        Text(text)
    }
}

// ---------------- LOGIC ----------------

fun calculateBMI(weight: String, height: String): String {
    return try {
        val w = weight.toFloat()
        val h = height.toFloat() / 100
        String.format("%.2f", w / (h * h))
    } catch (e: Exception) {
        "Invalid"
    }
}

fun getBMICategory(bmi: String): String {
    val b = bmi.toFloatOrNull() ?: return "Unknown"
    return when {
        b < 18.5 -> "Underweight"
        b < 25 -> "Normal"
        else -> "Overweight"
    }
}

fun generateSmartDiet(category: String, diet: String): List<Meal> {

    return when (diet) {

        "Veg" -> listOf(
            Meal("Morning", "Oats", "Boil oats with milk and fruits.", 250),
            Meal("Lunch", "Paneer Curry", "Cook paneer with spices.", 450),
            Meal("Snacks", "Fruit Bowl", "Mix fruits.", 150),
            Meal("Dinner", "Dal Rice", "Cook dal and rice.", 400)
        )

        "Vegan" -> listOf(
            Meal("Morning", "Smoothie", "Blend fruits with almond milk.", 200),
            Meal("Lunch", "Quinoa Veg", "Cook quinoa with vegetables.", 350),
            Meal("Snacks", "Nuts", "Eat raw nuts.", 180),
            Meal("Dinner", "Veg Soup", "Boil vegetables.", 250)
        )

        else -> listOf(
            Meal("Morning", "Eggs", "Cook eggs.", 300),
            Meal("Lunch", "Chicken Curry", "Cook chicken with spices.", 500),
            Meal("Snacks", "Boiled Eggs", "Boil eggs.", 200),
            Meal("Dinner", "Grilled Fish", "Grill fish.", 400)
        )
    }
}