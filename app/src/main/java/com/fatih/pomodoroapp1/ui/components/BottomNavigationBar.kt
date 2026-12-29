package com.fatih.pomodoroapp1.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import kotlin.collections.forEach

@Composable
fun PomodoroBottomNavigation(
    navController: NavHostController,
    items: List<Screen>
) {
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        items.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                onClick = {
                    navController.navigate(screen.route) {
                        // Geri tuşuna basıldığında uygulamanın başlangıcına dönmesini sağlar
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        // Aynı ekrana tekrar tıklandığında yeniden oluşturulmasını engeller
                        launchSingleTop = true
                        // State'i korur (örneğin scroll pozisyonu)
                        restoreState = true
                    }
                }
            )
        }
    }
}