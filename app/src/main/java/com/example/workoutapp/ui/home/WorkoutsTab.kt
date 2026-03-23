package com.example.workoutapp.ui.home

import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import kotlin.math.absoluteValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun WorkoutsTab(
    paddingValues: PaddingValues,
    viewModel: HomeViewModel,
    onNavigateToWorkoutDetail: (String, String, String) -> Unit,
    onNavigateToCategory: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val textColor = if (isDark) Color.White else Color(0xFF1F2937)
    val cardBgColor = if (isDark) Color(0xFF1E1E1E) else Color.White
    val accentColor = Color(0xFF6366F1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .padding(bottom = 100.dp), // Clear Fab / BottomNav
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        
        // Your Workout Carousel
        val carouselItems = listOf(
            Triple("Daily Push", "https://sample-videos.com/video321/mp4/720/big_buck_bunny_720p_1mb.mp4", "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?q=80&w=600"),
            Triple("Core Burner", "none", "https://images.unsplash.com/photo-1518611012118-696072aa579a?q=80&w=600"),
            Triple("Leg Day", "none", "https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?q=80&w=600"),
            Triple("Upper Body", "none", "https://images.unsplash.com/photo-1581009146145-b5ef050c2e1e?q=80&w=600"),
            Triple("Stretching", "none", "https://images.unsplash.com/photo-1552825484-9dbb5f939aee?q=80&w=600")
        )
        val pagerState = rememberPagerState(initialPage = Int.MAX_VALUE / 2, pageCount = { Int.MAX_VALUE })

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Your workout",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = textColor)
            )
            
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(end = 64.dp), // Leaves room for adjacent card to peek
                pageSpacing = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val actualPage = page % carouselItems.size
                val item = carouselItems[actualPage]
                
                // Calculate properties for the "peeking" scale/blur effect
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                
                val scale = lerp(
                    start = 0.85f,
                    stop = 1f,
                    fraction = 1f - pageOffset.coerceIn(0f, 1f)
                )
                
                val alpha = lerp(
                    start = 0.5f,
                    stop = 1f,
                    fraction = 1f - pageOffset.coerceIn(0f, 1f)
                )
                
                // A rudimentary way to fake blur in compose is layering a tinted overlay 
                // Alternatively, androidx.compose.ui.draw.blur requires Android 12+. We stick to alpha.
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                        .clip(RoundedCornerShape(32.dp))
                        .background(cardBgColor)
                        .clickable {
                            val safeUrl = URLEncoder.encode(item.second, StandardCharsets.UTF_8.toString())
                            val safeTitle = URLEncoder.encode(item.first, StandardCharsets.UTF_8.toString())
                            val safeDesc = URLEncoder.encode("Enjoy this intensive ${item.first} session.", StandardCharsets.UTF_8.toString())
                            onNavigateToWorkoutDetail(safeTitle, safeUrl, safeDesc)
                        }
                ) {
                    AsyncImage(
                        model = item.third,
                        contentDescription = item.first,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    
                    // Pill overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Intermediate", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentColor)
                    }
                    
                    // Bottom text
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Text(item.first, style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.ExtraBold))
                        Text("08:00", style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.ExtraBold))
                    }
                }
            }
        }
        
        // Categories
        var selectedCategory by remember { mutableStateOf("Pilates") }
        val categories = listOf("Pilates", "HIIT", "Yoga", "Boxing", "Cardio")
        
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Categories",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = textColor)
                )
                Text(
                    text = "View all",
                    style = MaterialTheme.typography.bodySmall.copy(color = accentColor, fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.clickable { onNavigateToCategory("All Categories") }
                )
            }
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(32.dp))
                            .background(if (isSelected) accentColor else cardBgColor)
                            .clickable { 
                                selectedCategory = category
                                onNavigateToCategory(category)
                            }
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) Color.White else if (isDark) Color.LightGray else Color.DarkGray
                            )
                        )
                    }
                }
            }
        }
        
        // Programs (Exercises from Backend)
        val exercises by viewModel.exercises.collectAsState()
        
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Programs",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = textColor)
                )
                Text(
                    text = "View all",
                    style = MaterialTheme.typography.bodySmall.copy(color = accentColor, fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.clickable { }
                )
            }
            
            if (exercises.isEmpty()) {
                // Feature Mock Data since local server DB might be offline
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(listOf(
                        Triple("Full Body Core", "Chest & Abs", "https://images.unsplash.com/photo-1518611012118-696072aa579a?q=80&w=600"),
                        Triple("Lower Body Power", "Legs", "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?q=80&w=600"),
                        Triple("Upper Strength", "Arms", "https://images.unsplash.com/photo-1581009146145-b5ef050c2e1e?q=80&w=600")
                    )) { mock ->
                        ProgramCard(
                            image = mock.third,
                            title = mock.first,
                            subtitle = mock.second,
                            isDark = isDark,
                            cardBgColor = cardBgColor,
                            onClick = {
                                val safeTitle = java.net.URLEncoder.encode(mock.first, StandardCharsets.UTF_8.toString())
                                val safeDesc = java.net.URLEncoder.encode("Great mock workout for ${mock.second}", StandardCharsets.UTF_8.toString())
                                onNavigateToWorkoutDetail(safeTitle, "none", safeDesc)
                            }
                        )
                    }
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(exercises) { exercise ->
                        ProgramCard(
                            image = "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?q=80&w=600",
                            title = exercise.name,
                            subtitle = exercise.muscleGroup,
                            isDark = isDark,
                            cardBgColor = cardBgColor,
                            onClick = {
                                val safeUrl = if (exercise.videoUrl.isNullOrBlank()) "none" else URLEncoder.encode(exercise.videoUrl, StandardCharsets.UTF_8.toString())
                                val safeTitle = java.net.URLEncoder.encode(exercise.name, StandardCharsets.UTF_8.toString())
                                val safeDesc = java.net.URLEncoder.encode(exercise.description ?: "No description available", StandardCharsets.UTF_8.toString())
                                onNavigateToWorkoutDetail(safeTitle, safeUrl, safeDesc)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProgramCard(image: String, title: String, subtitle: String, isDark: Boolean, cardBgColor: Color, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(140.dp)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(cardBgColor)
        ) {
            AsyncImage(
                model = image,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Floating icon overlay mimicking mockup
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = null,
                    tint = Color(0xFF6366F1),
                    modifier = Modifier.align(Alignment.Center).size(18.dp)
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = if(isDark) Color.White else Color(0xFF1F2937))
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray, fontWeight = FontWeight.SemiBold)
            )
        }
    }
}
