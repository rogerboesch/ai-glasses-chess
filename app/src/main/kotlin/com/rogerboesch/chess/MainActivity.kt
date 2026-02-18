@file:OptIn(ExperimentalProjectedApi::class)

package com.rogerboesch.chess

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.xr.projected.ProjectedContext
import androidx.xr.projected.experimental.ExperimentalProjectedApi

class MainActivity : ComponentActivity() {

    private var glassesLaunched by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                if (glassesLaunched) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    InputControllerScreen()
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    ConnectionScreen(onLaunched = { glassesLaunched = true })
                }
            }
        }
    }
}

@Composable
fun ConnectionScreen(onLaunched: () -> Unit) {
    val context = LocalContext.current
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(32.dp))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                val scope = rememberCoroutineScope()
                val isGlassesConnected by ProjectedContext.isProjectedDeviceConnected(
                    context,
                    scope.coroutineContext
                ).collectAsStateWithLifecycle(initialValue = false)
                Button(
                    onClick = {
                        val options = ProjectedContext.createProjectedActivityOptions(context)
                        val intent = Intent(context, GlassesMainActivity::class.java)
                        context.startActivity(intent, options.toBundle())
                        onLaunched()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isGlassesConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    ),
                    enabled = isGlassesConnected
                ) {
                    Text(
                        text = stringResource(id = R.string.launch),
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = stringResource(id = R.string.status_prefix) + if (isGlassesConnected) stringResource(
                        id = R.string.status_connected
                    ) else stringResource(id = R.string.status_disconnected),
                    style = MaterialTheme.typography.titleMedium
                )
            } else {
                Text(
                    text = stringResource(id = R.string.unsupported_android_version),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
