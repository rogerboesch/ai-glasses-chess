@file:OptIn(ExperimentalProjectedApi::class)

package com.rogerboesch.chess

import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import androidx.xr.glimmer.GlimmerTheme
import androidx.xr.glimmer.surface
import androidx.xr.projected.ProjectedDisplayController
import androidx.xr.projected.experimental.ExperimentalProjectedApi
import kotlinx.coroutines.launch

private const val TAG = "Chess"

class GlassesMainActivity : ComponentActivity() {

    private var projectedDisplayController: ProjectedDisplayController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep phone screen on
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        // Turn on phone screen if it was off/locked
        setShowWhenLocked(true)
        setTurnScreenOn(true)

        lifecycleScope.launch {
            try {
                projectedDisplayController = ProjectedDisplayController.create(this@GlassesMainActivity)
                // Keep glasses display on
                projectedDisplayController?.addLayoutParamsFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                Log.i(TAG, "ProjectedDisplayController initialized and FLAG_KEEP_SCREEN_ON added")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to initialize ProjectedDisplayController", e)
            }
        }

        ChessEngine.nativeInit()
        Log.i(TAG, "Chess engine initialized")

        setContent {
            GlimmerTheme {
                Box(
                    modifier = Modifier
                        .surface(focusable = false)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    GlassesChessView()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        projectedDisplayController?.close()
    }
}

@Composable
fun GlassesChessView() {
    var lines by remember { mutableStateOf(intArrayOf(0)) }
    var texts by remember { mutableStateOf(emptyArray<String>()) }

    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis {
                ChessEngine.nativeUpdate()
                lines = ChessEngine.nativeGetLines()
                texts = ChessEngine.nativeGetTexts()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        GameCanvas(lines = lines, texts = texts)
    }
}
