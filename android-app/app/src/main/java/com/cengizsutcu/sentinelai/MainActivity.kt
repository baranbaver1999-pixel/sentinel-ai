package com.cengizsutcu.sentinelai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.cengizsutcu.sentinelai.ui.theme.SentinelAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SentinelAITheme {
                // Tüm uygulamayı ve menüleri yöneten ana çatımız
                SentinelApp()
            }
        }
    }
}