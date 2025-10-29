package com.lockedin.lockedin.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lockedin.lockedin.presentation.add_material.AddMaterialScreen
import com.lockedin.lockedin.presentation.add_material.QuestionReviewScreen
import com.lockedin.lockedin.presentation.app_selection.AppSelectionScreen
import com.lockedin.lockedin.presentation.dashboard.DashboardScreen
import com.lockedin.lockedin.presentation.onboarding.OnboardingScreen

@Composable
fun LockedInNavigation() {
    val navController = rememberNavController()
    
    // For simplicity in this implementation, we'll start with the dashboard
    // In a complete app, we'd check if onboarding has been completed and navigate accordingly
    
    // Use the scaffold with bottom bar for main screens
    ScaffoldWithBottomBar(navController = navController) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            NavHost(
                modifier = Modifier.padding(contentPadding),
                navController = navController,
                startDestination = "dashboard"
            ) {
                composable("onboarding") {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        OnboardingScreen(
                            onboardingComplete = {
                                navController.navigate("dashboard") {
                                    popUpTo("onboarding") { inclusive = true }
                                }
                            }
                        )
                    }
                }
                
                composable("dashboard") {
                    DashboardScreen(
                        onNavigateToAddMaterial = {
                            navController.navigate("add_material")
                        },
                        onNavigateToAppSelection = {
                            navController.navigate("app_selection")
                        },
                        onNavigateToStartStudySession = {
                            // For now, just stay on dashboard
                        }
                    )
                }
                
                composable("add_material") {
                    AddMaterialScreen(
                        onNavigateToQuestionReview = { questions ->
                            navController.navigate("question_review")
                            // We'll pass questions differently in a real app
                        }
                    )
                }
                
                composable("question_review") { 
                    // For now, just show a placeholder - in a real app you'd use a ViewModel
                    // to pass questions between screens
                    QuestionReviewScreen(
                        initialQuestions = emptyList(),
                        onQuestionsSaved = { navController.popBackStack() },
                        onBack = { navController.popBackStack() }
                    )
                }
                
                composable("app_selection") {
                    AppSelectionScreen()
                }
                
                composable("profile") {
                    // A simple profile screen placeholder for now
                    // This can be expanded with user profile functionality later
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            androidx.compose.material3.Text(
                                text = "Profile Screen",
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                }
            }
        }
    }
}