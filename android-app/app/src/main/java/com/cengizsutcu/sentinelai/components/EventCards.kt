package com.cengizsutcu.sentinelai.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cengizsutcu.sentinelai.ui.theme.*

// 1. İnce Uzun Olay (Log) Kartı Şablonu
@Composable
fun RecentEventCard(
    title: String,
    device: String,
    time: String,
    iconColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, iconColor.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Sol taraftaki renkli ikon kutusu
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(iconColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Filled.Warning, contentDescription = null, tint = iconColor)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = "$device • $time", color = TextSecondary, fontSize = 12.sp)
                }
            }

            // Sağ taraftaki "ENGELLENDİ" etiketi
            Surface(
                color = SentinelGreen.copy(alpha = 0.1f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SentinelGreen.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "ENGELLENDİ",
                    color = SentinelGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// 2. Sayfanın en altındaki Mor AI Analiz Kartı
@Composable
fun AiAnalysisCard(onNavigate: () -> Unit) {
    val aiPurple = Color(0xFFB388FF) // Tasarımdaki mor/lila tonu

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1A29)), // Hafif morumsu arka plan
        border = BorderStroke(1.dp, aiPurple.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Filled.AutoGraph, contentDescription = "AI", tint = aiPurple)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "AI ANALİZ", color = aiPurple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Akıllı TV cihazınız gece 02:00-04:00 arası normalden 3.4x daha fazla dış sunucuya bağlantı kuruyor. Botnet enfeksiyonu olasılığı: %74",
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Tıklanabilir Detaylı Analiz Metni
            Text(
                text = "Detaylı analiz ->",
                color = aiPurple,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigate() } // Tıklanınca yukarıya haber verecek
            )
        }
    }
}