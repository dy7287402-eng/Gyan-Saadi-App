package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ScholarlyCard
import com.example.ui.theme.MonoFontFamily
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.tan

@Composable
fun LinesAndAnglesLabPane() {
    var isParallel by remember { mutableStateOf(true) }
    var transversalAngle by remember { mutableFloatStateOf(65f) } // acute/obtuse angle at line m

    val angleTop = transversalAngle.roundToInt() // ∠2 / ∠4
    val angleTopSupp = 180 - angleTop             // ∠1 / ∠3
    val tiltOffset = if (isParallel) 0 else 15
    val angleBottom = (angleTop + tiltOffset).coerceIn(25, 155)
    val angleBottomSupp = 180 - angleBottom
    val coInteriorSum = angleTopSupp + angleBottom // ∠3 + ∠6

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "रेखाएँ और कोण प्रयोगशाला • Parallel Lines & Transversal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = isParallel,
                            onClick = { isParallel = true },
                            label = { Text("समान्तर (m ∥ n)") },
                            modifier = Modifier.testTag("angles_parallel_chip")
                        )
                        FilterChip(
                            selected = !isParallel,
                            onClick = { isParallel = false },
                            label = { Text("असमान्तर (m ∦ n)") },
                            modifier = Modifier.testTag("angles_nonparallel_chip")
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(Color(0xFF0F172A), RoundedCornerShape(14.dp))
                    ) {
                        val w = size.width
                        val h = size.height
                        val y1 = h * 0.34f
                        val y2 = h * 0.68f
                        val skewDy = if (isParallel) 0f else h * 0.12f

                        // Line m
                        drawLine(Color(0xFF60A5FA), Offset(w * 0.1f, y1), Offset(w * 0.9f, y1), strokeWidth = 5f)
                        // Line n (parallel or tilted)
                        drawLine(
                            color = if (isParallel) Color(0xFF34D399) else Color(0xFFF87171),
                            start = Offset(w * 0.1f, y2 - skewDy),
                            end = Offset(w * 0.9f, y2 + skewDy),
                            strokeWidth = 5f
                        )

                        // Transversal p passing through center
                        val rad = (transversalAngle * PI / 180.0).toFloat()
                        val dx = (h * 0.45f) / tan(rad).coerceAtLeast(0.25f)
                        val cx = w * 0.5f
                        val cy = h * 0.51f
                        drawLine(
                            color = Color(0xFFFBBF24),
                            start = Offset(cx - dx, cy + h * 0.45f),
                            end = Offset(cx + dx, cy - h * 0.45f),
                            strokeWidth = 5f
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("तिर्यक कोण θ = $angleTop° • Transversal Angle θ")
                    Slider(
                        value = transversalAngle,
                        onValueChange = { transversalAngle = it },
                        valueRange = 35f..145f
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "रेखा m पर कोण: ∠1 = ∠3 = $angleTopSupp°,  ∠2 = ∠4 = $angleTop°",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily)
                            )
                            Text(
                                text = "रेखा n पर कोण: ∠5 = ∠7 = $angleBottomSupp°,  ∠6 = ∠8 = $angleBottom°",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily)
                            )
                            Text(
                                text = "एक ही पार्श्व के अन्तःकोण (∠3 + ∠6) = $angleTopSupp° + $angleBottom° = $coInteriorSum°",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                                color = if (coInteriorSum == 180) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isParallel) {
                                    "सत्यापित: संगत व एकांतर अन्तःकोण बराबर हैं और अन्तःकोणों का योग = 180° ⇒ m ∥ n"
                                } else {
                                    "असमान्तर: अन्तःकोणों का योग $coInteriorSum° ≠ 180°, अतः m ∦ n (अभ्यास 8.2 प्र. 5)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
