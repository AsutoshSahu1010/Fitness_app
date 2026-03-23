package com.example.workoutapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.absoluteValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import coil.compose.AsyncImage

@Composable
fun MealsTab(paddingValues: PaddingValues, onNavigateToGenericDetails: (String) -> Unit = {}) {
    val isDark = isSystemInDarkTheme()
    val textColor = if (isDark) Color.White else Color(0xFF1F2937)
    val subTextColor = if (isDark) Color.LightGray else Color(0xFF6B7280)
    val cardBgColor = if (isDark) Color(0xFF1E1E1E) else Color.White
    val accentColor = Color(0xFF6366F1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp, horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        
        // Plan / Discover Tabs
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Plan", fontWeight = FontWeight.Bold, color = textColor)
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(textColor))
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Discover", fontWeight = FontWeight.SemiBold, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Color.Transparent))
            }
        }

        Text(
            text = "Today's meals",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        )

        // Meal Time Chips
        var selectedMeal by remember { mutableStateOf("Lunch") }
        val meals = listOf("Breakfast", "Lunch", "Snack", "Dinner")

        LazyRow(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            items(meals) { meal ->
                val isSelected = selectedMeal == meal
                Text(
                    text = meal,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (isSelected) textColor else Color.Gray,
                    fontSize = 15.sp,
                    modifier = Modifier.clickable { selectedMeal = meal }
                )
            }
        }

        // Animated Swipeable Meal Stack
        val allMeals = mapOf(
            "Breakfast" to listOf(
                Triple("https://images.unsplash.com/photo-1546069901-ba9599a7e63c?q=80&w=800", "Avocado Toast", "10 min, 300 cal"),
                Triple("https://images.unsplash.com/photo-1494859802809-d069c3b0126a?q=80&w=800", "Oatmeal Bowl", "5 min, 250 cal"),
                Triple("https://images.unsplash.com/photo-1482049016688-2d3e1b311543?q=80&w=800", "Pancakes", "20 min, 500 cal")
            ),
            "Lunch" to listOf(
                Triple("https://images.unsplash.com/photo-1546069901-ba9599a7e63c?q=80&w=800", "Healthy Bowl", "25 min, 350 cal"),
                Triple("https://images.unsplash.com/photo-1512621776951-a57141f2eefd?q=80&w=800", "Cobb Salad", "30 min, 450 cal"),
                Triple("https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?q=80&w=800", "Chicken Wrap", "15 min, 400 cal")
            ),
            "Snack" to listOf(
                Triple("https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?q=80&w=800", "Protein Shake", "5 min, 150 cal"),
                Triple("https://images.unsplash.com/photo-1494859802809-d069c3b0126a?q=80&w=800", "Fruit Platter", "5 min, 100 cal")
            ),
            "Dinner" to listOf(
                Triple("https://images.unsplash.com/photo-1512621776951-a57141f2eefd?q=80&w=800", "Grilled Salmon", "35 min, 550 cal"),
                Triple("https://images.unsplash.com/photo-1546069901-ba9599a7e63c?q=80&w=800", "Steak & Veggies", "40 min, 700 cal"),
                Triple("https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?q=80&w=800", "Pasta Primavera", "30 min, 600 cal")
            )
        )
        
        val mealCards = remember { mutableStateListOf<Triple<String, String, String>>() }
        LaunchedEffect(selectedMeal) {
            mealCards.clear()
            mealCards.addAll(allMeals[selectedMeal] ?: emptyList())
        }
        var savedMeals by remember { mutableStateOf(0) }
        
        Box(
            modifier = Modifier.fillMaxWidth().height(380.dp),
            contentAlignment = Alignment.Center
        ) {
            if (mealCards.isEmpty()) {
                Text("No more meals planned.", color = Color.Gray)
            } else {
                mealCards.reversed().forEachIndexed { reversedIndex, mealData ->
                    val index = mealCards.size - 1 - reversedIndex
                    var offsetX by remember { mutableFloatStateOf(0f) }
                    var offsetY by remember { mutableFloatStateOf(0f) }
                    
                    val isTopCard = index == 0
                    val rotation = offsetX / 25f
                    val scale = if (isTopCard) 1f else 1f - (index * 0.05f)
                    val yOffset = if (isTopCard) 0.dp else (index * 12).dp
                    
                    var isShowingIngredients by remember { mutableStateOf(false) }
                    var servingSize by remember { mutableIntStateOf(1) }

                    Card(
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 4.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(y = yOffset)
                            .zIndex(mealCards.size - index.toFloat())
                            .graphicsLayer {
                                translationX = offsetX
                                translationY = offsetY
                                rotationZ = rotation
                                scaleX = scale
                                scaleY = scale
                                alpha = if (index > 2) 0f else 1f
                            }
                            .pointerInput(Unit) {
                                if (isTopCard && !isShowingIngredients) {
                                    detectDragGestures(
                                        onDragEnd = {
                                            if (offsetX > 300f) {
                                                // Swiped Right - DONE
                                                mealCards.removeAt(0)
                                                savedMeals++
                                            } else if (offsetX < -300f) {
                                                // Swiped Left - SKIP
                                                mealCards.removeAt(0)
                                            } else {
                                                offsetX = 0f
                                                offsetY = 0f
                                            }
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            offsetX += dragAmount.x
                                            offsetY += dragAmount.y
                                        }
                                    )
                                }
                            }
                    ) {
                        if (isShowingIngredients) {
                            Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                                Text("Ingredients", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                // Editable Serving Size
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Servings:", color = textColor, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    IconButton(
                                        onClick = { if (servingSize > 1) servingSize-- },
                                        modifier = Modifier.size(32.dp).background(Color(0xFFF3F4F6), CircleShape)
                                    ) { Text("-", fontWeight = FontWeight.Bold, color = Color.Black) }
                                    Text("$servingSize", modifier = Modifier.padding(horizontal = 16.dp), color = textColor, fontWeight = FontWeight.Bold)
                                    IconButton(
                                        onClick = { servingSize++ },
                                        modifier = Modifier.size(32.dp).background(Color(0xFFF3F4F6), CircleShape)
                                    ) { Text("+", fontWeight = FontWeight.Bold, color = Color.Black) }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Text("• ${2 * servingSize} Cups Mixed Greens", color = subTextColor, modifier = Modifier.padding(bottom=4.dp))
                                Text("• ${0.5 * servingSize} Avocado (Sliced)", color = subTextColor, modifier = Modifier.padding(bottom=4.dp))
                                Text("• ${4 * servingSize}oz Grilled Chicken", color = subTextColor, modifier = Modifier.padding(bottom=4.dp))
                                Text("• ${1 * servingSize} Egg (Hard boiled)", color = subTextColor, modifier = Modifier.padding(bottom=4.dp))
                                Text("• Balsamic Vinaigrette", color = subTextColor, modifier = Modifier.padding(bottom=4.dp))
                                Spacer(modifier = Modifier.weight(1f))
                                Button(
                                    onClick = { isShowingIngredients = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text("Back to Recipe", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = mealData.first,
                                    contentDescription = mealData.second,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().weight(1f)
                                )
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(mealData.second, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = textColor)
                                    Text(mealData.third, color = Color.Gray, fontSize = 14.sp)
                                    
                                    Spacer(modifier = Modifier.height(20.dp))
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(onClick = { if (isTopCard) mealCards.removeAt(0) }) {
                                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = accentColor)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Skip", color = textColor, fontWeight = FontWeight.SemiBold)
                                        }
                                        TextButton(onClick = { isShowingIngredients = true }) {
                                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = accentColor)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Change", color = textColor, fontWeight = FontWeight.SemiBold)
                                        }
                                        TextButton(onClick = { 
                                            if (isTopCard) {
                                                mealCards.removeAt(0)
                                                savedMeals++
                                            }
                                        }) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = accentColor)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Done", color = textColor, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom List
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ListRow(icon = Icons.Default.DateRange, title = "Upcoming days", isDark = isDark, onClick = { onNavigateToGenericDetails("Upcoming days") })
            ListRow(icon = Icons.Default.FavoriteBorder, title = "Favorites", badgeCount = if(savedMeals > 0) savedMeals.toString() else null, isDark = isDark, onClick = { onNavigateToGenericDetails("Favorites") })
        }
        
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun ListRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, badgeCount: String? = null, isDark: Boolean, onClick: () -> Unit) {
    val textColor = if (isDark) Color.White else Color(0xFF1F2937)
    val bgColor = if (isDark) Color(0xFF1E1E1E) else Color.White

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(icon, contentDescription = title, tint = Color.Gray, modifier = Modifier.size(24.dp))
            Text(text = title, fontWeight = FontWeight.SemiBold, color = textColor)
            if (badgeCount != null) {
                Box(
                    modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFF6366F1)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(badgeCount, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
    }
}
