package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ScholarlyCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.MonoFontFamily
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

@Composable
fun MathsLabScreen(hindiFirst: Boolean) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "3D ठोस • Solids",
        "आलेख • Graph",
        "रेखाएँ व कोण • Angles",
        "पाइथागोरस",
        "प्रायिकता"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                SectionHeader(
                    titleHi = "इंटरैक्टिव 3D गणित प्रयोगशाला",
                    titleEn = "Interactive 3D Geometry, Lines & Angles, Graphs",
                    hindiFirst = hindiFirst
                )
            }

            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("maths_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                0 -> Solid3DLabPane()
                1 -> CoordinatePlotterPane()
                2 -> LinesAndAnglesLabPane()
                3 -> PythagorasLabPane()
                else -> ProbabilityLabPane()
            }
        }
    }
}

@Composable
private fun Solid3DLabPane() {
    var solidType by remember { mutableIntStateOf(0) } // 0=Cube, 1=Cylinder, 2=Cone, 3=Sphere
    val solidNames = listOf("घन • Cube", "बेलन • Cylinder", "शंकु • Cone", "गोला • Sphere")
    var radiusOrSide by remember { mutableFloatStateOf(5f) }
    var height by remember { mutableFloatStateOf(10f) }
    var rotY by remember { mutableFloatStateOf(0.5f) }
    var rotX by remember { mutableFloatStateOf(0.35f) }

    val r = radiusOrSide.toDouble()
    val h = height.toDouble()
    val (tsa, vol, formulaText) = when (solidType) {
        0 -> Triple(6 * r * r, r.pow(3), "TSA = 6a²,  V = a³")
        1 -> Triple(2 * PI * r * (r + h), PI * r * r * h, "TSA = 2πr(r+h),  V = πr²h")
        2 -> {
            val l = sqrt(r * r + h * h)
            Triple(PI * r * (r + l), (1.0 / 3.0) * PI * r * r * h, "TSA = πr(r+l),  V = ⅓πr²h")
        }
        else -> Triple(4 * PI * r * r, (4.0 / 3.0) * PI * r.pow(3), "SA = 4πr²,  V = (4/3)πr³")
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                solidNames.forEachIndexed { idx, name ->
                    FilterChip(
                        selected = solidType == idx,
                        onClick = { solidType = idx },
                        label = { Text(name.substringBefore(" •")) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        solidNames[solidType],
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .background(Color(0xFF0F172A), RoundedCornerShape(14.dp))
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    rotY += dragAmount.x * 0.012f
                                    rotX = (rotX + dragAmount.y * 0.012f).coerceIn(-1.2f, 1.2f)
                                }
                            }
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val scale = 7.5f
                        when (solidType) {
                            0 -> {
                                // 3D projected Cube
                                val s = radiusOrSide * scale
                                val pts = listOf(
                                    floatArrayOf(-s, -s, -s), floatArrayOf(s, -s, -s),
                                    floatArrayOf(s, s, -s), floatArrayOf(-s, s, -s),
                                    floatArrayOf(-s, -s, s), floatArrayOf(s, -s, s),
                                    floatArrayOf(s, s, s), floatArrayOf(-s, s, s)
                                ).map { p ->
                                    val x1 = p[0] * cos(rotY) - p[2] * sin(rotY)
                                    val z1 = p[0] * sin(rotY) + p[2] * cos(rotY)
                                    val y2 = p[1] * cos(rotX) - z1 * sin(rotX)
                                    Offset(cx + x1, cy + y2)
                                }
                                val edges = listOf(
                                    0 to 1, 1 to 2, 2 to 3, 3 to 0,
                                    4 to 5, 5 to 6, 6 to 7, 7 to 4,
                                    0 to 4, 1 to 5, 2 to 6, 3 to 7
                                )
                                edges.forEach { (a, b) ->
                                    drawLine(Color(0xFFFBBF24), pts[a], pts[b], strokeWidth = 4f)
                                }
                            }
                            1 -> {
                                // 3D Cylinder
                                val radPx = radiusOrSide * scale
                                val hPx = height * scale * 0.8f
                                val ellipseY = (radPx * 0.35f * cos(rotX)).coerceAtLeast(8f)
                                drawOval(Color(0xFF60A5FA), Offset(cx - radPx, cy - hPx / 2f - ellipseY / 2f), Size(radPx * 2f, ellipseY), style = Stroke(4f))
                                drawOval(Color(0xFF60A5FA), Offset(cx - radPx, cy + hPx / 2f - ellipseY / 2f), Size(radPx * 2f, ellipseY), style = Stroke(4f))
                                drawLine(Color(0xFF60A5FA), Offset(cx - radPx, cy - hPx / 2f), Offset(cx - radPx, cy + hPx / 2f), 4f)
                                drawLine(Color(0xFF60A5FA), Offset(cx + radPx, cy - hPx / 2f), Offset(cx + radPx, cy + hPx / 2f), 4f)
                            }
                            2 -> {
                                // 3D Cone
                                val radPx = radiusOrSide * scale
                                val hPx = height * scale * 0.9f
                                val ellipseY = (radPx * 0.35f * cos(rotX)).coerceAtLeast(8f)
                                val apex = Offset(cx, cy - hPx / 2f)
                                drawOval(Color(0xFF34D399), Offset(cx - radPx, cy + hPx / 2f - ellipseY / 2f), Size(radPx * 2f, ellipseY), style = Stroke(4f))
                                drawLine(Color(0xFF34D399), apex, Offset(cx - radPx, cy + hPx / 2f), 4f)
                                drawLine(Color(0xFF34D399), apex, Offset(cx + radPx, cy + hPx / 2f), 4f)
                            }
                            else -> {
                                // 3D Sphere with longitude & latitude rings
                                val radPx = radiusOrSide * scale * 1.15f
                                drawCircle(Color(0xFFFBBF24), radius = radPx, center = Offset(cx, cy), style = Stroke(4f))
                                drawOval(
                                    Color(0xFF93C5FD).copy(alpha = 0.7f),
                                    Offset(cx - radPx, cy - radPx * 0.35f),
                                    Size(radPx * 2f, radPx * 0.7f),
                                    style = Stroke(2.5f)
                                )
                                drawOval(
                                    Color(0xFF93C5FD).copy(alpha = 0.7f),
                                    Offset(cx - radPx * abs(cos(rotY)).coerceAtLeast(0.2f), cy - radPx),
                                    Size(radPx * 2f * abs(cos(rotY)).coerceAtLeast(0.2f), radPx * 2f),
                                    style = Stroke(2.5f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("3D घुमाने के लिए ड्रैग करें • Drag Canvas to rotate")
                    Text(if (solidType == 0) "भुजा (a) = ${radiusOrSide.toInt()} cm" else "त्रिज्या (r) = ${radiusOrSide.toInt()} cm")
                    Slider(value = radiusOrSide, onValueChange = { radiusOrSide = it }, valueRange = 2f..10f)
                    if (solidType == 1 || solidType == 2) {
                        Text("ऊँचाई (h) = ${height.toInt()} cm")
                        Slider(value = height, onValueChange = { height = it }, valueRange = 4f..14f)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(formulaText, style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily))
                            Text(
                                String.format(Locale.US, "कुल पृष्ठीय क्षेत्रफल (TSA) = %.2f cm²", tsa),
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily)
                            )
                            Text(
                                String.format(Locale.US, "आयतन (Volume) = %.2f cm³", vol),
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoordinatePlotterPane() {
    var slopeM by remember { mutableFloatStateOf(1.5f) }
    var interceptC by remember { mutableFloatStateOf(1f) }
    var isQuadratic by remember { mutableIntStateOf(0) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = isQuadratic == 0, onClick = { isQuadratic = 0 }, label = { Text("रैखिक y = mx + c") })
                        FilterChip(selected = isQuadratic == 1, onClick = { isQuadratic = 1 }, label = { Text("द्विघात y = ax² + c") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .background(Color(0xFF0F172A), RoundedCornerShape(14.dp))
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val unit = 22f
                        // Grid & Axes
                        drawLine(Color.White.copy(alpha = 0.5f), Offset(0f, cy), Offset(size.width, cy), 2f)
                        drawLine(Color.White.copy(alpha = 0.5f), Offset(cx, 0f), Offset(cx, size.height), 2f)

                        val path = Path()
                        var started = false
                        for (px in 0..size.width.toInt() step 4) {
                            val x = (px - cx) / unit
                            val y = if (isQuadratic == 0) slopeM * x + interceptC else (slopeM * 0.25f) * x * x + interceptC
                            val py = cy - y * unit
                            if (py in -50f..(size.height + 50f)) {
                                if (!started) {
                                    path.moveTo(px.toFloat(), py)
                                    started = true
                                } else {
                                    path.lineTo(px.toFloat(), py)
                                }
                            }
                        }
                        drawPath(path, Color(0xFFFBBF24), style = Stroke(width = 4f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("m/a = ${String.format(Locale.US, "%.1f", slopeM)}  |  c = ${String.format(Locale.US, "%.1f", interceptC)}")
                    Slider(value = slopeM, onValueChange = { slopeM = it }, valueRange = -3f..3f)
                    Slider(value = interceptC, onValueChange = { interceptC = it }, valueRange = -4f..4f)
                }
            }
        }
    }
}

@Composable
private fun PythagorasLabPane() {
    var a by remember { mutableFloatStateOf(3f) }
    var b by remember { mutableFloatStateOf(4f) }
    val c = sqrt(a * a + b * b)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "पाइथागोरस प्रमेय दृश्य • a² + b² = c²",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(Color(0xFF0F172A), RoundedCornerShape(14.dp))
                    ) {
                        val unit = 20f
                        val ox = size.width * 0.35f
                        val oy = size.height * 0.65f
                        val ax = ox + a * unit
                        val by = oy - b * unit
                        val tri = Path().apply {
                            moveTo(ox, oy)
                            lineTo(ax, oy)
                            lineTo(ox, by)
                            close()
                        }
                        drawPath(tri, Color(0xFF34D399), style = Stroke(4f))
                        drawRect(Color(0xFFFBBF24).copy(alpha = 0.3f), Offset(ox, oy), Size(a * unit, a * unit))
                        drawRect(Color(0xFF60A5FA).copy(alpha = 0.3f), Offset(ox - b * unit, by), Size(b * unit, b * unit))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("आधार a = ${a.toInt()}  |  लंब b = ${b.toInt()}")
                    Slider(value = a, onValueChange = { a = it }, valueRange = 2f..7f)
                    Slider(value = b, onValueChange = { b = it }, valueRange = 2f..6f)
                    Text(
                        text = String.format(Locale.US, "a²(%.0f) + b²(%.0f) = c²(%.1f)  ⇒  कर्ण c = %.2f", a * a, b * b, c * c, c),
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ProbabilityLabPane() {
    var heads by remember { mutableIntStateOf(0) }
    var tails by remember { mutableIntStateOf(0) }
    val total = heads + tails
    val pHead = if (total == 0) 0f else heads.toFloat() / total

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "प्रायिकता प्रयोगशाला • Empirical Coin Toss Lab",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { if (Random.nextBoolean()) heads++ else tails++ },
                            modifier = Modifier.weight(1f)
                        ) { Text("1 बार उछालें • Toss 1") }
                        Button(
                            onClick = {
                                repeat(50) { if (Random.nextBoolean()) heads++ else tails++ }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("50 बार उछालें • Toss 50") }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("कुल अभिप्रयोग (Total): $total  |  चित्त (Heads): $heads  |  पट (Tails): $tails")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        String.format(Locale.US, "प्रायोगिक P(Head) = %.3f  (सैद्धांतिक = 0.500)", pHead),
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(progress = { pHead }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { heads = 0; tails = 0 }) {
                        Text("रीसेट करें • Reset")
                    }
                }
            }
        }
    }
}
