package com.cengizsutcu.sentinelai.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cengizsutcu.sentinelai.components.DeviceInfo
import com.cengizsutcu.sentinelai.components.ExpandableDeviceCard
import com.cengizsutcu.sentinelai.ui.theme.*
import com.cengizsutcu.sentinelai.network.SentinelApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun DevicesScreen() {
    // 1. Sahte (Mock) Cihaz Verilerimiz
    val baseDevices = remember {
        listOf(
            DeviceInfo("IP Kamera 2", "Hikvision • Güvenlik", "Güvenli", Icons.Filled.CameraAlt),
            DeviceInfo("Akıllı Ampul x4", "Philips Hue • Aydınlatma", "Güvenli", Icons.Filled.Lightbulb),
            DeviceInfo("Termostat", "Nest • Klima", "Güvenli", Icons.Filled.Thermostat),
            DeviceInfo("iPhone 14", "Apple • Telefon", "Güvenli", Icons.Filled.Smartphone),
            DeviceInfo("Ana Router", "TP-Link • Ağ Geçidi", "Uyarı", Icons.Filled.Router),
            DeviceInfo("IP Kamera 1", "Hikvision • Güvenlik", "Uyarı", Icons.Filled.CameraAlt),
            DeviceInfo("Akıllı Hoparlör", "Amazon Echo • Ses", "Uyarı", Icons.Filled.Speaker),
            DeviceInfo("Akıllı TV", "Samsung • Eğlence", "Tehlikeli", Icons.Filled.Tv),
            DeviceInfo("Akıllı Kapı Kilidi", "Yale • Güvenlik", "Tehlikeli", Icons.Filled.Lock),
            DeviceInfo("Eski Tablet", "Samsung • Tablet", "Çevrimdışı", Icons.Filled.Tablet)
        )
    }

    // --- CANLI VERİ: Backend'deki AI modelinin son 30 sn'deki tespitlerine göre cihaz durumu ---
    var liveStatus by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    LaunchedEffect(Unit) {
        while (true) {
            val m = withContext(Dispatchers.IO) { SentinelApi.fetchDeviceStatus() }
            if (m != null) liveStatus = m
            delay(SentinelApi.POLL_MS)
        }
    }
    val allDevices = baseDevices.map { d ->
        // Simülatördeki "Modem/Router" ekrandaki "Ana Router" cihazına karşılık gelir
        val key = if (d.name == "Ana Router") "Modem/Router" else d.name
        val s = liveStatus[key]
            ?: if (liveStatus.isNotEmpty() && d.status != "Çevrimdışı") "Güvenli" else null
        if (s != null) d.copy(status = s) else d
    }

    // 2. Filtreleme Hafızası (null ise hepsi seçili demektir)
    var selectedFilter by remember { mutableStateOf<String?>(null) }

    // Seçili filtreye göre listeyi güncelliyoruz
    val filteredDevices = if (selectedFilter == null) {
        allDevices
    } else {
        allDevices.filter { it.status == selectedFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Üstteki 4'lü Filtre Butonları
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FilterButton(
                count = allDevices.count { it.status == "Güvenli" }.toString(), title = "Güvenli", color = SentinelGreen,
                isSelected = selectedFilter == "Güvenli",
                // Eğer zaten seçiliyse ve tekrar tıklanırsa filtreyi kaldır (null yap)
                onClick = { selectedFilter = if (selectedFilter == "Güvenli") null else "Güvenli" },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilterButton(
                count = allDevices.count { it.status == "Uyarı" }.toString(), title = "Uyarı", color = SentinelYellow,
                isSelected = selectedFilter == "Uyarı",
                onClick = { selectedFilter = if (selectedFilter == "Uyarı") null else "Uyarı" },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilterButton(
                count = allDevices.count { it.status == "Tehlikeli" }.toString(), title = "Tehlikeli", color = SentinelRed,
                isSelected = selectedFilter == "Tehlikeli",
                onClick = { selectedFilter = if (selectedFilter == "Tehlikeli") null else "Tehlikeli" },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilterButton(
                count = allDevices.count { it.status == "Çevrimdışı" }.toString(), title = "Çevrimdışı", color = TextSecondary,
                isSelected = selectedFilter == "Çevrimdışı",
                onClick = { selectedFilter = if (selectedFilter == "Çevrimdışı") null else "Çevrimdışı" },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Liste Başlığı (Filtre durumuna göre metin değişir, örn: "4 CİHAZ • GÜVENLİ")
        val headerText = if (selectedFilter == null) {
            "${filteredDevices.size} CİHAZ"
        } else {
            "${filteredDevices.size} CİHAZ • ${selectedFilter?.uppercase()}"
        }

        Text(
            text = headerText,
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Cihazların Listelendiği Alan (LazyColumn)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp) // Alt menünün altına girmesini engeller
        ) {
            items(filteredDevices) { device ->
                ExpandableDeviceCard(device = device)
            }
        }
    }
}

// Filtre Kutucuğu Şablonu
@Composable
fun FilterButton(
    count: String,
    title: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(64.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            // Seçiliyse arka plan hafifçe o renkle parlar
            containerColor = if (isSelected) color.copy(alpha = 0.1f) else CardSurface
        ),
        border = BorderStroke(
            // Seçiliyse sınır çizgisi kalınlaşır ve belirginleşir
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) color else CardBorder
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = count, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(text = title, color = TextSecondary, fontSize = 11.sp)
        }
    }
}