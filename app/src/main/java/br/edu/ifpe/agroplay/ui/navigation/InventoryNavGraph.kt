package br.edu.ifpe.agroplay.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import br.edu.ifpe.agroplay.ui.InventoryViewModel
import br.edu.ifpe.agroplay.ui.screens.*

@Composable
fun InventoryNavHost(
    navController: NavHostController,
    viewModel: InventoryViewModel,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val userId by viewModel.currentUserId.collectAsState()
    val startDestination = if (userId != -1) "farm_list" else "login"

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = { navController.navigate("farm_list") {
                    popUpTo("login") { inclusive = true }
                } },
                onNavigateToSignUp = { navController.navigate("signup") },
                onShowSnackbar = onShowSnackbar
            )
        }
        composable("signup") {
            SignUpScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onSignUpSuccess = { navController.navigate("farm_list") {
                    popUpTo("login") { inclusive = true }
                } },
                onShowSnackbar = onShowSnackbar
            )
        }
        composable("profile") {
            UserProfileScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogout = { 
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable("farm_list") {
            FarmListScreen(
                viewModel = viewModel,
                onNavigateToFarmEntry = { 
                    viewModel.resetFazendaUiState()
                    navController.navigate("farm_entry")
                },
                onFarmSelected = { navController.navigate("inventory_list") },
                onNavigateToProfile = { navController.navigate("profile") }
            )
        }
        composable("farm_entry") {
            FarmEntryScreen(
                viewModel = viewModel,
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() },
                onShowSnackbar = onShowSnackbar
            )
        }
        composable("inventory_list") {
            InventoryListScreen(
                viewModel = viewModel,
                onNavigateToItemEntry = { navController.navigate("item_entry") },
                onNavigateToItemUpdate = { itemId ->
                    navController.navigate("item_edit/$itemId")
                },
                onNavigateToFarmList = { navController.navigate("farm_list") },
                onNavigateToProfile = { navController.navigate("profile") }
            )
        }
        composable("item_entry") {
            ItemEntryScreen(
                viewModel = viewModel,
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() },
                onShowSnackbar = onShowSnackbar
            )
        }
        composable(
            route = "item_edit/{itemId}",
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId") ?: -1
            ItemEditScreen(
                itemId = itemId,
                viewModel = viewModel,
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() },
                onShowSnackbar = onShowSnackbar
            )
        }
    }
}
