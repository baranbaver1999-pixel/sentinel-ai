package com.cengizsutcu.sentinelai.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

@Composable
fun SettingsScreen() {
    val scrollState = rememberScrollState()

    // YENİ: Duyarlılık seviyesini aklında tutan state (Varsayılan olarak "Orta" seçili)
    var selectedSensitivity by remember { mutableStateOf("Orta") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .padding(bottom = 80.dp) // Alt menü payı
    ) {
        // --- PROFİL KARTI ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, SentinelGreen.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(56.dp).background(SentinelGreen.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Filled.PersonOutline, contentDescription = null, tint = SentinelGreen, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = "Admin Kullanıcı", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(text = "admin@sentinel-ai.local", color = TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).background(SentinelGreen, androidx.compose.foundation.shape.CircleShape))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Pro Plan • Aktif", color = SentinelGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- BİLDİRİM AYARLARI ---
        SettingsGroup(title = "BİLDİRİM AYARLARI", icon = Icons.Filled.NotificationsNone) {
            SettingsSwitchRow("Push Bildirimleri", "Anlık mobil bildirimler", true)
            Divider(color = CardBorder)
            SettingsSwitchRow("Kritik Uyarılar", "Saldırı ve ihlal bildirimleri", true)
            Divider(color = CardBorder)
            SettingsSwitchRow("Yüksek Öncelikli", "", true)
            Divider(color = CardBorder)
            SettingsSwitchRow("Orta Öncelikli", "", false)
            Divider(color = CardBorder)
            SettingsSwitchRow("E-posta Bildirimi", "admin@sentinel-ai.local", true)
            Divider(color = CardBorder)
            SettingsSwitchRow("SMS Bildirimi", "+90 5XX XXX XX XX", false)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- GÜVENLİK AYARLARI ---
        SettingsGroup(title = "GÜVENLİK AYARLARI", icon = Icons.Filled.Security) {
            SettingsSwitchRow("Otomatik Engelleme", "Tehditleri anında engelle", true)
            Divider(color = CardBorder)
            SettingsSwitchRow("Güvenlik Duvarı", "Paket filtreleme aktif", true)
            Divider(color = CardBorder)
            SettingsSwitchRow("Derin Paket İnceleme", "DPI - CPU yoğun işlem", false)
            Divider(color = CardBorder)
            SettingsSwitchRow("IDS/IPS Sistemi", "İzinsiz giriş tespiti", true)
            Divider(color = CardBorder)
            SettingsSwitchRow("VPN Zorunluluğu", "Tüm trafik VPN üzerinden", false)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- AI MODEL AYARLARI ---
        SettingsGroup(title = "AI MODEL AYARLARI", icon = Icons.Filled.AutoGraph) {
            SettingsSwitchRow("Gerçek Zamanlı Analiz", "Sürekli ML taraması", true)
            Divider(color = CardBorder)
            SettingsSwitchRow("Sürekli Öğrenme", "Model ağ verisinden öğrenir", true)
            Divider(color = CardBorder)
            SettingsSwitchRow("Anomali Tespiti", "Davranışsal analiz", true)
            Divider(color = CardBorder)

            // YENİ: Etkileşimli Duyarlılık Seviyesi
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(text = "Duyarlılık Seviyesi", color = TextPrimary, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().background(BackgroundDark, RoundedCornerShape(8.dp)).padding(4.dp)
                ) {
                    SegmentButton(
                        title = "Düşük",
                        isSelected = selectedSensitivity == "Düşük",
                        onClick = { selectedSensitivity = "Düşük" },
                        modifier = Modifier.weight(1f)
                    )
                    SegmentButton(
                        title = "Orta",
                        isSelected = selectedSensitivity == "Orta",
                        onClick = { selectedSensitivity = "Orta" },
                        modifier = Modifier.weight(1f)
                    )
                    SegmentButton(
                        title = "Yüksek",
                        isSelected = selectedSensitivity == "Yüksek",
                        onClick = { selectedSensitivity = "Yüksek" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- AĞ İZLEME ---
        SettingsGroup(title = "AĞ İZLEME", icon = Icons.Filled.Wifi) {
            SettingsSwitchRow("Ağ İzleme", "Tüm cihazları izle", true)
            Divider(color = CardBorder)
            SettingsSwitchRow("Port Taraması Tespiti", "", true)
            Divider(color = CardBorder)
            SettingsSwitchRow("Coğrafi Engelleme", "Yüksek riskli ülkeleri engelle", false)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- HESAP VE GİZLİLİK ---
        SettingsGroup(title = "HESAP VE GİZLİLİK", icon = Icons.Filled.Lock) {
            SettingsActionRow("Şifre Değiştir", "Son değişiklik: 45 gün önce")
            Divider(color = CardBorder)
            SettingsActionRow("İki Faktörlü Kimlik Doğrulama", "TOTP aktif")
            Divider(color = CardBorder)
            SettingsActionRow("Oturum Yönetimi", "2 aktif oturum")
            Divider(color = CardBorder)
            SettingsActionRow("API Anahtarları", "3 anahtar tanımlı")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- HAKKINDA ---
        SettingsGroup(title = "HAKKINDA", icon = Icons.Filled.Info) {
            SettingsInfoRow("Uygulama Sürümü", "v2.4.1")
            Divider(color = CardBorder)
            SettingsInfoRow("AI Model Sürümü", "RF-v3.2.0")
            Divider(color = CardBorder)
            SettingsInfoRow("Son Güncelleme", "2026-06-07")
            Divider(color = CardBorder)
            SettingsInfoRow("Lisans", "Pro Plan")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- TEHLİKELİ BÖLGE ---
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Icon(imageVector = Icons.Filled.WarningAmber, contentDescription = null, tint = SentinelRed, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "TEHLİKELİ BÖLGE", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SentinelRed.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                OutlinedButton(
                    onClick = { /* Sıfırlama işlemi */ },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(48.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SentinelRed),
                    border = BorderStroke(1.dp, SentinelRed),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Tüm Ayarları Sıfırla", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- ŞABLONLAR (COMPONENTS) ---

// Kategori Başlığı ve Çerçevesi
@Composable
fun SettingsGroup(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = SentinelGreen, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = title, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, CardBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth(), content = content)
        }
    }
}

// Switch'li (Aç/Kapat) Satır
@Composable
fun SettingsSwitchRow(title: String, subtitle: String, defaultChecked: Boolean) {
    var isChecked by remember { mutableStateOf(defaultChecked) }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontSize = 14.sp)
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, color = TextSecondary, fontSize = 12.sp)
            }
        }
        Switch(
            checked = isChecked,
            onCheckedChange = { isChecked = it },
            colors = SwitchDefaults.colors(
                checkedThumbColor = BackgroundDark,
                checkedTrackColor = SentinelGreen,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = BackgroundDark,
                uncheckedBorderColor = TextSecondary
            )
        )
    }
}

// Tıklanabilir (Yönlendirmeli) Satır
@Composable
fun SettingsActionRow(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Alt sayfaya git */ }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, color = TextSecondary, fontSize = 12.sp)
            }
        }
        Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary)
    }
}

// Sadece Bilgi Gösteren Satır
@Composable
fun SettingsInfoRow(title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = TextSecondary, fontSize = 14.sp)
        Text(text = value, color = SentinelGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

// YENİ: Tıklanabilir hale getirilmiş Duyarlılık Seviyesi Butonu
@Composable
fun SegmentButton(title: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp)) // Tıklama (ripple) efektinin dışarı taşmasını engeller
            .background(if (isSelected) SentinelYellow.copy(alpha = 0.1f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (isSelected) SentinelYellow else Color.Transparent,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable { onClick() } // Tıklama olayını ekledik
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (isSelected) SentinelYellow else TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}