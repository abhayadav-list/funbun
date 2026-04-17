package com.example.uilauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uilauncher.model.NotificationInfo
import com.example.uilauncher.ui.theme.TerminalGreen
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun NotificationDrawerScreen(
    notifications: List<NotificationInfo>
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                text = "System :>>~$ journalctl -u notifications --since \"now\"",
                color = TerminalGreen,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (notifications.isEmpty()) {
                Text(
                    text = "No active notifications.",
                    color = Color.White.copy(alpha = 0.5f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
            } else {
                LazyColumn {
                    items(notifications) { notification ->
                        NotificationItem(notification)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(notification: NotificationInfo) {
    val time = Instant.ofEpochMilli(notification.postTime)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("HH:mm:ss"))

    Column {
        Text(
            text = "[$time] SOURCE: ${notification.packageName}",
            color = TerminalGreen.copy(alpha = 0.7f),
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp
        )
        Text(
            text = "> ${notification.title}",
            color = Color.White,
            fontFamily = FontFamily.Monospace,
            fontSize = 14.sp,
            modifier = Modifier.padding(start = 4.dp)
        )
        if (notification.text.isNotEmpty()) {
            Text(
                text = notification.text,
                color = Color.White.copy(alpha = 0.7f),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
        Text(
            text = "--------------------------------",
            color = TerminalGreen.copy(alpha = 0.3f),
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp
        )
    }
}
