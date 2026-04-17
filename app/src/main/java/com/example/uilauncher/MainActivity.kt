package com.example.uilauncher

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uilauncher.service.NotificationListener
import com.example.uilauncher.ui.LauncherViewModel
import com.example.uilauncher.ui.screens.AppDrawerScreen
import com.example.uilauncher.ui.screens.HomeScreen
import com.example.uilauncher.ui.screens.NotificationDrawerScreen
import com.example.uilauncher.ui.theme.TerminalGreen
import com.example.uilauncher.ui.theme.UiLauncherTheme

import com.example.uilauncher.ui.screens.RunningAppsScreen

enum class Screen {
    HOME,
    APP_DRAWER,
    RUNNING_APPS
}

class MainActivity : ComponentActivity() {
    
    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check if notification permission is granted
        if (!isNotificationServiceEnabled()) {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            startActivity(intent)
        }

        setContent {
            UiLauncherTheme {
                var currentScreen by remember { mutableStateOf(Screen.HOME) }
                
                val apps by viewModel.installedApps.collectAsState()
                val runningApps by viewModel.runningApps.collectAsState()
                val isLoading by viewModel.isLoading.collectAsState()
                val notifications by NotificationListener.notifications.collectAsState()
                val batteryStatus by viewModel.batteryStatus.collectAsState()
                val lastCommandResult by viewModel.lastCommandResult.collectAsState()

                LaunchedEffect(currentScreen) {
                    if (currentScreen == Screen.RUNNING_APPS) {
                        viewModel.loadRunningApps()
                    } else if (currentScreen == Screen.APP_DRAWER) {
                        viewModel.loadApps()
                    }
                }

                BackHandler(enabled = currentScreen != Screen.HOME) {
                    currentScreen = Screen.HOME
                }

                Scaffold(
                    bottomBar = {
                        TerminalNavigationBar(
                            currentScreen = currentScreen,
                            onScreenSelected = { currentScreen = it }
                        )
                    },
                    containerColor = Color.Black
                ) { paddingValues ->
                    Box(modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)) {
                        when (currentScreen) {
                            Screen.HOME -> {
                                HomeScreen(
                                    onOpenDrawer = { currentScreen = Screen.APP_DRAWER },
                                    onOpenNotifications = { currentScreen = Screen.RUNNING_APPS },
                                    hasNotifications = notifications.isNotEmpty(),
                                    batteryStatus = batteryStatus,
                                    lastCommandResult = lastCommandResult,
                                    onCommand = { cmd -> 
                                        viewModel.processCommand(cmd) { screen ->
                                            currentScreen = screen
                                        }
                                    }
                                )
                            }
                            Screen.APP_DRAWER -> {
                                AppDrawerScreen(
                                    apps = apps,
                                    isLoading = isLoading,
                                    onAppClick = { packageName ->
                                        viewModel.launchApp(packageName)
                                        currentScreen = Screen.HOME
                                    }
                                )
                            }
                            Screen.RUNNING_APPS -> {
                                RunningAppsScreen(
                                    apps = runningApps,
                                    isLoading = isLoading,
                                    onAppClick = { packageName ->
                                        viewModel.launchApp(packageName)
                                        currentScreen = Screen.HOME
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
    fun TerminalNavigationBar(
        currentScreen: Screen,
        onScreenSelected: (Screen) -> Unit
    ) {
        Column {
            Text(
                text = "------------------------------------------------",
                color = TerminalGreen.copy(alpha = 0.3f),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavButton(
                    label = "[APPS]",
                    isSelected = currentScreen == Screen.APP_DRAWER,
                    onClick = { onScreenSelected(Screen.APP_DRAWER) }
                )
                NavButton(
                    label = "[HOME]",
                    isSelected = currentScreen == Screen.HOME,
                    onClick = { onScreenSelected(Screen.HOME) }
                )
                NavButton(
                    label = "[LOGS]",
                    isSelected = currentScreen == Screen.RUNNING_APPS,
                    onClick = { onScreenSelected(Screen.RUNNING_APPS) }
                )
            }
        }
    }

    @Composable
    fun NavButton(label: String, isSelected: Boolean, onClick: () -> Unit) {
        Text(
            text = label,
            color = if (isSelected) TerminalGreen else Color.White,
            fontFamily = FontFamily.Monospace,
            fontSize = 14.sp,
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp)
        )
    }

    private fun isNotificationServiceEnabled(): Boolean {
        val pkgName = packageName
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        if (flat != null && flat.isNotEmpty()) {
            val names = flat.split(":".toRegex()).toTypedArray()
            for (name in names) {
                val cn = android.content.ComponentName.unflattenFromString(name)
                if (cn != null && pkgName == cn.packageName) {
                    return true
                }
            }
        }
        return false
    }
}
