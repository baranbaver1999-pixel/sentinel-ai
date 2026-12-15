package com.cengizsutcu.sentinelai.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import com.cengizsutcu.sentinelai.network.ApiStats
import com.cengizsutcu.sentinelai.network.SentinelApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun AnalysisScreen() {
    val scrollState = rememberScrollState()
    var selectedTab by remember { mutableStateOf(0) }

    // --- CANLI VERİ: Gerçek model metrikleri ---
    var stats by remember { mutableStateOf<ApiStats?>(SentinelApi.lastStats) }
    LaunchedEffect(Unit) {
        while (true) {
            val s = withContext(Dispatchers.IO) { SentinelApi.fetchStats() }
            if (s != null) stats = s
            delay(SentinelApi.POLL_MS)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        // --- ÜST METRİKLER ---
        Row(modifier = Modifier.fillMaxWidth()) {
            AnalysisMetricBox(Icons.Filled.Psychology, SentinelGreen, stats?.accuracy?.let { "%.1f%%".format(it) } ?: "98.2%", "Model Doğruluğu", Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            AnalysisMetricBox(Icons.Filled.Shield, SentinelRed, stats?.attackFlows?.toString() ?: "2,847", "Engellenen", Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            AnalysisMetricBox(Icons.Filled.ShowChart, SentinelYellow, stats?.let { "%.1f%%".format(it.anomalyRate) } ?: "3.8%", "Anomali Oranı", Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            AnalysisMetricBox(Icons.Filled.Memory, SentinelCyan, stats?.featureCount?.toString() ?: "47", "Özellik Sayısı", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- SEKME MENÜSÜ ---
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AnalysisTabButton("Trafik", selectedTab == 0) { selectedTab = 0 }
            AnalysisTabButton("AI Model", selectedTab == 1) { selectedTab = 1 }
            AnalysisTabButton("Cihaz Riski", selectedTab == 2) { selectedTab = 2 }
            AnalysisTabButton("Anomali", selectedTab == 3) { selectedTab = 3 }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- İÇERİKLER ---
        when (selectedTab) {
            0 -> TrafficContent()
            1 -> AiModelContent()
            2 -> DeviceRiskContent()
            3 -> AnomalyContent()
        }
    }
}

// ==========================================
// 1. TRAFİK SEKRESİ
// ==========================================
@Composable
fun TrafficContent() {
    val normalData = listOf(600, 650, 680, 631, 500, 300, 250, 200, 220, 280, 350, 450, 550, 650, 750, 800, 820, 780, 650, 500, 400, 350, 300, 350)
    val anomalyData = listOf(350, 450, 480, 511, 480, 50, 40, 35, 45, 30, 40, 35, 45, 50, 40, 35, 40, 50, 45, 50, 40, 35, 30, 25)

    val maxVal = maxOf(normalData.maxOrNull() ?: 1, anomalyData.maxOrNull() ?: 1) * 1.2f

    var touchedIndex by remember { mutableIntStateOf(-1) }

    ChartCard("24 Saatlik Trafik") {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Bugün", color = TextSecondary, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            val canvasWidth = maxWidth

            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = { touchedIndex = -1 },
                            onDragCancel = { touchedIndex = -1 }
                        ) { change, _ ->
                            val step = size.width / 23f
                            touchedIndex = (change.position.x / step).roundToInt().coerceIn(0, 23)
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                val step = size.width / 23f
                                touchedIndex = (it.x / step).roundToInt().coerceIn(0, 23)
                                tryAwaitRelease()
                                touchedIndex = -1
                            }
                        )
                    }
            ) {
                val w = size.width
                val h = size.height
                val stepX = w / 23f

                for (i in 0..3) {
                    val y = h - (h * (i / 3f))
                    drawLine(
                        color = CardBorder.copy(alpha = 0.3f),
                        start = Offset(0f, y), end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )
                }

                fun createSmoothPath(data: List<Int>): Path {
                    val path = Path()
                    path.moveTo(0f, h - (data[0] / maxVal * h))
                    for (i in 1 until data.size) {
                        val p1x = (i - 1) * stepX
                        val p1y = h - (data[i - 1] / maxVal * h)
                        val p2x = i * stepX
                        val p2y = h - (data[i] / maxVal * h)
                        val cx = (p1x + p2x) / 2
                        path.cubicTo(cx, p1y, cx, p2y, p2x, p2y)
                    }
                    return path
                }

                val normalPath = createSmoothPath(normalData)
                val normalFillPath = Path().apply {
                    addPath(normalPath)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(normalFillPath, brush = Brush.verticalGradient(listOf(SentinelGreen.copy(alpha = 0.2f), Color.Transparent)), style = Fill)
                drawPath(normalPath, color = SentinelGreen, style = Stroke(width = 2.dp.toPx()))

                val anomalyPath = createSmoothPath(anomalyData)
                val anomalyFillPath = Path().apply {
                    addPath(anomalyPath)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(anomalyFillPath, brush = Brush.verticalGradient(listOf(SentinelRed.copy(alpha = 0.4f), Color.Transparent)), style = Fill)
                drawPath(anomalyPath, color = SentinelRed, style = Stroke(width = 2.dp.toPx()))

                if (touchedIndex != -1) {
                    val cx = touchedIndex * stepX
                    val yNormal = h - (normalData[touchedIndex] / maxVal * h)
                    val yAnomaly = h - (anomalyData[touchedIndex] / maxVal * h)

                    drawLine(color = Color.White.copy(alpha = 0.7f), start = Offset(cx, 0f), end = Offset(cx, h), strokeWidth = 1.dp.toPx())

                    drawCircle(color = Color.White, radius = 6.dp.toPx(), center = Offset(cx, yNormal))
                    drawCircle(color = SentinelGreen, radius = 4.dp.toPx(), center = Offset(cx, yNormal))

                    drawCircle(color = Color.White, radius = 6.dp.toPx(), center = Offset(cx, yAnomaly))
                    drawCircle(color = SentinelRed, radius = 4.dp.toPx(), center = Offset(cx, yAnomaly))
                }
            }

            if (touchedIndex != -1) {
                val stepX = canvasWidth / 23f
                val currentX = stepX * touchedIndex.toFloat()
                val isRightSide = touchedIndex > 12
                val tooltipX = if (isRightSide) currentX - 120.dp else currentX + 12.dp

                Box(
                    modifier = Modifier
                        .offset(x = tooltipX, y = 30.dp)
                        .background(Color(0xFF1E232B), RoundedCornerShape(8.dp))
                        .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(text = String.format("%02d:00", touchedIndex), color = TextSecondary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row {
                            Text("Normal: ", color = SentinelGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${normalData[touchedIndex]}", color = SentinelGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Row {
                            Text("Anomali: ", color = SentinelRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${anomalyData[touchedIndex]}", color = SentinelRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text("06:00", modifier = Modifier.fillMaxWidth(6f/23f).wrapContentWidth(Alignment.End), color = TextSecondary, fontSize = 11.sp)
            Text("12:00", modifier = Modifier.fillMaxWidth(12f/23f).wrapContentWidth(Alignment.End), color = TextSecondary, fontSize = 11.sp)
            Text("18:00", modifier = Modifier.fillMaxWidth(18f/23f).wrapContentWidth(Alignment.End), color = TextSecondary, fontSize = 11.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp, 4.dp).background(SentinelGreen))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Normal trafik", color = TextSecondary, fontSize = 12.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp, 4.dp).background(SentinelRed))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Anomali", color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

// ==========================================
// 2. AI MODEL SEKRESİ
// ==========================================
@Composable
fun AiModelContent() {
    Column {
        ChartCard("Model Performans Radarı") {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(180.dp)) {
                    val radius = size.width / 2
                    val center = Offset(radius, radius)
                    val angles = listOf(0.0, 60.0, 120.0, 180.0, 240.0, 300.0).map { Math.toRadians(it - 90.0) }

                    for (step in 1..4) {
                        val stepRadius = radius * (step / 4f)
                        val path = Path().apply {
                            angles.forEachIndexed { index, angle ->
                                val x = center.x + stepRadius * cos(angle).toFloat()
                                val y = center.y + stepRadius * sin(angle).toFloat()
                                if (index == 0) moveTo(x, y) else lineTo(x, y)
                            }
                            close()
                        }
                        drawPath(path, color = CardBorder, style = Stroke(1.dp.toPx()))
                    }

                    angles.forEach { angle ->
                        drawLine(color = CardBorder, start = center, end = Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat()), strokeWidth = 1.dp.toPx())
                    }

                    val dataValues = listOf(0.9f, 0.85f, 0.75f, 0.95f, 0.8f, 0.88f)
                    val dataPath = Path().apply {
                        angles.forEachIndexed { index, angle ->
                            val v = dataValues[index]
                            val x = center.x + (radius * v) * cos(angle).toFloat()
                            val y = center.y + (radius * v) * sin(angle).toFloat()
                            if (index == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    drawPath(dataPath, color = SentinelGreen.copy(alpha = 0.2f), style = Fill)
                    drawPath(dataPath, color = SentinelGreen, style = Stroke(2.dp.toPx()))

                    angles.forEachIndexed { index, angle ->
                        val v = dataValues[index]
                        drawCircle(color = SentinelGreen, radius = 4.dp.toPx(), center = Offset(center.x + (radius * v) * cos(angle).toFloat(), center.y + (radius * v) * sin(angle).toFloat()))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        ChartCard("Saldırı Dağılımı") {
            Row(modifier = Modifier.fillMaxWidth().height(180.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(140.dp)) {
                    val stroke = 30.dp.toPx()
                    drawArc(SentinelRed, -90f, 136f, false, style = Stroke(stroke))
                    drawArc(SentinelYellow, 46f, 86f, false, style = Stroke(stroke))
                    drawArc(SentinelCyan, 132f, 65f, false, style = Stroke(stroke))
                    drawArc(Color(0xFFB388FF), 197f, 40f, false, style = Stroke(stroke))
                    drawArc(TextSecondary, 237f, 33f, false, style = Stroke(stroke))
                }
                Spacer(modifier = Modifier.width(24.dp))
                Column(modifier = Modifier.weight(1f)) {
                    DonutLegendRow(SentinelRed, "DDoS", "38%")
                    DonutLegendRow(SentinelYellow, "Brute Force", "24%")
                    DonutLegendRow(SentinelCyan, "Port Scan", "18%")
                    DonutLegendRow(Color(0xFFB388FF), "Malware", "11%")
                    DonutLegendRow(TextSecondary, "Diğer", "4%")
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        ChartCard("Karışıklık Matrisi") {
            Column {
                Row(modifier = Modifier.fillMaxWidth()) {
                    MatrixBox("TP", "4,821", "True Positive", SentinelGreen, Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    MatrixBox("TN", "12,340", "True Negative", SentinelCyan, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    MatrixBox("FP", "143", "False Positive", SentinelYellow, Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    MatrixBox("FN", "256", "False Negative", SentinelRed, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun DonutLegendRow(color: Color, label: String, percent: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).background(color))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, color = TextSecondary, fontSize = 12.sp)
        }
        Text(percent, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MatrixBox(title: String, value: String, desc: String, color: Color, modifier: Modifier) {
    Box(
        modifier = modifier.background(Color(0xFF1E232B), RoundedCornerShape(8.dp)).border(1.dp, CardBorder, RoundedCornerShape(8.dp)).padding(16.dp)
    ) {
        Column {
            Text(title, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Text(desc, color = TextSecondary, fontSize = 10.sp)
        }
    }
}

// ==========================================
// 3. CİHAZ RİSKİ SEKRESİ
// ==========================================
@Composable
fun DeviceRiskContent() {
    ChartCard("Cihaz Risk Skoru") {
        Column {
            RiskBar("Akıllı TV", 89, SentinelRed)
            RiskBar("Kapı Kilidi", 76, SentinelRed)
            RiskBar("Router", 54, SentinelYellow)
            RiskBar("IP Kamera", 41, SentinelYellow)
            RiskBar("Hoparlör", 28, SentinelCyan)
            RiskBar("Ampul", 8, SentinelGreen)

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2A1C3D), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFB388FF).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Text("AI ÖNERİ", color = Color(0xFFB388FF), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Akıllı TV ve Kapı Kilidi cihazları yüksek risk skoruna sahip. Bu cihazları ağ segmentasyonu ile izole etmenizi önerilir.",
                        color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun RiskBar(deviceName: String, score: Int, color: Color) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(deviceName, color = TextSecondary, fontSize = 13.sp)
            Text("$score/100", color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = score / 100f, // SÜSLÜ PARANTEZLER KALDIRILDI
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = Color(0xFF1E232B)
        )
    }
}

// ==========================================
// 4. ANOMALİ SEKRESİ
// ==========================================
@Composable
fun AnomalyContent() {
    val anomalyData = listOf(12, 8, 142, 186, 94, 14, 6, 4, 11, 18, 9, 15, 21, 67, 41, 30, 18, 24, 32, 28, 16, 12, 9, 7)
    val maxVal = anomalyData.maxOrNull() ?: 0
    val maxIdx = anomalyData.indexOf(maxVal)
    val startHour = String.format("%02d:00", (maxIdx - 1).coerceAtLeast(0))
    val endHour = String.format("%02d:00", (maxIdx + 1).coerceAtMost(23))
    val dynamicSubtitle = "$startHour–$endHour pik anomali saati tespit edildi"

    var touchedIndex by remember { mutableIntStateOf(-1) }

    Column {
        ChartCard("Saatlik Anomali Dağılımı") {
            Text(text = dynamicSubtitle, color = TextSecondary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Column(
                    modifier = Modifier.fillMaxHeight().padding(bottom = 20.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Text("200", color = TextSecondary, fontSize = 10.sp)
                    Text("150", color = TextSecondary, fontSize = 10.sp)
                    Text("100", color = TextSecondary, fontSize = 10.sp)
                    Text("50", color = TextSecondary, fontSize = 10.sp)
                    Text("0", color = TextSecondary, fontSize = 10.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.fillMaxSize()) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        val canvasWidth = maxWidth
                        val canvasHeight = maxHeight
                        val barWidth = canvasWidth / 24

                        androidx.compose.foundation.Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragEnd = { touchedIndex = -1 },
                                        onDragCancel = { touchedIndex = -1 }
                                    ) { change, _ ->
                                        val index = (change.position.x / (size.width / 24)).toInt().coerceIn(0, 23)
                                        touchedIndex = index
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            val index = (it.x / (size.width / 24)).toInt().coerceIn(0, 23)
                                            touchedIndex = index
                                            tryAwaitRelease()
                                            touchedIndex = -1
                                        }
                                    )
                                }
                        ) {
                            val w = size.width
                            val h = size.height
                            val bw = w / 24f

                            for (i in 0..4) {
                                val y = h - (h * (i / 4f))
                                drawLine(
                                    color = CardBorder.copy(alpha = 0.5f), start = Offset(0f, y), end = Offset(w, y),
                                    strokeWidth = 1.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                                )
                            }

                            if (touchedIndex != -1) {
                                drawRect(color = Color.LightGray.copy(alpha = 0.7f), topLeft = Offset(touchedIndex * bw, 0f), size = Size(bw, h))
                            }

                            anomalyData.forEachIndexed { index, value ->
                                val barH = (value / 200f) * h
                                val barColor = when {
                                    value > 120 -> SentinelRed
                                    value > 50 -> SentinelYellow
                                    else -> SentinelCyan
                                }
                                drawRect(color = barColor, topLeft = Offset(index * bw + (bw * 0.15f), h - barH), size = Size(bw * 0.7f, barH))
                            }
                        }

                        if (touchedIndex != -1) {
                            val currentX = barWidth * touchedIndex.toFloat()
                            val isRightSide = touchedIndex > 12
                            val tooltipX = if (isRightSide) currentX - 95.dp else currentX + barWidth + 4.dp

                            val rawY = canvasHeight * (1f - (anomalyData[touchedIndex] / 200f)) - 30.dp
                            val tooltipY = rawY.coerceIn(0.dp, canvasHeight - 50.dp)

                            Box(
                                modifier = Modifier
                                    .offset(x = tooltipX, y = tooltipY)
                                    .background(Color(0xFF1E232B), RoundedCornerShape(8.dp))
                                    .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Column {
                                    Text(text = String.format("%02d", touchedIndex), color = TextSecondary, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row {
                                        Text("Anomali: ", color = SentinelGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("${anomalyData[touchedIndex]}", color = SentinelGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        for (i in 0..23) {
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                if (i % 2 != 0) {
                                    Text(text = String.format("%02d", i), color = TextSecondary, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ChartCard("Özellik Önemi (Top 5)") {
            Column {
                FeatureBar("Paket boyutu varyansı", 94)
                FeatureBar("Bağlantı frekansı", 87)
                FeatureBar("Hedef port dağılımı", 82)
                FeatureBar("Protokol tipi", 71)
                FeatureBar("Bağlantı süresi", 65)
            }
        }
    }
}

@Composable
fun FeatureBar(featureName: String, importance: Int) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(featureName, color = TextSecondary, fontSize = 13.sp)
            Text("$importance%", color = SentinelCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = importance / 100f, // SÜSLÜ PARANTEZLER KALDIRILDI
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
            color = SentinelCyan,
            trackColor = Color(0xFF1E232B)
        )
    }
}

// --- ORTAK BİLEŞENLER ---
@Composable
fun ChartCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, CardBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (title != "24 Saatlik Trafik") {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
            }
            content()
        }
    }
}

@Composable
fun AnalysisMetricBox(icon: ImageVector, iconColor: Color, value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(72.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, CardBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).background(iconColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = value, color = iconColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = label, color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun AnalysisTabButton(title: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) SentinelCyan.copy(alpha = 0.1f) else Color.Transparent)
            .border(width = 1.dp, color = if (isSelected) SentinelCyan else CardBorder, shape = RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title, color = if (isSelected) SentinelCyan else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}