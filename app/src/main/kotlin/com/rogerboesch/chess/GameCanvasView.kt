package com.rogerboesch.chess

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp

@Composable
fun GameCanvas(lines: IntArray, texts: Array<String>) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = Modifier.fillMaxSize()) {
        if (lines.isEmpty()) return@Canvas

        val count = lines[0]
        if (count <= 0 && texts.isEmpty()) return@Canvas

        val scaleX = size.width / ChessEngine.SCREEN_WIDTH.toFloat()
        val scaleY = size.height / ChessEngine.SCREEN_HEIGHT.toFloat()

        // Draw text entries first (on top area, before lines)
        drawTextEntriesOnTop(texts, scaleX, size.width, textMeasurer)

        // Draw lines
        for (i in 0 until count) {
            val offset = 1 + i * 5
            if (offset + 4 >= lines.size) break

            val x0 = lines[offset] * scaleX
            val y0 = lines[offset + 1] * scaleY
            val x1 = lines[offset + 2] * scaleX
            val y1 = lines[offset + 3] * scaleY
            val brightness = lines[offset + 4]

            val color = brightnessToColor(brightness)

            drawLine(
                color = color,
                start = Offset(x0, y0),
                end = Offset(x1, y1),
                strokeWidth = 2f
            )
        }
    }
}

private fun brightnessToColor(brightness: Int): Color {
    val b = brightness.coerceIn(0, 127)
    val f = b / 127f
    return Color(f, f, f, 1f)
}

private fun DrawScope.drawTextEntriesOnTop(
    texts: Array<String>,
    scaleX: Float,
    canvasWidth: Float,
    textMeasurer: TextMeasurer
) {
    if (texts.isEmpty()) return

    // Render text entries at the top of the screen, with larger font
    // The chess game sends 2 text lines per side (left = player, right = computer)
    // We position them at fixed y offsets at the top

    val fontSize = 16f
    var lineIndex = 0

    for (entry in texts) {
        val parts = entry.split(",", limit = 5)
        if (parts.size < 5) continue

        val x = parts[0].toIntOrNull() ?: continue
        val brightness = parts[3].toIntOrNull() ?: continue
        val text = parts[4]

        if (text.isEmpty()) continue

        val color = brightnessToColor(brightness)

        val style = TextStyle(
            color = color,
            fontSize = fontSize.sp,
            fontFamily = FontFamily.Monospace
        )

        val layoutResult = textMeasurer.measure(text, style)

        // Position: use original x scaled, but place y at top of screen
        val textX = x * scaleX
        val textY = 8f + lineIndex * (fontSize * 1.6f)
        lineIndex++

        drawText(
            textLayoutResult = layoutResult,
            topLeft = Offset(textX, textY)
        )
    }
}
