package com.example.uilauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uilauncher.ui.theme.TerminalGreen
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    onOpenDrawer: () -> Unit,
    onOpenNotifications: () -> Unit,
    hasNotifications: Boolean,
    batteryStatus: String,
    lastCommandResult: String,
    onCommand: (String) -> Unit
) {
    var currentTime by remember { mutableStateOf(LocalDateTime.now()) }
    
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalDateTime.now()
            delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
    ) {
        JetpackCat()
        
        Spacer(modifier = Modifier.height(16.dp))

        TerminalLine("System :>>~$ clock --2bit")
        PixelClock(currentTime.format(DateTimeFormatter.ofPattern("HH:mm")))
        
        Spacer(modifier = Modifier.height(16.dp))
        
        TerminalLine("System :>>~$ date")
        TerminalText(currentTime.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")))
        
        Spacer(modifier = Modifier.height(16.dp))
        
        TerminalLine("System :>>~$ weather")
        TerminalText("25°C - Clear Skies")
        
        Spacer(modifier = Modifier.height(16.dp))
        
        TerminalLine("System :>>~$ status")
        TerminalText("System: online")
        TerminalText("Battery: $batteryStatus")

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.clickable(onClick = onOpenNotifications)) {
            Column {
                TerminalLine("System :>>~$ notifications --status")
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    TerminalText("Tap to view active logs")
                    if (hasNotifications) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "[!]",
                            color = Color.Yellow,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (lastCommandResult.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            TerminalLine("System :>> output")
            TerminalText(lastCommandResult)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        TerminalLine("System :>>~$ type help for command list")
        TerminalText("_", cursor = true)

        Spacer(modifier = Modifier.weight(1f))

        TerminalSearchBar(onCommand = onCommand)
    }
}

@Composable
fun TerminalSearchBar(onCommand: (String) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        TerminalLine("System :>>~$ input")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.DarkGray.copy(alpha = 0.3f))
                .padding(8.dp)
        ) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(
                    text = "> ",
                    color = TerminalGreen,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
                androidx.compose.foundation.text.BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        imeAction = androidx.compose.ui.text.input.ImeAction.Go
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onGo = {
                            onCommand(searchQuery)
                            searchQuery = ""
                        }
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp
                    ),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(TerminalGreen),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    decorationBox = { innerTextField ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "enter command...",
                                color = Color.Gray,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )
                        }
                        innerTextField()
                    }
                )
            }
        }
    }
}

@Composable
fun TerminalLine(text: String) {
    Text(
        text = text,
        color = TerminalGreen,
        fontFamily = FontFamily.Monospace,
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
fun TerminalText(text: String, cursor: Boolean = false) {
    var showCursor by remember { mutableStateOf(true) }
    
    if (cursor) {
        LaunchedEffect(Unit) {
            while (true) {
                showCursor = !showCursor
                delay(500)
            }
        }
    }

    Text(
        text = if (cursor && showCursor) "$text" else text.removeSuffix("_") + (if (cursor && !showCursor) " " else ""),
        color = Color.White,
        fontFamily = FontFamily.Monospace,
        fontSize = 14.sp,
        modifier = Modifier.padding(start = 8.dp)
    )
}

@Composable
fun PixelClock(time: String) {
    Row(modifier = Modifier.padding(start = 8.dp, top = 8.dp)) {
        time.forEach { char ->
            PixelChar(char)
            Spacer(modifier = Modifier.width(4.dp))
        }
    }
}

@Composable
fun PixelChar(char: Char) {
    val matrix = when (char) {
        '0' -> listOf(
            "111",
            "101",
            "101",
            "101",
            "111"
        )
        '1' -> listOf(
            "010",
            "110",
            "010",
            "010",
            "111"
        )
        '2' -> listOf(
            "111",
            "001",
            "111",
            "100",
            "111"
        )
        '3' -> listOf(
            "111",
            "001",
            "111",
            "001",
            "111"
        )
        '4' -> listOf(
            "101",
            "101",
            "111",
            "001",
            "001"
        )
        '5' -> listOf(
            "111",
            "100",
            "111",
            "001",
            "111"
        )
        '6' -> listOf(
            "111",
            "100",
            "111",
            "101",
            "111"
        )
        '7' -> listOf(
            "111",
            "001",
            "010",
            "100",
            "100"
        )
        '8' -> listOf(
            "111",
            "101",
            "111",
            "101",
            "111"
        )
        '9' -> listOf(
            "111",
            "101",
            "111",
            "001",
            "111"
        )
        ':' -> listOf(
            "000",
            "010",
            "000",
            "010",
            "000"
        )
        else -> listOf(
            "000",
            "000",
            "000",
            "000",
            "000"
        )
    }

    Column {
        matrix.forEach { row ->
            Row {
                row.forEach { pixel ->
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(if (pixel == '1') TerminalGreen else Color.Transparent)
                            .padding(1.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun JetpackCat() {
    var frame by remember { mutableStateOf(0) }
    var showMeow by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        while(true) {
            frame = (frame + 1) % 2
            delay(500)
        }
    }

    LaunchedEffect(showMeow) {
        if (showMeow) {
            delay(2000)
            showMeow = false
        }
    }

    val catFrame1 = listOf(
        "00000100010000",
        "00001111111000",
        "00011111111100",
        "00011101101100",
        "00011111111100",
        "01111111111110",
        "11111111111111",
        "00110000001100",
        "00001111111100",
        "00011111111110",
        "00111100001111",
        "01100000000011"
    )

    val catFrame2 = listOf(
        "00000100010000",
        "00001111111000",
        "00011111111100",
        "00011101101100",
        "00011111111100",
        "01111111111110",
        "11111111111111",
        "00110000001100",
        "00001111111100",
        "00011111111110",
        "00111111111111",
        "01111111111111"
    )

    val currentCat = if (frame == 0) catFrame1 else catFrame2

    Row(
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        modifier = Modifier
            .padding(start = 8.dp)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = { showMeow = true }
            )
    ) {
        Column {
            currentCat.forEach { row ->
                Row {
                    row.forEach { pixel ->
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .background(if (pixel == '1') Color.White else Color.Transparent)
                        )
                    }
                }
            }
            
            // Jetpack fire
            Row(modifier = Modifier.padding(start = 4.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(if (frame == 0) TerminalGreen else Color.Transparent)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }
        }

        if (showMeow) {
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .background(Color.Black)
                    .border(1.dp, TerminalGreen)
                    .padding(8.dp)
            ) {
                Text(
                    text = "meow_",
                    color = TerminalGreen,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
        }
    }
}
