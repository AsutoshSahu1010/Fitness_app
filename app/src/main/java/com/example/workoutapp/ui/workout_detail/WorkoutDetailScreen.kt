package com.example.workoutapp.ui.workout_detail

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import com.example.workoutapp.ui.components.bounceClick

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    title: String,
    videoUrl: String?,
    description: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }
    
    // UI States: 0 = Info/Start, 1 = Session, 2 = Completed
    var uiState by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) } // 30 sec default timer
    var isPlaying by remember { mutableStateOf(false) }

    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) Color(0xFF121212) else Color(0xFFF7F8FA)
    val cardBg = if (isDark) Color(0xFF1E1E1E) else Color.White
    val textColor = if (isDark) Color.White else Color(0xFF1F2937)
    val accentColor = Color(0xFF6366F1)
    
    // Initialize Player
    DisposableEffect(Unit) {
        val player = ExoPlayer.Builder(context).build().apply {
            if (!videoUrl.isNullOrBlank()) {
                val mediaItem = MediaItem.fromUri(videoUrl)
                setMediaItem(mediaItem)
                repeatMode = Player.REPEAT_MODE_ALL
                prepare()
                playWhenReady = true
            }
        }
        exoPlayer = player
        onDispose {
            player.release()
        }
    }

    // Timer effect
    LaunchedEffect(isPlaying, timeLeft) {
        if (isPlaying && timeLeft > 0) {
            delay(1000L)
            timeLeft--
            if (timeLeft == 0) {
                isPlaying = false
                uiState = 2 // Move to completed
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        if (uiState == 2) "" else if (uiState == 1) "Stretching Exercises" else title,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    ) 
                },
                navigationIcon = {
                    if (uiState != 2) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textColor)
                        }
                    } else {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.Delete, contentDescription = "Discard", tint = textColor)
                        }
                    }
                },
                actions = {
                    if (uiState == 1) {
                         AsyncImage(
                            model = "https://randomuser.me/api/portraits/women/44.jpg",
                            contentDescription = "Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.padding(end = 16.dp).size(32.dp).clip(CircleShape)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = cardBg)
            )
        },
        containerColor = bgColor
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (uiState == 2) {
                // Completed Screen
                Spacer(modifier = Modifier.height(60.dp))
                
                Text("🎉", fontSize = 80.sp)
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    "Yes! You did it.",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = textColor
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                Text("YOU COMPLETED", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("1/4 workouts", color = textColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                
                Spacer(modifier = Modifier.height(32.dp))
                Box(modifier = Modifier.fillMaxWidth(0.6f).height(1.dp).background(Color.LightGray))
                Spacer(modifier = Modifier.height(32.dp))
                
                Text("TODAY'S ACHIEVEMENT", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("15mins = 225 cal", color = textColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                
                Spacer(modifier = Modifier.height(80.dp))
                Text(
                    "Only 3 more activities until you reach this week's goal!\nYou got this!",
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onNavigateBack,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(56.dp).bounceClick { onNavigateBack() },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Text("Continue", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

            } else {
                // Video Player Map
                if (!videoUrl.isNullOrBlank() && exoPlayer != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .background(Color.Black)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    player = exoPlayer
                                    useController = false
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No video available", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                if (uiState == 0) {
                    // Info Section
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, color = textColor)
                        )

                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyLarge.copy(color = Color.Gray, lineHeight = 24.sp)
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = { 
                                uiState = 1 
                                isPlaying = true
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp).bounceClick {
                                uiState = 1 
                                isPlaying = true
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                        ) {
                            Text("Start Exercise", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (uiState == 1) {
                    // Session Timer Section
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("10 x 8", color = accentColor, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Lotus Pose", // Hardcoded to match Dribbble or use title
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, color = textColor),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        Text("Keep going for", color = Color.Gray, fontWeight = FontWeight.SemiBold)
                        
                        // Pulsating Timer
                        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                        val scale by infiniteTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = if (isPlaying) 1.05f else 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "pulse_scale"
                        )
                        
                        // Timer string format MM:SS
                        val minutes = timeLeft / 60
                        val seconds = timeLeft % 60
                        Text(
                            text = String.format("%02d:%02d", minutes, seconds),
                            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold, color = textColor),
                            modifier = Modifier.graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                        )
                        
                        Spacer(modifier = Modifier.height(48.dp))
                        
                        // Media Controls
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(32.dp)
                        ) {
                            IconButton(
                                onClick = { timeLeft += 10 },
                                modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.White)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = Color.Gray)
                            }
                            
                            IconButton(
                                onClick = { isPlaying = !isPlaying },
                                modifier = Modifier.size(72.dp).clip(CircleShape).background(cardBg)
                            ) {
                                Icon(
                                    if (isPlaying) Icons.Default.Close else Icons.Default.PlayArrow, 
                                    contentDescription = "Play/Pause", 
                                    tint = textColor,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            
                            IconButton(
                                onClick = { 
                                    uiState = 2 
                                    isPlaying = false
                                },
                                modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.White)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}
