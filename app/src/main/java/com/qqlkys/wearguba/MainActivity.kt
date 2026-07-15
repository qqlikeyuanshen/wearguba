package com.qqlkys.wearguba

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.TimeText
import com.qqlkys.wearguba.ui.GubaApp
import com.qqlkys.wearguba.ui.GubaVM

class MainActivity : ComponentActivity() {
    private val vm = GubaVM()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WearApp(vm) }
    }
}

@Composable
fun WearApp(vm: GubaVM) {
    MaterialTheme(
        colors = MaterialTheme.colors.copy(
            background = Color(0xFF1A1A2E),
            surface = Color(0xFF22223B),
            primary = Color(0xFF4361EE),
            onPrimary = Color.White,
            onBackground = Color.White,
            onSurface = Color.White,
            error = Color(0xFFFF4444),
            secondary = Color(0xFFFFB800),
            onSecondary = Color.White
        )
    ) {
        Scaffold(modifier = Modifier.fillMaxSize(), timeText = { TimeText() }) {
            GubaApp(vm)
        }
    }
}
