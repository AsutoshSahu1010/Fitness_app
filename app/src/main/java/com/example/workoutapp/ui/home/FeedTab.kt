package com.example.workoutapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import kotlin.math.absoluteValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun FeedTab(paddingValues: PaddingValues, onNavigateToWorkoutDetail: (String, String, String) -> Unit) {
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
            .padding(top = 16.dp, bottom = 100.dp), // Extra bottom padding for fab/nav overlap
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        
        // Header is handled by HomeHeader composable in HomeScreen.kt now
        
        // Large Image Cards (Swipeable Stack)
        val initialCards = listOf(
            Triple("https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?q=80&w=800", "Be Strong\nStay Healthy", "Yoga Basics"),
            Triple("https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?q=80&w=800", "Keep pushing\nyour limits", "HIIT Cardio"),
            Triple("https://images.unsplash.com/photo-1518611012118-696072aa579a?q=80&w=800", "Breathe\nand Relax", "Meditation"),
            Triple("https://images.unsplash.com/photo-1534438327276-14e5300c3a48?q=80&w=800", "Build\nMuscle", "Strength Training"),
            Triple("https://images.unsplash.com/photo-1599058917212-d750089bc07e?q=80&w=800", "Morning\nRun", "Endurance")
        )
        val cards = remember { mutableStateListOf(*initialCards.toTypedArray()) }
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(350.dp),
            contentAlignment = Alignment.Center
        ) {
            if (cards.isEmpty()) {
                Text("You're all caught up!", color = Color.Gray)
            } else {
                cards.reversed().forEachIndexed { reversedIndex, cardData ->
                    val index = cards.size - 1 - reversedIndex
                    val imageUrl = cardData.first
                    val title = cardData.second
                    var offsetX by remember { mutableFloatStateOf(0f) }
                    var offsetY by remember { mutableFloatStateOf(0f) }
                    
                    // Only the top card is interactive
                    val isTopCard = index == 0
                    
                    val rotation = offsetX / 20f
                    val scale = if (isTopCard) 1f else 1f - (index * 0.05f)
                    val yOffset = if (isTopCard) 0.dp else (index * 12).dp
                    
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(y = yOffset)
                            .zIndex(cards.size - index.toFloat())
                            .graphicsLayer {
                                translationX = offsetX
                                translationY = offsetY
                                rotationZ = rotation
                                scaleX = scale
                                scaleY = scale
                                alpha = if (index > 2) 0f else 1f // Hide deep cards
                            }
                            .clip(RoundedCornerShape(32.dp))
                            .background(cardBgColor)
                            .clickable {
                                if (isTopCard) {
                                    val desc = java.net.URLEncoder.encode("Enjoy this ${cardData.third} session!", "UTF-8")
                                    onNavigateToWorkoutDetail(title, "none", desc)
                                }
                            }
                            .pointerInput(Unit) {
                                if (isTopCard) {
                                    detectDragGestures(
                                        onDragEnd = {
                                            if (offsetX.absoluteValue > 300f) {
                                              // Swipe confirmed, push to back to LOOP!
                                              val swipedCard = cards.removeAt(0)
                                              cards.add(swipedCard)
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
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Feed Card",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f))
                        )
                        Text(
                            text = if (index == 0) "Be Strong\nStay Healthy" else "Keep pushing\nyour limits",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }

        // This Week's Goals
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "This week's goals",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                )
                Text(
                    text = "Overview", 
                    color = accentColor, 
                    fontSize = 14.sp, 
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { 
                        // Typically goes to a Progress Screen
                        onNavigateToWorkoutDetail("Weekly Progress", "none", "Overview of your week")
                    }
                )
            }

            GoalRow(icon = Icons.Default.PlayArrow, title = "Workout", status = "0/5", isDark = isDark, onClick = { onNavigateToWorkoutDetail("Workout", "none", "Start your next session") })
            GoalRow(icon = Icons.Default.Favorite, title = "Meals", status = "0/7", isDark = isDark, onClick = { onNavigateToWorkoutDetail("Meals", "none", "Plan your meals") })
            GoalRowWithAction(icon = Icons.Default.Person, title = "Walking", isDark = isDark)
            GoalRowWithAction(icon = Icons.Default.Build, title = "Bicycle", isDark = isDark)
        }
    }
}

@Composable
fun GoalRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, status: String, isDark: Boolean, onClick: () -> Unit) {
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
        }
        Text(text = status, fontWeight = FontWeight.Bold, color = textColor)
    }
}

@Composable
fun GoalRowWithAction(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, isDark: Boolean) {
    val textColor = if (isDark) Color.White else Color(0xFF1F2937)
    val bgColor = if (isDark) Color(0xFF1E1E1E) else Color.White
    val accentColor = Color(0xFF6366F1)
    
    var isTracking by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .padding(8.dp)
            .padding(start = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(icon, contentDescription = title, tint = if (isTracking) accentColor else Color.Gray, modifier = Modifier.size(24.dp))
            Text(text = title, fontWeight = FontWeight.SemiBold, color = textColor)
        }
        
        Button(
            onClick = { isTracking = !isTracking },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isTracking) Color.LightGray.copy(alpha=0.2f) else accentColor,
                contentColor = if (isTracking) accentColor else Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(36.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isTracking) 0.dp else 2.dp)
        ) {
            if (isTracking) {
                Icon(Icons.Default.Check, contentDescription = "Tracking", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(if (isTracking) "Tracking" else "Track", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}
