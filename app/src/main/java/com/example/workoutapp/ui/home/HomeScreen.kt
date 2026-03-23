package com.example.workoutapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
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
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCreateWorkout: () -> Unit,
    onNavigateToWorkoutDetail: (String, String, String) -> Unit,
    onNavigateToCategory: (String) -> Unit,
    onNavigateToGenericDetails: (String) -> Unit,
    onNavigateToProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(1) }
    
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val bgColor = if (isDark) Color(0xFF121212) else Color(0xFFF7F8FA)
    val accentColor = Color(0xFF6366F1) // Purple/Indigo
    val navBarColor = if (isDark) Color(0xFF1E1E1E) else Color.White
    
    Scaffold(
        containerColor = bgColor,
        bottomBar = {
            NavigationBar(
                containerColor = navBarColor,
                tonalElevation = 8.dp,
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Feed") },
                    label = { Text("Feed") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = accentColor,
                        selectedTextColor = accentColor,
                        indicatorColor = accentColor.copy(alpha = 0.1f)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Workouts") },
                    label = { Text("Workouts") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = accentColor,
                        selectedTextColor = accentColor,
                        indicatorColor = accentColor.copy(alpha = 0.1f)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Meals") },
                    label = { Text("Meals") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = accentColor,
                        selectedTextColor = accentColor,
                        indicatorColor = accentColor.copy(alpha = 0.1f)
                    )
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            val headerTitle = when (selectedTab) {
                0 -> "Feed"
                2 -> "Meals"
                else -> "Workouts"
            }
            val headerSub = when (selectedTab) {
                0 -> "Overview of your plans"
                2 -> "Stay healthy with good diet."
                else -> "Don't miss your training"
            }
            
            HomeHeader(
                title = headerTitle,
                subtitle = headerSub,
                onNavigateToProfile = onNavigateToProfile,
                isDark = isDark
            )
            
            when (selectedTab) {
                0 -> FeedTab(paddingValues, onNavigateToWorkoutDetail)
                1 -> WorkoutsTab(paddingValues, viewModel, onNavigateToWorkoutDetail, onNavigateToCategory)
                2 -> MealsTab(paddingValues, onNavigateToGenericDetails)
            }
        }
    }
}

@Composable
fun HomeHeader(title: String, subtitle: String, onNavigateToProfile: () -> Unit, isDark: Boolean) {
    val textColor = if (isDark) Color.White else Color(0xFF1F2937)
    val subTextColor = if (isDark) Color.LightGray else Color(0xFF6B7280)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = subTextColor
                )
            )
        }
        
        Box {
            AsyncImage(
                model = "https://randomuser.me/api/portraits/men/15.jpg",
                contentDescription = "Profile Picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
                    .clickable { onNavigateToProfile() }
            )
        }
    }
}
