package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.LuxuryBottomBar
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.CartMetrics
import com.example.viewmodel.Screen
import com.example.viewmodel.ShopViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-edge support is mandatory for high-fidelity luxury views
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val viewModel: ShopViewModel = viewModel()
                val screenStack by viewModel.screenStack.collectAsState()
                val currentScreen = viewModel.currentScreen
                val cartMetrics by viewModel.cartMetrics.collectAsState(initial = CartMetrics(0.0, 0.0, 0.0, 0.0, 0))

                // Intercept Android OS native hardware back gesture/button clicks
                val hasBackItems = screenStack.size > 1
                BackHandler(enabled = hasBackItems) {
                    viewModel.navigateBack()
                }

                // Hide bottom navigation on full-page detail frames & checkout receipts for premium immersion
                val showBottomBar = currentScreen is Screen.Home || 
                                    currentScreen is Screen.ProductList || 
                                    currentScreen is Screen.Favorites || 
                                    currentScreen is Screen.Cart

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            LuxuryBottomBar(
                                currentScreen = currentScreen,
                                cartCount = cartMetrics.itemCount,
                                onTabSelected = { tab -> viewModel.navigateToTab(tab) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else Modifier.fillMaxSize().let { 0.dp })
                    ) {
                        // High-end smooth transition crossfade
                        Crossfade(
                            targetState = currentScreen,
                            animationSpec = tween(300),
                            label = "luxury_screen_transition"
                        ) { screen ->
                            when (screen) {
                                is Screen.Home -> HomeScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize()
                                )
                                is Screen.ProductList -> ProductListScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize()
                                )
                                is Screen.ProductDetail -> ProductDetailScreen(
                                    productId = screen.productId,
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize()
                                )
                                is Screen.Cart -> CartScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize()
                                )
                                is Screen.Favorites -> FavoritesScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize()
                                )
                                is Screen.CheckoutSuccess -> CartScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
