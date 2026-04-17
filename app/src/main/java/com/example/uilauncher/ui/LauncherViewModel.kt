package com.example.uilauncher.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.uilauncher.data.AppRepository
import com.example.uilauncher.model.AppInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)
    
    private val _installedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val installedApps: StateFlow<List<AppInfo>> = _installedApps.asStateFlow()

    private val _runningApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val runningApps: StateFlow<List<AppInfo>> = _runningApps.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Real-time Battery State
    private val _batteryStatus = MutableStateFlow("85%")
    val batteryStatus: StateFlow<String> = _batteryStatus.asStateFlow()

    // Command Result State (to show feedback in UI)
    private val _lastCommandResult = MutableStateFlow("")
    val lastCommandResult: StateFlow<String> = _lastCommandResult.asStateFlow()

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val batteryPct = level * 100 / scale.toFloat()
            _batteryStatus.value = "${batteryPct.toInt()}%"
        }
    }

    init {
        loadApps()
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        application.registerReceiver(batteryReceiver, filter)
    }

    override fun onCleared() {
        super.onCleared()
        getApplication<Application>().unregisterReceiver(batteryReceiver)
    }

    fun loadApps() {
        viewModelScope.launch {
            _isLoading.value = true
            _installedApps.value = repository.getInstalledApps()
            _isLoading.value = false
        }
    }

    fun loadRunningApps() {
        viewModelScope.launch {
            _isLoading.value = true
            _runningApps.value = repository.getRunningApps()
            _isLoading.value = false
        }
    }

    fun processCommand(command: String, onNavigate: (com.example.uilauncher.Screen) -> Unit) {
        val trimmed = command.trim()
        if (trimmed.isEmpty()) return

        val parts = trimmed.split(" ")
        val cmd = parts[0].lowercase()

        when (cmd) {
            "google" -> {
                val query = parts.drop(1).joinToString(" ")
                if (query.isNotEmpty()) {
                    val intent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                        putExtra("query", query)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    getApplication<Application>().startActivity(intent)
                    _lastCommandResult.value = "Searching: $query..."
                }
            }
            "launch" -> {
                val appName = parts.drop(1).joinToString(" ").lowercase()
                val app = _installedApps.value.find { 
                    it.label.toString().lowercase().contains(appName) || 
                    it.packageName.lowercase().contains(appName)
                }
                if (app != null) {
                    launchApp(app.packageName)
                    _lastCommandResult.value = "Launching ${app.label}..."
                } else {
                    _lastCommandResult.value = "Error: App '$appName' not found."
                }
            }
            "ls", "apps" -> onNavigate(com.example.uilauncher.Screen.APP_DRAWER)
            "ps", "running" -> onNavigate(com.example.uilauncher.Screen.RUNNING_APPS)
            "help" -> _lastCommandResult.value = "Commands: google <q>, launch <name>, ls, ps, help"
            else -> _lastCommandResult.value = "Unknown command: $cmd. Try 'help'."
        }
    }

    fun launchApp(packageName: String) {
        val intent = getApplication<Application>().packageManager.getLaunchIntentForPackage(packageName)
        intent?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            getApplication<Application>().startActivity(it)
        }
    }
}
