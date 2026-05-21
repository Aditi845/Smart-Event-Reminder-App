package com.android.eventeaseproject.navigation

// CO3: Navigation Compose - single-activity navigation
// CO6: Advanced Navigation with NavigationDrawer, TabRow, HorizontalPager

import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.android.eventeaseproject.ui.screens.*
import com.android.eventeaseproject.viewmodel.EventViewModel
import com.android.eventeaseproject.ui.screens.RegisterScreen

@Composable

fun NavGraph(vm: EventViewModel = viewModel()) {
    val navController = rememberNavController()
    val isLoggedIn by vm.isLoggedIn.collectAsState()

    // CO3: NavHost with type-safe routes
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(navController = navController, isLoggedIn = isLoggedIn)
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(navController = navController)
        }

        composable(Routes.LOGIN) {
            LoginScreen(navController = navController, vm = vm)
        }

        composable(Routes.REGISTER) {
            RegisterScreen(navController)
        }

        composable(Routes.HOME) {
            HomeScreen(navController = navController, vm = vm)
        }

        composable(Routes.ADD) {
            AddEventScreen(navController = navController, vm = vm, eventId = null)
        }

        // CO3: Route with argument
        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId")
            AddEventScreen(navController = navController, vm = vm, eventId = eventId)
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId") ?: return@composable
            EventDetailScreen(navController = navController, vm = vm, eventId = eventId)
        }

        composable(Routes.PROFILE) {
            ProfileScreen(navController = navController, vm = vm)
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(navController = navController, vm = vm)
        }
    }
}
