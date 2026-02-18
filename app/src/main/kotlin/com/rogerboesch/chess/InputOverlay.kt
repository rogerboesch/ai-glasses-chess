package com.rogerboesch.chess

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun InputControllerScreen() {
    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF1A1A1A))
        ) {
            // Title
            Text(
                text = "CHESS",
                color = Color.White,
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 32.dp)
            )

            // Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // D-Pad
                DpadSection()

                Spacer(modifier = Modifier.height(32.dp))

                // Select button
                InputButton(
                    label = "SELECT",
                    inputCode = ChessEngine.INPUT_BUTTON_4,
                    color = Color.Green,
                    wide = true
                )
            }
        }
    }
}

@Composable
private fun DpadSection() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "MOVE CURSOR",
            color = Color.Gray,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))

        InputButton("UP", ChessEngine.INPUT_UP)

        Row {
            InputButton("LT", ChessEngine.INPUT_LEFT)
            Spacer(modifier = Modifier.size(60.dp))
            InputButton("RT", ChessEngine.INPUT_RIGHT)
        }

        InputButton("DN", ChessEngine.INPUT_DOWN)
    }
}

@Composable
private fun InputButton(
    label: String,
    inputCode: Int,
    color: Color = Color.White,
    wide: Boolean = false
) {
    var isPressed by remember { mutableStateOf(false) }

    val bgColor = if (isPressed) color else color.copy(alpha = 0.15f)
    val textColor = if (isPressed) Color.Black else color
    val width = if (wide) 120.dp else 56.dp

    Box(
        modifier = Modifier
            .size(width, 56.dp)
            .background(bgColor, RoundedCornerShape(12.dp))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .pointerInput(inputCode) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        ChessEngine.nativeInputSet(inputCode, true)
                        tryAwaitRelease()
                        isPressed = false
                        ChessEngine.nativeInputSet(inputCode, false)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
