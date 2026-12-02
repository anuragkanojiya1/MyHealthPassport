package com.anuragkanojiya.myhealthpassport.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.anuragkanojiya.myhealthpassport.ui.screens.SignInScreen
import com.anuragkanojiya.myhealthpassport.ui.screens.SignUpScreen
import com.anuragkanojiya.myhealthpassport.core.security.BiometricPromptManager
import com.anuragkanojiya.myhealthpassport.feature.ai.presentation.screen.AgentScreen
import com.anuragkanojiya.myhealthpassport.feature.medicalreport.presentation.screen.HealthAiScreen
import com.anuragkanojiya.myhealthpassport.feature.health.presentation.screen.HealthInfo
import com.anuragkanojiya.myhealthpassport.feature.home.presentation.screen.HomeScreen
import com.anuragkanojiya.myhealthpassport.feature.ai.presentation.viewmodel.AgentViewModel
import com.anuragkanojiya.myhealthpassport.feature.ai.presentation.viewmodel.AiViewModel
import com.anuragkanojiya.myhealthpassport.feature.health.presentation.screen.PatientDetails
import com.anuragkanojiya.myhealthpassport.feature.emergency.presentation.screen.EmergencyContactsScreen
import com.anuragkanojiya.myhealthpassport.feature.settings.presenation.viewmodel.ApiKeyViewModel
import com.anuragkanojiya.myhealthpassport.feature.health.presentation.viewmodel.HealthViewModel
import com.anuragkanojiya.myhealthpassport.feature.dashboard.presentation.screen.ChartScreen
import com.anuragkanojiya.myhealthpassport.feature.health.presentation.screen.GetHealthInfo
import com.anuragkanojiya.myhealthpassport.feature.home.presentation.components.NavigationDrawer
import com.anuragkanojiya.myhealthpassport.feature.home.presentation.screen.SplashScreen
import com.anuragkanojiya.myhealthpassport.feature.medication.presentation.screen.MedicationScreen
import com.anuragkanojiya.myhealthpassport.feature.privacy.presentation.screen.PrivacyPolicyScreen
import com.anuragkanojiya.myhealthpassport.feature.settings.presenation.screen.ApiKeySettingsScreen
import com.anuragkanojiya.myhealthpassport.feature.settings.presenation.screen.SettingsScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun NavGraph(
    navController: NavHostController,
    healthViewModel: HealthViewModel = hiltViewModel(),
    aiViewModel: AiViewModel = hiltViewModel(),
    agentViewModel: AgentViewModel = hiltViewModel(),
    apiKeyViewModel: ApiKeyViewModel = hiltViewModel(),
    promptManager: BiometricPromptManager
) {

    val auth = FirebaseAuth.getInstance()
    val selectedBottomRoute = rememberSaveable {
        mutableStateOf(Screen.FlipAnimation.route)
    }
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    LaunchedEffect(currentRoute) {
        when (currentRoute) {
            Screen.FlipAnimation.route,
            Screen.MedicationScreen.route,
            Screen.ChartScreen.route -> selectedBottomRoute.value = currentRoute
        }
    }
    val onBottomNavSelected: (String) -> Unit = { route ->
        selectedBottomRoute.value = route
    }

    NavHost(navController, startDestination = Screen.SplashScreen.route) {

        composable(
            Screen.SignUp.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }) {
            SignUpScreen(navController, auth)
        }

        composable(
            Screen.Login.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }) {
            SignInScreen(navController, auth)
        }

        composable(
            Screen.HealthInfo.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }) {
            NavigationDrawer(
                navController = navController,
                selectedBottomRoute = selectedBottomRoute.value,
                onBottomNavSelected = onBottomNavSelected
            ) {
                HealthInfo(
                    navController = navController,
                    healthViewModel = hiltViewModel()
                )
            }
        }

        composable(Screen.MedicationScreen.route) {
            NavigationDrawer(
                navController = navController,
                selectedBottomRoute = selectedBottomRoute.value,
                onBottomNavSelected = onBottomNavSelected
            ) {
                MedicationScreen(navController = navController)
            }
        }

        composable(
            Screen.GetHealthInfo.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }) {
            NavigationDrawer(
                navController = navController,
                selectedBottomRoute = selectedBottomRoute.value,
                onBottomNavSelected = onBottomNavSelected
            ) {
                GetHealthInfo(
                    navController = navController,
                    healthViewModel = hiltViewModel()
                )
            }
        }

        composable(
            Screen.PatientDetails.route,
            arguments = listOf(navArgument("patientData") { type = NavType.StringType }),
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }
        ) { backStackEntry ->
            val patientData = backStackEntry.arguments?.getString("patientData") ?: ""

            PatientDetails(
                navController = navController,
                patientData = patientData,
                healthViewModel = hiltViewModel()
            )
        }

        composable(
            Screen.EmergencyContacts.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }) {
            NavigationDrawer(
                navController = navController,
                selectedBottomRoute = selectedBottomRoute.value,
                onBottomNavSelected = onBottomNavSelected
            ) {
                EmergencyContactsScreen(navController = navController)
            }
        }

        composable(
            Screen.ApiKeySettings.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }) {
            ApiKeySettingsScreen(navController = navController, viewModel = hiltViewModel())
        }

        composable(Screen.SplashScreen.route) {
            SplashScreen(navController = navController)
        }

        composable(
            Screen.HealthAiScreen.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }) {
            NavigationDrawer(
                navController = navController,
                selectedBottomRoute = selectedBottomRoute.value,
                onBottomNavSelected = onBottomNavSelected
            ) {
                HealthAiScreen(
                    navController = navController,
                    aiViewModel = aiViewModel,
                    apiKeyViewModel = hiltViewModel()
                )
            }
        }

        composable(
            Screen.FlipAnimation.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }) {
            NavigationDrawer(
                navController = navController,
                selectedBottomRoute = selectedBottomRoute.value,
                onBottomNavSelected = onBottomNavSelected
            ) {
                HomeScreen(navController = navController)
            }
        }

        composable(
            Screen.AgentScreen.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }
        ) {
            NavigationDrawer(
                navController = navController,
                selectedBottomRoute = selectedBottomRoute.value,
                onBottomNavSelected = onBottomNavSelected
            ) {
                AgentScreen(
                    navController = navController,
                    agentViewModel = hiltViewModel(),
                    healthViewModel = hiltViewModel()
                )
            }
        }

        composable(
            Screen.ChartScreen.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }) {
            NavigationDrawer(
                navController = navController,
                selectedBottomRoute = selectedBottomRoute.value,
                onBottomNavSelected = onBottomNavSelected
            ) {
                ChartScreen(navController = navController)
            }
        }

        composable(
            Screen.SettingsScreen.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }) {
            SettingsScreen(
                navController = navController,
                promptManager = promptManager
            )
        }

        composable(
            Screen.PrivacyPolicy.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() }) {
            PrivacyPolicyScreen(navController = navController)
        }
    }
}
