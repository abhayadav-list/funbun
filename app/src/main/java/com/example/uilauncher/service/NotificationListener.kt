package com.example.uilauncher.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.uilauncher.model.NotificationInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class NotificationListener : NotificationListenerService() {

    companion object {
        private val _notifications = MutableStateFlow<List<NotificationInfo>>(emptyList())
        val notifications: StateFlow<List<NotificationInfo>> = _notifications
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        updateNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        updateNotifications()
    }

    override fun onListenerConnected() {
        updateNotifications()
    }

    private fun updateNotifications() {
        try {
            val activeNotifications = activeNotifications.map { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getString("android.title") ?: ""
                val text = extras.getString("android.text") ?: ""
                
                NotificationInfo(
                    id = sbn.key,
                    title = title,
                    text = text,
                    packageName = sbn.packageName,
                    postTime = sbn.postTime
                )
            }.sortedByDescending { it.postTime }
            
            _notifications.value = activeNotifications
        } catch (e: Exception) {
            // Handle cases where service connection might be unstable
        }
    }
}
