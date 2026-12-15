package com.cengizsutcu.sentinelai.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cengizsutcu.sentinelai.ui.theme.*

// Tek bir kutunun nasıl görüneceğini belirleyen şablonumuz
@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.padding(4.dp), // Kutular arası boşluk
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, CardBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // İkonun arkasındaki hafif şeffaf renkli kutucuk
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = iconColor)
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Sağ taraftaki Yazılar
            Column {
                Text(text = value, color = iconColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = title, color = TextSecondary, fontSize = 12.sp, lineHeight = 14.sp)
            }
        }
    }
}

// 4 kutuyu yan yana ve alt alta dizdiğimiz ana fonksiyon
@Composable
fun DashboardMetricsSection() {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        // Üstteki iki kutu (Row = Yan Yana)
        Row(modifier = Modifier.fillMaxWidth()) {
            MetricCard(
                title = "Cihazlar\nbağlı",
                value = "12",
                icon = Icons.Filled.Wifi,
                iconColor = SentinelGreen,
                modifier = Modifier.weight(1f) // Ekranı eşit paylaşmalarını sağlar
            )
            MetricCard(
                title = "Tehditler\naktif",
                value = "3",
                icon = Icons.Filled.Warning,
                iconColor = SentinelRed,
                modifier = Modifier.weight(1f)
            )
        }
        // Alttaki iki kutu
        Row(modifier = Modifier.fillMaxWidth()) {
            MetricCard(
                title = "İzlenen\npaket/sn",
                value = "847",
                icon = Icons.Filled.ShowChart,
                iconColor = SentinelCyan,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "AI Skoru\ndoğruluk",
                value = "98%",
                icon = Icons.Filled.Bolt,
                iconColor = Color(0xFFA020F0), // Tasarımdaki Mor Renk
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D1117)
@Composable
fun DashboardMetricsPreview() {
    DashboardMetricsSection()
}