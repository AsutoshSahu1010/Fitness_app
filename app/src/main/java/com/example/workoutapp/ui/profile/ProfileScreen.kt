package com.example.workoutapp.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import com.example.workoutapp.ui.components.bounceClick

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    
    val userName = sharedPrefs.getString("name", "Alex Johnson") ?: "Alex Johnson"
    val userEmail = sharedPrefs.getString("email", "alex.j@example.com") ?: "alex.j@example.com"
    
    // Photo cycling
    val photos = listOf(
        "https://randomuser.me/api/portraits/men/15.jpg", 
        "https://randomuser.me/api/portraits/women/44.jpg", 
        "https://randomuser.me/api/portraits/men/32.jpg",
        "https://randomuser.me/api/portraits/women/12.jpg"
    )
    var photoIndex by remember { mutableIntStateOf(0) }
    
    val systemDark = isSystemInDarkTheme()
    var isDarkState by remember { mutableStateOf(sharedPrefs.getBoolean("isDark", systemDark)) }
    val isDark = isDarkState // Override system theme with local
    
    val bgColor = if (isDark) Color(0xFF121212) else Color(0xFFF7F8FA)
    val cardBg = if (isDark) Color(0xFF1E1E1E) else Color.White
    val textColor = if (isDark) Color.White else Color(0xFF1F2937)
    val accentColor = Color(0xFF6366F1)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        },
        containerColor = bgColor
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = photos[photoIndex],
                contentDescription = "Profile Picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
                    .bounceClick {
                        photoIndex = (photoIndex + 1) % photos.size
                    }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(userName, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
            Text(userEmail, color = Color.Gray, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(cardBg).padding(20.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("14", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = accentColor)
                    Text("Workouts", color = Color.Gray, fontSize = 12.sp)
                }
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color.LightGray))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("1,240", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = accentColor)
                    Text("Minutes", color = Color.Gray, fontSize = 12.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Settings Cards
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if(isDark) 0.dp else 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ProfileRow(icon = Icons.Default.Settings, title = "Account Settings", textColor)
                    HorizontalDivider(color = if (isDark) Color.DarkGray else Color(0xFFF3F4F6))
                    
                    // Dark Mode Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Settings, contentDescription = "Dark Mode", tint = Color.Gray, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Dark Mode", fontWeight = FontWeight.SemiBold, color = textColor)
                        }
                        Switch(
                            checked = isDarkState,
                            onCheckedChange = { 
                                isDarkState = it
                                sharedPrefs.edit().putBoolean("isDark", it).apply()
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = accentColor, checkedTrackColor = accentColor.copy(alpha = 0.5f))
                        )
                    }
                    
                    HorizontalDivider(color = if (isDark) Color.DarkGray else Color(0xFFF3F4F6))
                    ProfileRow(icon = Icons.Default.Star, title = "Subscription (Pro)", textColor, tint = Color(0xFFF59E0B))
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    sharedPrefs.edit().clear().apply()
                    // Assuming token is in another pref in TokenManager
                    context.getSharedPreferences("token_prefs", Context.MODE_PRIVATE).edit().clear().apply()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ProfileRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, textColor: Color, tint: Color = Color.Gray) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, fontWeight = FontWeight.SemiBold, color = textColor)
    }
}
