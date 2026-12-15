package com.cengizsutcu.sentinelai.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cengizsutcu.sentinelai.ui.theme.*
import com.cengizsutcu.sentinelai.network.SentinelApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

// --- 1. VERİ MODELİ ---
data class AlertInfo(
    val id: Int,
    val title: String,
    val device: String,
    val time: String,
    val severity: String, // "KRİTİK", "YÜKSEK", "ORTA"
    val description: String,
    val sourceIp: String,
    val icon: ImageVector,
    val isActive: Boolean = true,
    val isRead: Boolean = false
)

// --- 2. ANA SAYFA MANTIĞI ---
@Composable
fun AlertsScreen() {
    // Tüm uyarıları tuttuğumuz ve değişiklikleri ekrana anında yansıtan akıllı liste
    val alerts = remember {
        mutableStateListOf(
            AlertInfo(1, "Yetkisiz Giriş Denemesi", "Akıllı Kapı Kilidi", "14:32:18", "KRİTİK", "192.168.1.78 adresinden 60 saniyede 847 başarısız oturum açma denemesi tespit edildi. Brute-force saldırısı engellendi.", "185.220.101.47", Icons.Filled.NoEncryption),
            AlertInfo(2, "Botnet Davranışı Tespit Edildi", "Akıllı TV", "02:14:55", "KRİTİK", "Cihaz gece 02:00-04:00 arasında 34 farklı dış sunucuya şüpheli bağlantılar kurdu. LockBit 3.0 C2 sunucusu imzası eşleşti.", "198.51.100.0", Icons.Filled.Bolt),
            AlertInfo(3, "Port Taraması Algılandı", "Modem/Router", "14:29:44", "YÜKSEK", "Ağ geçidinde ardışık port tarama aktivitesi tespit edildi.", "203.0.113.5", Icons.Filled.Visibility),
            AlertInfo(4, "Anormal Veri Transferi", "Akıllı TV", "04:47:11", "YÜKSEK", "Dışarıya doğru yüksek hacimli veri çıkışı tespit edildi.", "198.51.100.0", Icons.Filled.Timeline),
            AlertInfo(5, "Güvensiz Kamera Erişimi", "IP Kamera 1", "11:05:30", "YÜKSEK", "Kamera yayınına şifresiz bir protokolden erişim sağlandı.", "10.0.0.5", Icons.Filled.VideocamOff),
            AlertInfo(6, "DDoS Saldırısı", "Modem/Router", "13:18:02", "KRİTİK", "SYN flood saldırısı tespit edildi. Saniyede 142k paket. Botnet kümesinden kaynaklanıyor, trafik engellendi.", "Multiple", Icons.Filled.Warning, isActive = false, isRead = true),
            AlertInfo(7, "TLS Sürüm Düşürme", "Modem/Router", "08:12:44", "ORTA", "Bağlantı protokolü güvensiz bir sürüme zorlanıyor.", "192.168.1.1", Icons.Filled.SecurityUpdateWarning, isActive = false, isRead = true)
        )
    }

    // --- CANLI VERİ: Backend'deki AI modelinin tespit ettiği saldırıları 3 sn'de bir çek ---
    LaunchedEffect(Unit) {
        var first = true
        while (true) {
            val cached = if (first) SentinelApi.lastEvents else null
            first = false
            val live = cached ?: withContext(Dispatchers.IO) { SentinelApi.fetchEvents(50) }
            if (live != null && live.isNotEmpty()) {
                alerts.removeAll { it.id < 1000 } // sahte (mock) uyarıları kaldır
                // eskiden yeniye ekle ki en yeni en üstte kalsın
                live.reversed().forEach { e ->
                    if (alerts.none { it.id == e.id + 1000 }) {
                        alerts.add(
                            0,
                            AlertInfo(
                                e.id + 1000, e.title, e.device, e.time, e.severity,
                                e.description, e.sourceIp, alertIconFor(e.attackType)
                            )
                        )
                    }
                }
                while (alerts.size > 50) alerts.removeAt(alerts.lastIndex)
            }
            delay(SentinelApi.POLL_MS)
        }
    }

    // Seçili sekme durumu (0: Tümü, 1: Aktif, 2: Çözüldü)
    var selectedTab by remember { mutableStateOf(0) }

    // Üst kutulardaki dinamik metrikleri hesaplıyoruz
    val totalCount = alerts.size
    val activeCount = alerts.count { it.isActive }
    val unreadCount = alerts.count { !it.isRead }
    val resolvedCount = alerts.count { !it.isActive }

    // Seçili sekmeye göre listeyi filtreliyoruz
    val filteredAlerts = when (selectedTab) {
        1 -> alerts.filter { it.isActive }
        2 -> alerts.filter { !it.isActive }
        else -> alerts // Tümü
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Üstteki 4'lü Metrik Kutuları
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AlertMetricBox(count = totalCount.toString(), label = "Toplam", color = TextSecondary, modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            AlertMetricBox(count = activeCount.toString(), label = "Aktif", color = SentinelRed, modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            AlertMetricBox(count = unreadCount.toString(), label = "Okunmamış", color = SentinelYellow, modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            AlertMetricBox(count = resolvedCount.toString(), label = "Çözüldü", color = SentinelGreen, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bildirim Banner'ı (Sadece okunmamış varsa görünür)
        if (unreadCount > 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SentinelYellow.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, SentinelYellow.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.NotificationsActive, contentDescription = null, tint = SentinelYellow, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "$unreadCount yeni bildirim bekliyor", color = SentinelYellow, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Tümünü oku",
                        color = SentinelYellow,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            // Tüm mesajları okundu olarak işaretleme mantığı
                            alerts.replaceAll { it.copy(isRead = true) }
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Tümü - Aktif - Çözüldü Sekmeleri (Segmented Button)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurface, RoundedCornerShape(8.dp))
                .padding(4.dp)
        ) {
            TabButton("Tümü", selectedTab == 0, onClick = { selectedTab = 0 }, modifier = Modifier.weight(1f))
            TabButton("Aktif", selectedTab == 1, onClick = { selectedTab = 1 }, modifier = Modifier.weight(1f))
            TabButton("Çözüldü", selectedTab == 2, onClick = { selectedTab = 2 }, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Uyarı Kartları Listesi
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(filteredAlerts, key = { it.id }) { alert ->
                AlertCard(
                    alert = alert,
                    onRead = {
                        val index = alerts.indexOfFirst { it.id == alert.id }
                        if (index != -1) alerts[index] = alerts[index].copy(isRead = true)
                    },
                    onResolve = {
                        val index = alerts.indexOfFirst { it.id == alert.id }
                        if (index != -1) alerts[index] = alerts[index].copy(isActive = false, isRead = true)
                    },
                    onClose = {
                        alerts.removeAll { it.id == alert.id }
                    }
                )
            }
        }
    }
}

// --- 3. BİLEŞENLER ---

@Composable
fun AlertMetricBox(count: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(64.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, CardBorder),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = count, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(text = label, color = TextSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
fun TabButton(title: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) SentinelCyan.copy(alpha = 0.1f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (isSelected) SentinelCyan else Color.Transparent,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title, color = if (isSelected) SentinelCyan else TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AlertCard(
    alert: AlertInfo,
    onRead: () -> Unit,
    onResolve: () -> Unit,
    onClose: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    // Temel rengi belirliyoruz
    val baseColor = when (alert.severity) {
        "KRİTİK" -> SentinelRed
        "YÜKSEK" -> SentinelYellow
        else -> SentinelCyan // ORTA
    }

    // Eğer çözüldüyse (aktif değilse) rengin şeffaflığını düşürerek soluk gösteriyoruz
    val severityColor = if (alert.isActive) baseColor else baseColor.copy(alpha = 0.5f)
    val titleColor = if (alert.isActive) TextPrimary else TextSecondary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable {
                isExpanded = !isExpanded
                if (!alert.isRead) onRead()
            },
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, severityColor.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(48.dp).background(severityColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = alert.icon, contentDescription = null, tint = severityColor)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = severityColor,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = alert.severity,
                                    color = BackgroundDark,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }

                            // Eğer çözüldüyse yanına yeşil ikon koy
                            if (!alert.isActive) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = SentinelGreen, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(text = "ÇÖZÜLDÜ", color = SentinelGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = alert.title, color = titleColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${alert.device} · ${alert.time}", color = TextSecondary, fontSize = 12.sp)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Okunmamışsa küçük kırmızı nokta
                    if (!alert.isRead) {
                        Box(modifier = Modifier.size(6.dp).background(SentinelRed, CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E232B))
                        .padding(16.dp)
                ) {
                    Text(text = alert.description, color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(text = "Kaynak IP", color = TextSecondary, fontSize = 12.sp)
                            Text(text = alert.sourceIp, color = SentinelCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text(text = "Zaman", color = TextSecondary, fontSize = 12.sp)
                            Text(text = alert.time, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // EĞER KART AKTİFSE BUTONLARI GÖSTER, ÇÖZÜLDÜYSE GİZLE
                    if (alert.isActive) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onResolve() },
                                modifier = Modifier.weight(1f).height(40.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SentinelGreen),
                                border = BorderStroke(1.dp, SentinelGreen)
                            ) {
                                Icon(imageVector = Icons.Filled.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Çözüldü")
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            OutlinedButton(
                                onClick = { onClose() },
                                modifier = Modifier.weight(1f).height(40.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                                border = BorderStroke(1.dp, CardBorder)
                            ) {
                                Icon(imageVector = Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Kapat")
                            }
                        }
                    }
                }
            }
        }
    }
}

// Saldırı türüne göre ikon seç
private fun alertIconFor(type: String): ImageVector {
    val t = type.lowercase()
    return when {
        t.contains("portscan") -> Icons.Filled.Visibility
        t.contains("patator") || t.contains("brute") -> Icons.Filled.NoEncryption
        t.contains("ddos") || t.startsWith("dos") -> Icons.Filled.Warning
        t == "bot" -> Icons.Filled.Bolt
        else -> Icons.Filled.Timeline
    }
}
