package com.cengizsutcu.sentinelai.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cengizsutcu.sentinelai.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.cengizsutcu.sentinelai.network.ApiEvent
import com.cengizsutcu.sentinelai.network.ApiStats
import com.cengizsutcu.sentinelai.network.SentinelApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ==========================================
// ANA EKRAN DÜZENİ (DASHBOARD SCREEN)
// ==========================================
@Composable
fun DashboardScreen(
    onNavigateToAnalysis: () -> Unit,
    onNavigateToAlerts: () -> Unit
) {
    val scrollState = rememberScrollState()

    var isScanning by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // --- CANLI VERİ: Backend'den olayları ve durumu 3 sn'de bir çek ---
    var liveEvents by remember { mutableStateOf<List<ApiEvent>>(SentinelApi.lastEvents?.take(3) ?: emptyList()) }
    var liveStats by remember { mutableStateOf<ApiStats?>(SentinelApi.lastStats) }
    LaunchedEffect(Unit) {
        while (true) {
            val ev = withContext(Dispatchers.IO) { SentinelApi.fetchEvents(50) }
            val st = withContext(Dispatchers.IO) { SentinelApi.fetchStats() }
            if (ev != null) liveEvents = ev.take(3)
            if (st != null) liveStats = st
            delay(SentinelApi.POLL_MS)
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "spin")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinAngle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(scrollState)
            .padding(top = 16.dp, bottom = 80.dp)
    ) {
        // Dynamic Warning Card
        WarningCard(
            liveState = liveStats?.let {
                when (it.status) {
                    "GÜVENLİ" -> 0
                    "UYARI" -> 1
                    else -> 2
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Dynamic Metrics
        DashboardMetricsSection()

        Spacer(modifier = Modifier.height(8.dp))

        // Interactive Graph
        NetworkGraphCard()

        Spacer(modifier = Modifier.height(16.dp))

        // Network Scan Button
        Button(
            onClick = {
                if (!isScanning) {
                    isScanning = true
                    coroutineScope.launch {
                        delay(3000)
                        isScanning = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SentinelGreen.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SentinelGreen)
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "Yenile",
                tint = SentinelGreen,
                modifier = Modifier.rotate(if (isScanning) angle else 0f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isScanning) "TARAMA YAPILIYOR..." else "AĞI TARA",
                color = SentinelGreen,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Recent Events Title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Son Olaylar", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Tümü >",
                color = SentinelGreen,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onNavigateToAlerts() }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Logs and AI Card
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            if (liveEvents.isEmpty()) {
                // Backend kapalıysa / henüz olay yoksa eski sahte veriler görünür
                RecentEventCard("Yetkisiz Giriş", "Akıllı Kapı Kilidi", "2 dk önce", SentinelRed)
                RecentEventCard("Port Taraması", "Modem/Router", "8 dk önce", SentinelYellow)
                RecentEventCard("Şüpheli Trafik", "Akıllı TV", "15 dk önce", SentinelCyan)
            } else {
                liveEvents.forEach { e ->
                    RecentEventCard(
                        e.title, e.device, e.time,
                        when (e.severity) {
                            "KRİTİK" -> SentinelRed
                            "YÜKSEK" -> SentinelYellow
                            else -> SentinelCyan
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AiAnalysisCard(onNavigate = onNavigateToAnalysis)
        }
    }
}

// ==========================================
// BİLEŞENLER (COMPONENTS)
// ==========================================

// 1. TAM RENK DEĞİŞTİREN UYARI KARTI
@Composable
fun WarningCard(liveState: Int? = null) {
    var selectedState by remember { mutableIntStateOf(0) }
    // Backend'den canlı durum gelirse kartın rengini otomatik güncelle
    LaunchedEffect(liveState) {
        if (liveState != null) selectedState = liveState
    }

    val activeColor = when (selectedState) {
        0 -> SentinelGreen
        1 -> SentinelYellow
        else -> SentinelRed
    }

    val title = when (selectedState) {
        0 -> "GÜVENLİ"
        1 -> "UYARI"
        else -> "TEHLİKE"
    }

    val subtitle = when (selectedState) {
        0 -> "Tüm sistemler normal"
        1 -> "3 şüpheli aktivite tespit edildi"
        else -> "Aktif saldırı devam ediyor!"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = activeColor.copy(alpha = 0.05f)),
        border = BorderStroke(1.dp, activeColor.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(activeColor.copy(alpha = 0.1f), CircleShape)
                        .border(1.dp, activeColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = activeColor,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .size(22.dp)
                        .background(activeColor, CircleShape)
                        .border(2.dp, BackgroundDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedState == 0) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = BackgroundDark,
                            modifier = Modifier.size(12.dp)
                        )
                    } else {
                        Text(
                            text = "!",
                            color = BackgroundDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = title, color = activeColor, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitle, color = TextSecondary, fontSize = 13.sp)

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                StateButton("Güvenli", selectedState == 0, SentinelGreen) { selectedState = 0 }
                Spacer(modifier = Modifier.width(8.dp))
                StateButton("Uyarı", selectedState == 1, SentinelYellow) { selectedState = 1 }
                Spacer(modifier = Modifier.width(8.dp))
                StateButton("Tehlike", selectedState == 2, SentinelRed) { selectedState = 2 }
            }
        }
    }
}

@Composable
fun StateButton(text: String, isSelected: Boolean, activeColor: Color, onClick: () -> Unit) {
    val borderColor = if (isSelected) activeColor else CardBorder
    val textColor = if (isSelected) activeColor else TextSecondary
    val bgColor = if (isSelected) activeColor.copy(alpha = 0.1f) else Color.Transparent

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

// 2. ÜST METRİKLER (4 KUTU)
@Composable
fun DashboardMetricsSection() {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            MetricCard("12", "Cihazlar", "bağlı", Icons.Filled.Wifi, SentinelGreen, Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            MetricCard("3", "Tehditler", "aktif", Icons.Filled.Warning, SentinelRed, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            MetricCard("847", "İzlenen", "paket/sn", Icons.Filled.Timeline, SentinelCyan, Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            MetricCard("98%", "AI Skoru", "doğruluk", Icons.Filled.Bolt, Color(0xFFB388FF), Modifier.weight(1f))
        }
    }
}

@Composable
fun MetricCard(value: String, title: String, subtitle: String, icon: ImageVector, iconColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(80.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, CardBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(36.dp).background(iconColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.Center) {
                Text(text = value, color = iconColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = title, color = TextPrimary, fontSize = 12.sp)
                Text(text = subtitle, color = TextSecondary, fontSize = 10.sp)
            }
        }
    }
}

// 3. GRAFİK KARTI (BALONCUKLU VE ÇİFT ÇİZGİLİ)
@Composable
fun NetworkGraphCard() {
    val normalData = listOf(750.1234, 780.5678, 820.1234, 850.9876, 868.4909, 810.3333)
    val anomalyData = listOf(35.1234, 42.5678, 38.1234, 45.9876, 48.6212, 40.3333)
    val timeLabels = listOf("13:01", "13:02", "13:03", "13:04", "13:05", "13:06")

    val maxVal = maxOf(normalData.maxOrNull() ?: 1.0, anomalyData.maxOrNull() ?: 1.0).toFloat() * 1.2f
    var touchedIndex by remember { mutableIntStateOf(-1) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, CardBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = "Ağ Trafiği", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Son 5 dakika", color = TextSecondary, fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).background(SentinelGreen, CircleShape))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "CANLI", color = SentinelGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                val canvasWidth = maxWidth

                androidx.compose.foundation.Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = { touchedIndex = -1 },
                                onDragCancel = { touchedIndex = -1 }
                            ) { change, _ ->
                                val step = size.width / (normalData.size - 1)
                                touchedIndex = (change.position.x / step).toInt().coerceIn(0, normalData.size - 1)
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    val step = size.width / (normalData.size - 1)
                                    touchedIndex = (it.x / step).toInt().coerceIn(0, normalData.size - 1)
                                    tryAwaitRelease()
                                    touchedIndex = -1
                                }
                            )
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val stepX = w / (normalData.size - 1)

                    fun createPath(data: List<Double>): Path {
                        val path = Path()
                        path.moveTo(0f, h - ((data[0].toFloat() / maxVal) * h))
                        for (i in 1 until data.size) {
                            val p1x = (i - 1) * stepX
                            val p1y = h - ((data[i - 1].toFloat() / maxVal) * h)
                            val p2x = i * stepX
                            val p2y = h - ((data[i].toFloat() / maxVal) * h)
                            val cx = (p1x + p2x) / 2
                            path.cubicTo(cx, p1y, cx, p2y, p2x, p2y)
                        }
                        return path
                    }

                    val normalPath = createPath(normalData)
                    drawPath(path = normalPath, color = SentinelGreen, style = Stroke(width = 2.dp.toPx()))

                    val anomalyPath = createPath(anomalyData)
                    val anomalyFillPath = Path().apply {
                        addPath(anomalyPath)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(path = anomalyFillPath, brush = Brush.verticalGradient(listOf(SentinelRed.copy(alpha = 0.3f), Color.Transparent)), style = Fill)
                    drawPath(path = anomalyPath, color = SentinelRed, style = Stroke(width = 2.dp.toPx()))

                    if (touchedIndex != -1) {
                        val cx = touchedIndex * stepX
                        val yNormal = h - ((normalData[touchedIndex].toFloat() / maxVal) * h)
                        val yAnomaly = h - ((anomalyData[touchedIndex].toFloat() / maxVal) * h)

                        drawLine(color = Color.White.copy(alpha = 0.5f), start = Offset(cx, 0f), end = Offset(cx, h), strokeWidth = 1.dp.toPx())

                        drawCircle(color = Color.White, radius = 5.dp.toPx(), center = Offset(cx, yNormal))
                        drawCircle(color = SentinelGreen, radius = 3.dp.toPx(), center = Offset(cx, yNormal))

                        drawCircle(color = Color.White, radius = 5.dp.toPx(), center = Offset(cx, yAnomaly))
                        drawCircle(color = SentinelRed, radius = 3.dp.toPx(), center = Offset(cx, yAnomaly))
                    }
                }

                if (touchedIndex != -1) {
                    val stepX = canvasWidth / (normalData.size - 1)
                    val currentX = stepX * touchedIndex.toFloat()
                    val isRightSide = touchedIndex > (normalData.size / 2)

                    val tooltipX = if (isRightSide) currentX - 190.dp else currentX + 16.dp

                    Box(
                        modifier = Modifier
                            .offset(x = tooltipX, y = 10.dp)
                            .background(Color(0xFF1E232B), RoundedCornerShape(8.dp))
                            .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(text = timeLabels[touchedIndex], color = TextSecondary, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row {
                                Text("Normal : ", color = SentinelGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("${normalData[touchedIndex]}", color = SentinelGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row {
                                Text("Şüpheli : ", color = SentinelRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("${anomalyData[touchedIndex]}", color = SentinelRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(12.dp, 3.dp).background(SentinelGreen))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Normal trafik", color = TextSecondary, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(12.dp, 3.dp).background(SentinelRed))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Şüpheli trafik", color = TextSecondary, fontSize = 12.sp)
                }
            }
        }
    }
}

// 4. SON OLAYLAR VE AI KARTI
@Composable
fun RecentEventCard(title: String, device: String, time: String, iconColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, iconColor.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).background(iconColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (iconColor == SentinelRed) Icons.Filled.Lock else if (iconColor == SentinelYellow) Icons.Filled.Visibility else Icons.Filled.Warning,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = device, color = TextSecondary, fontSize = 12.sp)
                }
            }
            Text(text = time, color = TextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
fun AiAnalysisCard(onNavigate: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onNavigate() },
        colors = CardDefaults.cardColors(containerColor = SentinelCyan.copy(alpha = 0.05f)),
        border = BorderStroke(1.dp, SentinelCyan.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).background(SentinelCyan.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Filled.AutoGraph, contentDescription = null, tint = SentinelCyan, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "AI Detaylı Analiz", color = SentinelCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Ağ trafiği makine öğrenmesi raporu", color = TextSecondary, fontSize = 12.sp)
                }
            }
            Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = SentinelCyan)
        }
    }
}