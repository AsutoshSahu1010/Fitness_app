package com.example.workoutapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.workoutapp.ui.auth.LoginScreen
import com.example.workoutapp.ui.theme.WorkoutAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkoutAppTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            LoginScreen(
                                onNavigateToHome = {
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onNavigateToRegister = {
                                    navController.navigate("register")
                                }
                            )
                        }
                        composable("register") {
                            com.example.workoutapp.ui.auth.RegisterScreen(
                                onNavigateToHome = {
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onNavigateToLogin = {
                                    navController.navigateUp()
                                }
                            )
                        }
                        composable("home") {
                            com.example.workoutapp.ui.home.HomeScreen(
                                onNavigateToProfile = {
                                    navController.navigate("profile")
                                },
                                onNavigateToCreateWorkout = {
                                    navController.navigate("create_workout")
                                },
                                onNavigateToWorkoutDetail = { title, url, desc ->
                                    navController.navigate("workout_detail/$title/$url/$desc")
                                },
                                onNavigateToCategory = { categoryName ->
                                    navController.navigate("category_detail/$categoryName")
                                },
                                onNavigateToGenericDetails = { pageTitle ->
                                    navController.navigate("category_detail/$pageTitle") // Using CategoryDetailScreen as generic list view
                                }
                            )
                        }
                        composable(
                            "category_detail/{categoryName}",
                            arguments = listOf(androidx.navigation.navArgument("categoryName") { type = androidx.navigation.NavType.StringType })
                        ) { backStackEntry ->
                            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
                            com.example.workoutapp.ui.category.CategoryDetailScreen(
                                categoryName = categoryName,
                                onNavigateBack = { navController.navigateUp() }
                            )
                        }
                        composable(
                            "workout_detail/{title}/{videoUrl}/{description}",
                            arguments = listOf(
                                androidx.navigation.navArgument("title") { type = androidx.navigation.NavType.StringType },
                                androidx.navigation.navArgument("videoUrl") { type = androidx.navigation.NavType.StringType },
                                androidx.navigation.navArgument("description") { type = androidx.navigation.NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val encodedTitle = backStackEntry.arguments?.getString("title") ?: ""
                            val encodedUrl = backStackEntry.arguments?.getString("videoUrl") ?: "none"
                            val encodedDesc = backStackEntry.arguments?.getString("description") ?: ""
                            
                            val title = java.net.URLDecoder.decode(encodedTitle, java.nio.charset.StandardCharsets.UTF_8.toString())
                            val url = if (encodedUrl == "none") null else java.net.URLDecoder.decode(encodedUrl, java.nio.charset.StandardCharsets.UTF_8.toString())
                            val desc = java.net.URLDecoder.decode(encodedDesc, java.nio.charset.StandardCharsets.UTF_8.toString())
                            
                            com.example.workoutapp.ui.workout_detail.WorkoutDetailScreen(
                                title = title,
                                videoUrl = url,
                                description = desc,
                                onNavigateBack = { navController.navigateUp() }
                            )
                        }
                        composable("create_workout") {
                            com.example.workoutapp.ui.create_workout.CreateWorkoutScreen(
                                onNavigateBack = {
                                    navController.navigateUp()
                                }
                            )
                        }
                        composable("profile") {
                            com.example.workoutapp.ui.profile.ProfileScreen(
                                onNavigateBack = { navController.navigateUp() },
                                onLogout = {
                                    navController.navigate("login") {
                                        popUpTo(0)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}