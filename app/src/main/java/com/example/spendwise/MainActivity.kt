package com.example.spendwise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spendwise.ui.screens.*
import com.example.spendwise.ui.theme.AccentColor
import com.example.spendwise.ui.theme.Bg2Color
import com.example.spendwise.ui.theme.BgColor
import com.example.spendwise.ui.theme.SpendwiseTheme
import com.example.spendwise.ui.theme.Text2Color
import com.google.firebase.auth.FirebaseUser

class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SpendwiseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgColor
                ) {
                    var currentScreen by remember { mutableStateOf("splash") }
                    val user by authViewModel.userState.collectAsState()

                    // Automatically navigate to main if user is already logged in
                    LaunchedEffect(user) {
                        if (user != null && currentScreen == "auth") {
                            currentScreen = "main"
                        }
                    }
                    
                    when (currentScreen) {
                        "splash" -> {
                            WelcomeScreen(onTimeout = { 
                                currentScreen = if (user != null) "main" else "auth"
                            })
                        }
                        "auth" -> {
                            AuthScreen(
                                viewModel = authViewModel,
                                onAuthSuccess = { currentScreen = "main" }
                            )
                        }
                        "main" -> {
                            MainScreen(
                                user = user,
                                onProfileClick = { currentScreen = "profile" },
                                onSignOut = {
                                    authViewModel.signOut()
                                    currentScreen = "auth"
                                }
                            )
                        }
                        "profile" -> {
                            ProfileScreen(
                                user = user,
                                onBackClick = { currentScreen = "main" },
                                onSignOut = {
                                    authViewModel.signOut()
                                    currentScreen = "auth"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    user: FirebaseUser?, 
    onProfileClick: () -> Unit = {}, 
    onSignOut: () -> Unit = {}
) {
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Dashboard", "Scan", "Split", "Budget", "Analytics", "Offers")
    val icons = listOf(
        Icons.Default.Dashboard,
        Icons.Default.PhotoCamera,
        Icons.Default.Group,
        Icons.Default.AccountBalanceWallet,
        Icons.Default.BarChart,
        Icons.Default.LocalOffer
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Bg2Color,
                contentColor = Text2Color,
                tonalElevation = 8.dp
            ) {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { 
                            Icon(
                                imageVector = icons[index], 
                                contentDescription = item,
                                modifier = Modifier.size(24.dp)
                            ) 
                        },
                        label = { Text(item, fontSize = 9.sp, maxLines = 1) },
                        selected = selectedItem == index,
                        onClick = { selectedItem = index },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AccentColor,
                            selectedTextColor = AccentColor,
                            unselectedIconColor = Text2Color,
                            unselectedTextColor = Text2Color,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        },
        containerColor = BgColor
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedItem) {
                0 -> DashboardScreen(
                    user = user, 
                    onScanClick = { selectedItem = 1 }, 
                    onProfileClick = onProfileClick
                )
                1 -> ScanReceiptScreen()
                2 -> SplitScreen()
                3 -> BudgetScreen(onScanClick = { selectedItem = 1 })
                4 -> AnalyticsScreen(onScanClick = { selectedItem = 1 })
                5 -> OffersScreen()
            }
        }
    }
}
