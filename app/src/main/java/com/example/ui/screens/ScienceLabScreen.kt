package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun ScienceLabScreen(hindiFirst: Boolean) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("भौतिकी 3D • Physics", "रसायन • Chemistry", "जीव विज्ञान • Biology")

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
                    titleHi = "इंटरैक्टिव 3D विज्ञान प्रयोगशाला",
                    titleEn = "Interactive Touch-Driven Science Labs",
                    hindiFirst = hindiFirst
                )
            }

            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("science_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                0 -> PhysicsLabPane()
                1 -> ChemistryLabPane()
                else -> BiologyLabPane()
            }
        }
    }
}

@Composable
private fun PhysicsLabPane() {
    var experiment by remember { mutableIntStateOf(0) }
    val experiments = listOf("प्रक्षेप्य गति • Projectile", "3D गुरुत्वाकर्षण • Gravity", "ऊर्जा पेंडुलम • Energy", "ध्वनि तरंग • Sound")

    var velocity by remember { mutableFloatStateOf(25f) }
    var angleDeg by remember { mutableFloatStateOf(45f) }
    var orbitYaw by remember { mutableFloatStateOf(0.4f) }
    var orbitPitch by remember { mutableFloatStateOf(0.55f) }
    var planetMass by remember { mutableFloatStateOf(1.5f) }
    var waveFreq by remember { mutableFloatStateOf(3f) }
    var waveAmp by remember { mutableFloatStateOf(0.6f) }

    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(experiment) {
        while (true) {
            delay(30L)
            phase = (phase + 0.08f) % (2f * PI.toFloat())
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                experiments.forEachIndexed { idx, name ->
                    FilterChip(
                        selected = experiment == idx,
                        onClick = { experiment = idx },
                        label = { Text(name.substringBefore(" •")) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = experiments[experiment],
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val canvasBg = Color(0xFF0F172A)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .background(canvasBg, RoundedCornerShape(14.dp))
                            .pointerInput(experiment) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    orbitYaw += dragAmount.x * 0.01f
                                    orbitPitch = (orbitPitch + dragAmount.y * 0.01f).coerceIn(0.15f, 1.35f)
                                }
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        when (experiment) {
                            0 -> {
                                // Projectile Trajectory
                                val g = 9.8f
                                val rad = angleDeg * PI.toFloat() / 180f
                                val totalT = (2f * velocity * sin(rad)) / g
                                val maxRange = (velocity * velocity) / g
                                val scaleX = (w - 60f) / maxRange.coerceAtLeast(30f)
                                val scaleY = (h - 50f) / ((velocity * velocity) / (2f * g)).coerceAtLeast(15f)
                                val origin = Offset(30f, h - 25f)
                                drawLine(Color.White.copy(alpha = 0.4f), Offset(20f, h - 25f), Offset(w - 20f, h - 25f), 2f)

                                val path = Path()
                                val steps = 40
                                for (i in 0..steps) {
                                    val t = totalT * (i.toFloat() / steps)
                                    val px = origin.x + velocity * cos(rad) * t * scaleX
                                    val py = origin.y - (velocity * sin(rad) * t - 0.5f * g * t * t) * scaleY
                                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                                }
                                drawPath(path, Color(0xFFFBBF24), style = Stroke(width = 4f))

                                val animFrac = (phase / (2f * PI.toFloat()))
                                val curT = totalT * animFrac
                                val bx = origin.x + velocity * cos(rad) * curT * scaleX
                                val by = origin.y - (velocity * sin(rad) * curT - 0.5f * g * curT * curT) * scaleY
                                drawCircle(Color(0xFF34D399), radius = 10f, center = Offset(bx, by))
                            }
                            1 -> {
                                // Touch-rotatable 3D Orbital Gravity
                                val cx = w / 2f
                                val cy = h / 2f
                                val rMajor = w * 0.34f
                                val rMinor = rMajor * cos(orbitPitch)
                                drawOval(
                                    color = Color(0xFF93C5FD).copy(alpha = 0.4f),
                                    topLeft = Offset(cx - rMajor, cy - rMinor),
                                    size = Size(rMajor * 2f, rMinor * 2f),
                                    style = Stroke(width = 2.5f)
                                )
                                // Planet
                                drawCircle(Color(0xFFFBBF24), radius = 18f * planetMass.coerceIn(0.8f, 1.8f), center = Offset(cx, cy))
                                // Orbiting satellite
                                val ang = phase + orbitYaw
                                val sx = cx + rMajor * cos(ang)
                                val sy = cy + rMinor * sin(ang)
                                drawLine(Color(0xFF34D399), Offset(cx, cy), Offset(sx, sy), 2f)
                                drawCircle(Color(0xFF60A5FA), radius = 10f, center = Offset(sx, sy))
                            }
                            2 -> {
                                // Energy Pendulum
                                val pivot = Offset(w / 2f, 24f)
                                val len = h * 0.68f
                                val thetaMax = (angleDeg / 90f) * 0.85f
                                val theta = thetaMax * cos(phase)
                                val bx = pivot.x + len * sin(theta)
                                val by = pivot.y + len * cos(theta)
                                drawLine(Color.White.copy(alpha = 0.6f), pivot, Offset(bx, by), 3f)
                                drawCircle(Color(0xFFFBBF24), radius = 16f, center = Offset(bx, by))
                            }
                            else -> {
                                // Sound Wave
                                val midY = h / 2f
                                val path = Path()
                                val ampPx = (h * 0.32f) * waveAmp
                                for (x in 0..w.toInt() step 4) {
                                    val nx = x / w
                                    val y = midY + ampPx * sin(nx * waveFreq * 2f * PI.toFloat() - phase * 2f)
                                    if (x == 0) path.moveTo(x.toFloat(), y) else path.lineTo(x.toFloat(), y)
                                }
                                drawPath(path, Color(0xFF34D399), style = Stroke(width = 4f))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    when (experiment) {
                        0 -> {
                            val rad = angleDeg * PI / 180.0
                            val range = (velocity * velocity * sin(2 * rad)) / 9.8
                            val maxH = (velocity * velocity * sin(rad).pow(2)) / (2 * 9.8)
                            Text("प्रारंभिक वेग u = ${velocity.toInt()} m/s  |  कोण θ = ${angleDeg.toInt()}°")
                            Slider(value = velocity, onValueChange = { velocity = it }, valueRange = 10f..45f)
                            Slider(value = angleDeg, onValueChange = { angleDeg = it }, valueRange = 15f..75f)
                            Text(
                                text = String.format(Locale.US, "परास (Range) = %.1f m  |  अधिकतम ऊँचाई = %.1f m", range, maxH),
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        1 -> {
                            Text("3D कक्षा घुमाने के लिए ऊपर स्पर्श कर ड्रैग करें • Drag Canvas to tilt 3D orbit")
                            Text("ग्रह द्रव्यमान (Mass M) = ${String.format(Locale.US, "%.1fx", planetMass)}")
                            Slider(value = planetMass, onValueChange = { planetMass = it }, valueRange = 0.8f..2.2f)
                            Text(
                                "गुरुत्वाकर्षण बल F = G·M·m / r²",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        2 -> {
                            val pe = abs(cos(phase)).let { 1f - it }
                            val ke = 1f - pe
                            Text("झूला कोण • Release Angle: ${angleDeg.toInt()}°")
                            Slider(value = angleDeg, onValueChange = { angleDeg = it }, valueRange = 15f..75f)
                            Text("गतिज ऊर्जा (KE) vs स्थितिज ऊर्जा (PE) संरक्षण:")
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(progress = { ke }, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { pe },
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        else -> {
                            Text("आवृत्ति (Frequency) = ${waveFreq.toInt()} Hz  |  आयाम (Amplitude) = ${String.format(Locale.US, "%.1f", waveAmp)}")
                            Slider(value = waveFreq, onValueChange = { waveFreq = it }, valueRange = 1f..8f)
                            Slider(value = waveAmp, onValueChange = { waveAmp = it }, valueRange = 0.2f..1f)
                            Text(
                                "तरंग वेग v = λ × ν",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class Ion(val symbol: String, val base: String, val charge: Int, val nameHi: String, val nameEn: String)
private data class ReactionDemo(val eq: String, val titleHi: String, val titleEn: String, val effectColor: Color, val descHi: String, val descEn: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChemistryLabPane() {
    val cations = listOf(
        Ion("H⁺", "H", 1, "हाइड्रोजन", "Hydrogen"),
        Ion("Na⁺", "Na", 1, "सोडियम", "Sodium"),
        Ion("Ca²⁺", "Ca", 2, "कैल्सियम", "Calcium"),
        Ion("Al³⁺", "Al", 3, "एल्युमिनियम", "Aluminium")
    )
    val anions = listOf(
        Ion("Cl⁻", "Cl", 1, "क्लोराइड", "Chloride"),
        Ion("OH⁻", "OH", 1, "हाइड्रॉक्साइड", "Hydroxide"),
        Ion("O²⁻", "O", 2, "ऑक्साइड", "Oxide"),
        Ion("SO₄²⁻", "SO₄", 2, "सल्फेट", "Sulphate"),
        Ion("CO₃²⁻", "CO₃", 2, "कार्बोनेट", "Carbonate")
    )

    var selectedCat by remember { mutableIntStateOf(1) }
    var selectedAn by remember { mutableIntStateOf(0) }

    val c = cations[selectedCat]
    val a = anions[selectedAn]
    fun gcd(x: Int, y: Int): Int = if (y == 0) x else gcd(y, x % y)
    val g = gcd(c.charge, a.charge)
    val cSub = a.charge / g
    val aSub = c.charge / g
    fun sub(n: Int) = when (n) { 1 -> ""; 2 -> "₂"; 3 -> "₃"; else -> "$n" }
    val aPart = if (aSub > 1 && (a.base.length > 1 && a.base != "Cl")) "(${a.base})${sub(aSub)}" else "${a.base}${sub(aSub)}"
    val formula = "${c.base}${sub(cSub)}$aPart"

    val reactions = listOf(
        ReactionDemo("Zn + H₂SO₄ → ZnSO₄ + H₂↑", "जस्ता + सल्फ्यूरिक अम्ल", "Zinc + Sulphuric Acid", Color(0xFF93C5FD), "हाइड्रोजन गैस के बुलबुले निकलते हैं।", "Effervescence of Hydrogen gas bubbles!"),
        ReactionDemo("Fe + CuSO₄ → FeSO₄ + Cu↓", "विस्थापन अभिक्रिया", "Displacement Reaction", Color(0xFF34D399), "नीला विलयन हल्का हरा हो जाता है।", "Blue CuSO₄ solution turns pale green FeSO₄."),
        ReactionDemo("BaCl₂ + Na₂SO₄ → BaSO₄↓ + 2NaCl", "अवक्षेपण अभिक्रिया", "Precipitation Reaction", Color(0xFFF8FAFC), "श्वेत BaSO₄ अवक्षेप तली में बैठता है।", "White insoluble BaSO₄ precipitate settles down.")
    )
    var rxIdx by remember { mutableIntStateOf(0) }
    var rxRunning by remember { mutableStateOf(false) }
    var rxTick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(rxRunning, rxIdx) {
        if (rxRunning) {
            rxTick = 0f
            while (rxTick < 1f) {
                delay(40L)
                rxTick = (rxTick + 0.04f).coerceAtMost(1f)
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "स्पर्श रासायनिक सूत्र निर्माता • Formula Builder",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("धनायन (Cation) चुनें:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        cations.forEachIndexed { idx, ion ->
                            FilterChip(
                                selected = selectedCat == idx,
                                onClick = { selectedCat = idx },
                                label = { Text("${ion.symbol} (${ion.nameHi})") }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("ऋणायन (Anion) चुनें:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        anions.forEachIndexed { idx, ion ->
                            FilterChip(
                                selected = selectedAn == idx,
                                onClick = { selectedAn = idx },
                                label = { Text("${ion.symbol} (${ion.nameHi})") }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = formula,
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "${c.nameHi} ${a.nameHi} • ${c.nameEn} ${a.nameEn}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "संयोजकता क्रॉस: ${c.charge} ↔ ${a.charge}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        item {
            val activeRx = reactions[rxIdx]
            ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "सुरक्षित वर्चुअल अभिक्रिया कक्ष • Virtual Reaction Chamber",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        reactions.forEachIndexed { idx, r ->
                            FilterChip(
                                selected = rxIdx == idx,
                                onClick = { rxIdx = idx; rxRunning = false; rxTick = 0f },
                                label = { Text(r.titleHi) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .background(Color(0xFF0F172A), RoundedCornerShape(14.dp))
                    ) {
                        val bx = size.width / 2f
                        val beakerW = 130f
                        val beakerH = 120f
                        val top = size.height - beakerH - 18f
                        // Liquid fill
                        val liqColor = if (rxRunning) activeRx.effectColor.copy(alpha = 0.75f)
                        else Color(0xFF38BDF8).copy(alpha = 0.45f)
                        drawRect(
                            color = liqColor,
                            topLeft = Offset(bx - beakerW / 2f + 6f, top + 40f),
                            size = Size(beakerW - 12f, beakerH - 46f)
                        )
                        // Beaker outline
                        drawRect(
                            color = Color.White.copy(alpha = 0.8f),
                            topLeft = Offset(bx - beakerW / 2f, top),
                            size = Size(beakerW, beakerH),
                            style = Stroke(width = 4f)
                        )
                        if (rxRunning) {
                            for (i in 0..7) {
                                val offsetX = (i - 3.5f) * 14f
                                val offsetY = (top + beakerH - 20f) - ((rxTick * 80f + i * 11f) % 70f)
                                drawCircle(
                                    color = activeRx.effectColor,
                                    radius = 5f,
                                    center = Offset(bx + offsetX, offsetY)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = activeRx.eq,
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "${activeRx.descHi}\n${activeRx.descEn}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { rxRunning = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (rxRunning) "पुनः अभिक्रिया देखें • Replay Reaction" else "अभिक्रिया शुरू करें • Mix Reactants")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BiologyLabPane() {
    var isPlantCell by remember { mutableStateOf(true) }
    var rotX by remember { mutableFloatStateOf(0.3f) }
    var rotY by remember { mutableFloatStateOf(0.4f) }
    var selectedOrganelle by remember { mutableIntStateOf(0) }
    var zoomLevel by remember { mutableIntStateOf(400) }
    var focusSharpness by remember { mutableFloatStateOf(0.85f) }

    val organelles = listOf(
        "केंद्रक (Nucleus)" to "कोशिका का नियंत्रण केंद्र, इसमें आनुवंशिक पदार्थ DNA होता है। • Control centre containing DNA.",
        "माइटोकॉन्ड्रिया (Mitochondria)" to "श्वसन द्वारा ATP ऊर्जा निर्माण (ऊर्जा घर)। • Powerhouse synthesizing ATP.",
        "हरितलवक (Chloroplast)" to "केवल पादप कोशिका में प्रकाश संश्लेषण करता है। • Photosynthesis in plant cells.",
        "रिक्तिका (Vacuole)" to "पादप कोशिका में 50–90% भाग घेरकर जल व पोषक संचय करती है। • Stores water & cell sap."
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "3D कोशिका अन्वेषक • 3D Cell Explorer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = isPlantCell, onClick = { isPlantCell = true }, label = { Text("पादप") })
                            FilterChip(selected = !isPlantCell, onClick = { isPlantCell = false }, label = { Text("जंतु") })
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(Color(0xFF062C22), RoundedCornerShape(14.dp))
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    rotY += dragAmount.x * 0.01f
                                    rotX += dragAmount.y * 0.01f
                                }
                            }
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val rx = 120f
                        val ry = 85f
                        if (isPlantCell) {
                            drawRoundRect(
                                color = Color(0xFF34D399),
                                topLeft = Offset(cx - rx - 10f, cy - ry - 10f),
                                size = Size((rx + 10f) * 2f, (ry + 10f) * 2f),
                                style = Stroke(width = 6f)
                            )
                        } else {
                            drawOval(
                                color = Color(0xFF60A5FA),
                                topLeft = Offset(cx - rx, cy - ry),
                                size = Size(rx * 2f, ry * 2f),
                                style = Stroke(width = 5f)
                            )
                        }

                        // Projected 3D organelles rotating with rotX, rotY
                        val nucX = cx + 25f * cos(rotY)
                        val nucY = cy + 15f * sin(rotX)
                        drawCircle(Color(0xFFA78BFA), radius = 26f, center = Offset(nucX, nucY))

                        val mitoX = cx - 65f * cos(rotY + 0.8f)
                        val mitoY = cy + 35f * sin(rotX + 0.8f)
                        drawOval(Color(0xFFFBBF24), topLeft = Offset(mitoX - 18f, mitoY - 9f), size = Size(36f, 18f))

                        if (isPlantCell) {
                            val chlX = cx + 65f * cos(rotY + 1.5f)
                            val chlY = cy - 35f * sin(rotX + 1.5f)
                            drawOval(Color(0xFF10B981), topLeft = Offset(chlX - 16f, chlY - 9f), size = Size(32f, 18f))
                            drawOval(
                                Color(0xFF38BDF8).copy(alpha = 0.35f),
                                topLeft = Offset(cx - 50f, cy - 30f),
                                size = Size(65f, 55f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("3D घुमाने के लिए स्पर्श कर ड्रैग करें • Tap organelle below:")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        organelles.forEachIndexed { idx, pair ->
                            FilterChip(
                                selected = selectedOrganelle == idx,
                                onClick = { selectedOrganelle = idx },
                                label = { Text(pair.first.substringBefore(" (")) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(organelles[selectedOrganelle].first, fontWeight = FontWeight.Bold)
                            Text(organelles[selectedOrganelle].second, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item {
            ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "सूक्ष्मदर्शी स्लाइड सिम्युलेटर • Microscope (40x–1000x)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(40, 100, 400, 1000).forEach { z ->
                            FilterChip(selected = zoomLevel == z, onClick = { zoomLevel = z }, label = { Text("${z}x") })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .background(Color(0xFF0F172A), RoundedCornerShape(14.dp))
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val viewRadius = (size.minDimension / 2f) - 10f
                        drawCircle(Color(0xFF1E293B), radius = viewRadius, center = Offset(cx, cy))
                        val scale = when (zoomLevel) {
                            40 -> 0.55f; 100 -> 0.85f; 400 -> 1.2f; else -> 1.55f
                        }
                        val cellW = 55f * scale
                        val cellH = 32f * scale
                        val alpha = focusSharpness.coerceIn(0.25f, 1f)
                        for (row in -1..1) {
                            for (col in -1..1) {
                                val x = cx + col * cellW - cellW / 2f
                                val y = cy + row * cellH - cellH / 2f
                                drawRect(
                                    color = Color(0xFF34D399).copy(alpha = alpha),
                                    topLeft = Offset(x, y),
                                    size = Size(cellW - 4f, cellH - 4f),
                                    style = Stroke(width = (1f - focusSharpness) * 8f + 2f)
                                )
                                drawCircle(
                                    color = Color(0xFFFBBF24).copy(alpha = alpha),
                                    radius = 5f * scale,
                                    center = Offset(x + cellW / 2f, y + cellH / 2f)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("फ़ोकस समायोजन • Focus Sharpness: ${(focusSharpness * 100).toInt()}%")
                    Slider(value = focusSharpness, onValueChange = { focusSharpness = it }, valueRange = 0.2f..1f)
                }
            }
        }
    }
}
