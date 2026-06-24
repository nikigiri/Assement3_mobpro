package com.nikigiri00058.stylevault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nikigiri00058.stylevault.ui.screen.MainScreen
import com.nikigiri00058.stylevault.ui.theme.StyleVaultTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            StyleVaultTheme {
                MainScreen()
            }
        }
    }
}