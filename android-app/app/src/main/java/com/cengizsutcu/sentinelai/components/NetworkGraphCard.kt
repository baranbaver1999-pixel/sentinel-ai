package com.cengizsutcu.sentinelai.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cengizsutcu.sentinelai.ui.theme.*

@Composable
fun NetworkGraphCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, CardBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Üst Başlık ve CANLI İbaresi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Ağ Trafiği", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Son 5 dakika", color = TextSecondary, fontSize = 12.sp)
                }

                // Canlı Göstergesi
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(SentinelGreen, CircleShape))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "CANLI", color = SentinelGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Grafiğin Çizildiği Kısım (Canvas)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Sahte veri noktaları (0.0 ile 1.0 arasında yükseklikler)
                    val mockData = listOf(0.4f, 0.6f, 0.5f, 0.8f, 0.9f, 0.7f, 0.6f, 0.4f, 0.3f, 0.4f, 0.6f, 0.8f, 0.8f, 0.9f, 0.8f)

                    val width = size.width
                    val height = size.height
                    val stepX = width / (mockData.size - 1)

                    val path = Path()
                    mockData.forEachIndexed { index, value ->
                        val x = index * stepX
                        // Y eksenini ters çeviriyoruz (Compose'da 0 en üsttedir)
                        val y = height - (value * height)
                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }

                    // Çizginin altındaki degrade (gradient) dolgu efekti
                    val fillPath = Path().apply {
                        addPath(path)
                        lineTo(width, height)
                        lineTo(0f, height)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(SentinelRed.copy(alpha = 0.3f), Color.Transparent),
                            startY = 0f,
                            endY = height
                        )
                    )

                    // Kırmızı Ana Çizgi
                    drawPath(
                        path = path,
                        color = SentinelRed,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Alt Kısım: Açıklamalar (Legend)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.width(12.dp).height(2.dp).background(SentinelGreen))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Normal trafik", color = TextSecondary, fontSize = 12.sp)

                Spacer(modifier = Modifier.width(24.dp))

                Box(modifier = Modifier.width(12.dp).height(2.dp).background(SentinelRed))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Şüpheli trafik", color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D1117)
@Composable
fun NetworkGraphCardPreview() {
    NetworkGraphCard()
}