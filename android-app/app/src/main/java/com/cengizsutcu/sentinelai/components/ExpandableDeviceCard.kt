package com.cengizsutcu.sentinelai.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cengizsutcu.sentinelai.ui.theme.*

// Cihazın taşıyacağı bilgilerin veri modeli
data class DeviceInfo(
    val name: String,
    val type: String,
    val status: String, // "Güvenli", "Uyarı", "Tehlikeli", "Çevrimdışı"
    val icon: ImageVector,
    val ipAddress: String = "192.168.1.103",
    val macAddress: String = "D5:E6:F7:A8:B9:C0",
    val dataUsage: String = "2.8 GB"
)

@Composable
fun ExpandableDeviceCard(device: DeviceInfo) {
    // Kartın açık mı kapalı mı olduğunu tutan hafıza
    var isExpanded by remember { mutableStateOf(false) }

    // Duruma göre renk belirleme
    val statusColor = when (device.status) {
        "Güvenli" -> SentinelGreen
        "Uyarı" -> SentinelYellow
        "Tehlikeli" -> SentinelRed
        else -> TextSecondary // Çevrimdışı
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { isExpanded = !isExpanded }, // Tıklandığında açık/kapalı durumunu tersine çevir
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        // Tasarımdaki gibi sadece sol tarafa renkli kalın çizgi vermek için ince bir hile yapıyoruz
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // 1. Üst Kısım: Her zaman görünen özet satırı
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(statusColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = device.icon, contentDescription = null, tint = statusColor)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = device.name, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(text = device.type, color = TextSecondary, fontSize = 12.sp)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = device.status, color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    // Açık veya kapalı olmasına göre ok işaretini değiştiriyoruz
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }
            }

            // 2. Alt Kısım: Yalnızca tıklandığında (isExpanded == true) animasyonla açılan detaylar
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E232B)) // Alt kısmı hafif daha farklı bir siyah yapıyoruz
                        .padding(16.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(text = "IP", color = TextSecondary, fontSize = 12.sp)
                            Text(text = device.ipAddress, color = SentinelCyan, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Veri Kullanımı", color = TextSecondary, fontSize = 12.sp)
                            Text(text = device.dataUsage, color = SentinelCyan, fontSize = 14.sp)
                        }
                        Column {
                            Text(text = "MAC", color = TextSecondary, fontSize = 12.sp)
                            Text(text = device.macAddress, color = TextPrimary, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Bağlantılar", color = TextSecondary, fontSize = 12.sp)
                            Text(text = "2", color = TextPrimary, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Engelle ve Detay Butonları
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedButton(
                            onClick = { /* Cihazı engelleme mantığı */ },
                            modifier = Modifier.weight(1f).height(40.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Text("Engelle")
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Button(
                            onClick = { /* Detay sayfasına gitme mantığı */ },
                            modifier = Modifier.weight(1f).height(40.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SentinelCyan.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Text("Detay", color = SentinelCyan)
                        }
                    }
                }
            }
        }
    }
}