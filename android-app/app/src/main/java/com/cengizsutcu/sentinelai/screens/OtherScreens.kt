package com.cengizsutcu.sentinelai.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.cengizsutcu.sentinelai.ui.theme.BackgroundDark
import com.cengizsutcu.sentinelai.ui.theme.TextSecondary

// Şimdilik hepsi ortasında yazı olan boş siyah ekranlar
@Composable
fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize().background(BackgroundDark),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title, color = TextSecondary)
    }
}