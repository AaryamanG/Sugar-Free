package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.ScanRepository
import com.example.ui.SugarViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room Database components
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ScanRepository(database.scanDao())

        // Create ViewModel through custom static Factory
        val viewModelFactory = SugarViewModel.Factory(application, repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[SugarViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SugarAppNavigation(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun SugarAppNavigation(
    viewModel: SugarViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val selectedId by viewModel.selectedScanId.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "splash",
        modifier = modifier
    ) {
        // Splash route
        composable("splash") {
            SplashScreen(
                onNavigateNext = {
                    navController.navigate("onboarding") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        // Onboarding route
        composable("onboarding") {
            OnboardingScreen(
                onGetStarted = {
                    navController.navigate("home") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }

        // Home Dashboard route
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToScanBarcode = {
                    viewModel.resetScanState()
                    navController.navigate("scan_barcode")
                },
                onNavigateToScanOCR = {
                    viewModel.resetScanState()
                    navController.navigate("scan_ocr")
                },
                onNavigateToScanCamera = {
                    viewModel.resetScanState()
                    navController.navigate("scan_camera")
                },
                onNavigateToHistory = {
                    navController.navigate("history")
                },
                onNavigateToSettings = {
                    navController.navigate("settings")
                },
                onViewResult = { scanId ->
                    viewModel.selectScan(scanId)
                    navController.navigate("results")
                }
            )
        }

        // Barcode scanning viewport input route
        composable("scan_barcode") {
            BarcodeScannerScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigateToResults = {
                    viewModel.selectScan(null) // Signal to load from active scanState
                    navController.navigate("results") {
                        popUpTo("scan_barcode") { inclusive = true }
                    }
                }
            )
        }

        // OCR Label/Ingredients route
        composable("scan_ocr") {
            OcrScannerScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigateToResults = {
                    viewModel.selectScan(null)
                    navController.navigate("results") {
                        popUpTo("scan_ocr") { inclusive = true }
                    }
                }
            )
        }

        // Camera Recognition sweet plate route
        composable("scan_camera") {
            FoodCameraScanScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigateToResults = {
                    viewModel.selectScan(null)
                    navController.navigate("results") {
                        popUpTo("scan_camera") { inclusive = true }
                    }
                }
            )
        }

        // Beautiful unified results & past detail viewer route
        composable("results") {
            ResultsScreen(
                viewModel = viewModel,
                onBackToHome = {
                    val currentRoute = navController.currentDestination?.route
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = false }
                    }
                },
                showAsHistoryDetailId = selectedId
            )
        }

        // History logs list book route
        composable("history") {
            ScanHistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onViewDetailResult = { scanId ->
                    viewModel.selectScan(scanId)
                    navController.navigate("results")
                }
            )
        }

        // Settings config route
        composable("settings") {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
