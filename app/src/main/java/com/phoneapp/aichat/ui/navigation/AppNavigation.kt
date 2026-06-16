package com.phoneapp.aichat.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.phoneapp.aichat.ui.screen.chat.ChatScreen
import com.phoneapp.aichat.ui.screen.conversation.ConversationListScreen
import com.phoneapp.aichat.ui.screen.model.ModelEditScreen
import com.phoneapp.aichat.ui.screen.model.ModelManageScreen
import com.phoneapp.aichat.ui.screen.settings.SettingsScreen

sealed class Screen(val route: String, val title: String?, val icon: ImageVector?) {
    data object ConversationList : Screen("conversations", "会话", Icons.Default.Chat)
    data object ModelManage : Screen("models", "模型", Icons.Default.SmartToy)
    data object Chat : Screen("chat/{conversationId}/{modelConnectionId}", null, null) {
        fun createRoute(conversationId: Long, modelConnectionId: Long) = "chat/$conversationId/$modelConnectionId"
    }
    data object ModelEdit : Screen("model_edit/{modelId}", null, null) {
        fun createRoute(modelId: Long = -1L) = "model_edit/$modelId"
    }
    data object Settings : Screen("settings", null, null)
}

val bottomNavItems = listOf(Screen.ConversationList)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.hierarchy?.any { dest ->
        bottomNavItems.any { it.route == dest.route }
    } == true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = screen.title) },
                            label = { Text(screen.title!!) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.ConversationList.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.ConversationList.route) {
                ConversationListScreen(
                    onConversationClick = { conv ->
                        navController.navigate(Screen.Chat.createRoute(conv.id, conv.modelConnectionId))
                    },
                    onSettingsClick = { navController.navigate(Screen.Settings.route) }
                )
            }
            composable(Screen.ModelManage.route) {
                ModelManageScreen(
                    onEditModel = { modelId -> navController.navigate(Screen.ModelEdit.createRoute(modelId)) },
                    onAddModel = { navController.navigate(Screen.ModelEdit.createRoute()) }
                )
            }
            composable(
                route = Screen.Chat.route,
                arguments = listOf(
                    navArgument("conversationId") { type = NavType.LongType },
                    navArgument("modelConnectionId") { type = NavType.LongType }
                )
            ) {
                ChatScreen(
                    onBack = { navController.popBackStack() },
                    onNewConversation = { convId, modelId ->
                        navController.navigate(Screen.Chat.createRoute(convId, modelId)) {
                            popUpTo(Screen.ConversationList.route)
                        }
                    }
                )
            }
            composable(
                route = Screen.ModelEdit.route,
                arguments = listOf(navArgument("modelId") { type = NavType.LongType; defaultValue = -1L })
            ) {
                ModelEditScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onEditModel = { modelId -> navController.navigate(Screen.ModelEdit.createRoute(modelId)) },
                    onAddModel = { navController.navigate(Screen.ModelEdit.createRoute()) }
                )
            }
        }
    }
}
