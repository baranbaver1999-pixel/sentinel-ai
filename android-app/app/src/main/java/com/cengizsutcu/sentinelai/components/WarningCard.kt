package com.cengizsutcu.sentinelai.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cengizsutcu.sentinelai.ui.theme.*

@Composable
fun WarningCard() {
    // Hafıza (State): Hangi butonun aktif olduğunu burada tutuyoruz. Varsayılan "Uyarı".
    var selectedStatus by remember { mutableStateOf("Uyarı") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, SentinelYellow),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = "Uyarı",
                tint = SentinelYellow,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "UYARI",
                color = SentinelYellow,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "3 şüpheli aktivite tespit edildi",
                color = TextSecondary,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                // Güvenli Butonu
                StatusTag(
                    text = "Güvenli",
                    color = SentinelGreen,
                    isActive = (selectedStatus == "Güvenli"),
                    onClick = { selectedStatus = "Güvenli" }
                )
                Spacer(modifier = Modifier.width(8.dp))

                // Uyarı Butonu
                StatusTag(
                    text = "Uyarı",
                    color = SentinelYellow,
                    isActive = (selectedStatus == "Uyarı"),
                    onClick = { selectedStatus = "Uyarı" }
                )
                Spacer(modifier = Modifier.width(8.dp))

                // Tehlike Butonu
                StatusTag(
                    text = "Tehlike",
                    color = SentinelRed,
                    isActive = (selectedStatus == "Tehlike"),
                    onClick = { selectedStatus = "Tehlike" }
                )
            }
        }
    }
}

// onClick parametresi ve clickable modifier'ı eklendi
@Composable
fun StatusTag(text: String, color: Color, isActive: Boolean, onClick: () -> Unit) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (isActive) color else CardBorder),
        modifier = Modifier.clickable { onClick() } // Tıklanma olayını dinler
    ) {
        Text(
            text = text,
            color = if (isActive) color else TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D1117)
@Composable
fun WarningCardPreview() {
    WarningCard()
}