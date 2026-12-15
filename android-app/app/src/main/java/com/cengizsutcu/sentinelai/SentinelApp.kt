package com.cengizsutcu.sentinelai

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.cengizsutcu.sentinelai.components.SentinelTopAppBar
import com.cengizsutcu.sentinelai.screens.*
import com.cengizsutcu.sentinelai.ui.theme.*

@Composable
fun SentinelApp() {
    var selectedTabIndex by remember { mutableStateOf(0) }

    val pageTitles = listOf(
        "Gösterge Paneli",
        "IoT Cihazlar",
        "Güvenlik Uyarıları",
        "AI Analiz",
        "Ayarlar"
    )

    Scaffold(
        topBar = {
            SentinelTopAppBar(
                title = pageTitles[selectedTabIndex],
                //Bildirime tıklanınca Uyarılar (2) sekmesine geç
                onNotificationClick = { selectedTabIndex = 2 }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = BackgroundDark,
                contentColor = TextSecondary
            ) {
                val items = listOf(
                    Triple("Ana Sayfa", Icons.Filled.Home, 0),
                    Triple("Cihazlar", Icons.Filled.Router, 1),
                    Triple("Uyarılar", Icons.Filled.Notifications, 2),
                    Triple("Analiz", Icons.Filled.BarChart, 3),
                    Triple("Ayarlar", Icons.Filled.Settings, 4)
                )

                items.forEach { (title, icon, index) ->
                    NavigationBarItem(
                        icon = { Icon(imageVector = icon, contentDescription = title) },
                        label = { Text(text = title) },
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SentinelGreen,
                            selectedTextColor = SentinelGreen,
                            indicatorColor = SentinelGreen.copy(alpha = 0.2f),
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Surface(modifier = Modifier.padding(paddingValues), color = BackgroundDark) {
            when (selectedTabIndex) {
                0 -> DashboardScreen(
                    onNavigateToAnalysis = { selectedTabIndex = 3 },
                    onNavigateToAlerts = { selectedTabIndex = 2 }
                )
                1 -> DevicesScreen()
                2 -> AlertsScreen()
                3 -> AnalysisScreen()
                4 -> SettingsScreen()
            }
        }
    }
}