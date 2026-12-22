package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.CompositionSketchStyle

/**
 * Renders atmospheric, minimalist editorial composition illustrations directly on Canvas
 * so each inspiration card visually demonstrates its exact framing rule, perspective, and zoom.
 */
@Composable
fun CompositionSketchArtwork(
    style: CompositionSketchStyle,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (style) {
            CompositionSketchStyle.SYMMETRY_REFLECTION -> {
                // Dusk sky + mirror water reflection + centered pagoda/tower silhouette
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1A2836), Color(0xFF475C6C), Color(0xFFD69F7E), Color(0xFF283747), Color(0xFF0E1721))
                    )
                )
                // Horizon shimmer
                drawLine(Color(0xFFF6D8AE).copy(alpha = 0.7f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 2f)
                // Centered architectural silhouette + mirrored reflection
                val tower = Path().apply {
                    moveTo(w * 0.44f, h * 0.5f)
                    lineTo(w * 0.46f, h * 0.25f)
                    lineTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.54f, h * 0.25f)
                    lineTo(w * 0.56f, h * 0.5f)
                    close()
                }
                val mirror = Path().apply {
                    moveTo(w * 0.44f, h * 0.5f)
                    lineTo(w * 0.46f, h * 0.75f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.54f, h * 0.75f)
                    lineTo(w * 0.56f, h * 0.5f)
                    close()
                }
                drawPath(tower, Color(0xFF14181E))
                drawPath(mirror, Color(0xFF14181E).copy(alpha = 0.55f))
                // Water ripples
                for (i in 1..6) {
                    val ry = h * (0.55f + i * 0.06f)
                    drawLine(Color.White.copy(alpha = 0.12f), Offset(w * 0.22f, ry), Offset(w * 0.78f, ry), 1.5f)
                }
            }

            CompositionSketchStyle.GOLDEN_TRIANGLE_STAIRS -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF2B241E), Color(0xFF5D4C3E), Color(0xFFE0B483)),
                        start = Offset(0f, h),
                        end = Offset(w, 0f)
                    )
                )
                // Diagonal sweeping staircase steps
                val steps = Path().apply {
                    moveTo(0f, h)
                    for (i in 0..7) {
                        val sx = w * (i / 8f)
                        val sy = h * (1f - i / 8f)
                        lineTo(sx, sy)
                        lineTo(sx + w / 8f, sy)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(steps, Color(0xFF1A1614))
                // Diagonal handrail highlight
                drawLine(Color(0xFFF3D5A5), Offset(0f, h * 0.86f), Offset(w, h * 0.05f), 4f)
                // Tiny human silhouette on golden intersection
                drawCircle(Color(0xFFF5EFE6), radius = h * 0.045f, center = Offset(w * 0.34f, h * 0.54f))
                drawLine(Color(0xFFF5EFE6), Offset(w * 0.34f, h * 0.58f), Offset(w * 0.34f, h * 0.67f), 6f)
            }

            CompositionSketchStyle.DIAGONAL_SHADOWS -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFD8D0C5), Color(0xFF9C958B)),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                )
                // Bold afternoon diagonal shadow bars
                for (i in -1..4) {
                    val x0 = w * (i * 0.25f)
                    val bar = Path().apply {
                        moveTo(x0, h)
                        lineTo(x0 + w * 0.14f, h)
                        lineTo(x0 + w * 0.52f, 0f)
                        lineTo(x0 + w * 0.38f, 0f)
                        close()
                    }
                    drawPath(bar, Color(0xFF232224).copy(alpha = 0.82f))
                }
                // Warm accent subject walking across light beam
                drawCircle(Color(0xFFD9643A), radius = h * 0.045f, center = Offset(w * 0.56f, h * 0.52f))
                drawLine(Color(0xFF141313), Offset(w * 0.56f, h * 0.56f), Offset(w * 0.56f, h * 0.72f), 8f)
            }

            CompositionSketchStyle.CENTER_PORTRAIT_WINDOW -> {
                drawRect(Color(0xFF1C1D20))
                // Tall glowing window centered behind subject
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFECE6DC), Color(0xFFB7C4CD), Color(0xFF5D6B75))
                    ),
                    topLeft = Offset(w * 0.28f, h * 0.10f),
                    size = Size(w * 0.44f, h * 0.78f)
                )
                // Window mullions
                drawLine(Color(0xFF232428), Offset(w * 0.50f, h * 0.10f), Offset(w * 0.50f, h * 0.88f), 4f)
                drawLine(Color(0xFF232428), Offset(w * 0.28f, h * 0.49f), Offset(w * 0.72f, h * 0.49f), 4f)
                // Centered portrait silhouette
                drawCircle(Color(0xFF111112), radius = h * 0.10f, center = Offset(w * 0.50f, h * 0.39f))
                val shoulders = Path().apply {
                    moveTo(w * 0.33f, h)
                    quadraticTo(w * 0.35f, h * 0.52f, w * 0.50f, h * 0.52f)
                    quadraticTo(w * 0.65f, h * 0.52f, w * 0.67f, h)
                    close()
                }
                drawPath(shoulders, Color(0xFF111112))
            }

            CompositionSketchStyle.MINIMAL_HORIZON -> {
                // Clean sea/sky negative space minimalism
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFCED8DE), Color(0xFFEDEBE6), Color(0xFFD5E1E5))
                    )
                )
                drawRect(
                    color = Color(0xFF6F8A96),
                    topLeft = Offset(0f, h * 0.72f),
                    size = Size(w, h * 0.28f)
                )
                // Tiny lone sun / marker at lower-third intersection
                drawCircle(Color(0xFFE07A5F), radius = h * 0.055f, center = Offset(w * 0.67f, h * 0.34f))
                // Distant lone buoy/boat
                drawRect(Color(0xFF2B3A42), Offset(w * 0.31f, h * 0.68f), Size(w * 0.06f, h * 0.04f))
            }

            CompositionSketchStyle.ULTRAWIDE_ARCHITECTURE -> {
                // Looking straight up 0.5x/0.6x converging skyscrapers
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF7CA7C9), Color(0xFF2C4256), Color(0xFF121B24)),
                        center = Offset(w * 0.5f, h * 0.48f),
                        radius = w * 0.7f
                    )
                )
                val bLeft = Path().apply {
                    moveTo(0f, 0f); lineTo(w * 0.42f, h * 0.44f); lineTo(0f, h * 0.85f); close()
                }
                val bRight = Path().apply {
                    moveTo(w, 0f); lineTo(w * 0.58f, h * 0.44f); lineTo(w, h * 0.85f); close()
                }
                val bBottom = Path().apply {
                    moveTo(w * 0.14f, h); lineTo(w * 0.5f, h * 0.55f); lineTo(w * 0.86f, h); close()
                }
                drawPath(bLeft, Color(0xFF1A222A))
                drawPath(bRight, Color(0xFF121820))
                drawPath(bBottom, Color(0xFF242D37))
                // Perspective lines
                listOf(0.2f, 0.4f, 0.6f, 0.8f).forEach { f ->
                    drawLine(Color.White.copy(alpha = 0.25f), Offset(0f, h * f), Offset(w * 0.42f, h * 0.44f), 1.5f)
                    drawLine(Color.White.copy(alpha = 0.25f), Offset(w, h * f), Offset(w * 0.58f, h * 0.44f), 1.5f)
                }
            }

            CompositionSketchStyle.FLATLAY_COFFEE -> {
                drawRect(Color(0xFF3E3128))
                // Wooden table planks
                for (i in 1..4) {
                    drawLine(Color(0xFF29201A), Offset(0f, h * i / 5f), Offset(w, h * i / 5f), 2f)
                }
                // Ceramic plate & cup at golden ratio
                drawCircle(Color(0xFFEDE8DF), radius = h * 0.22f, center = Offset(w * 0.38f, h * 0.46f))
                drawCircle(Color(0xFF6B4423), radius = h * 0.15f, center = Offset(w * 0.38f, h * 0.46f))
                drawCircle(Color(0xFFE5D1B8).copy(alpha = 0.7f), radius = h * 0.08f, center = Offset(w * 0.36f, h * 0.44f))
                // Notebook / napkin diagonal accent
                drawRect(
                    color = Color(0xFFD6CEC2),
                    topLeft = Offset(w * 0.64f, h * 0.18f),
                    size = Size(w * 0.24f, h * 0.56f)
                )
                drawLine(Color(0xFF8C7F70), Offset(w * 0.68f, h * 0.30f), Offset(w * 0.84f, h * 0.30f), 3f)
                drawLine(Color(0xFF8C7F70), Offset(w * 0.68f, h * 0.39f), Offset(w * 0.82f, h * 0.39f), 3f)
            }

            CompositionSketchStyle.NIGHT_STREET_LINES -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A1424), Color(0xFF182B47), Color(0xFF241B29))
                    )
                )
                // Converging tram / road lines
                drawLine(Color(0xFFF3B562), Offset(w * 0.15f, h), Offset(w * 0.48f, h * 0.42f), 3.5f)
                drawLine(Color(0xFFF3B562), Offset(w * 0.85f, h), Offset(w * 0.52f, h * 0.42f), 3.5f)
                drawLine(Color(0xFF6FA8DC), Offset(0f, h * 0.82f), Offset(w * 0.46f, h * 0.42f), 2.5f)
                drawLine(Color(0xFF6FA8DC), Offset(w, h * 0.82f), Offset(w * 0.54f, h * 0.42f), 2.5f)
                // Soft bokeh street lights
                listOf(
                    Triple(0.32f, 0.32f, 10f), Triple(0.68f, 0.32f, 10f),
                    Triple(0.41f, 0.38f, 6f), Triple(0.59f, 0.38f, 6f),
                    Triple(0.50f, 0.42f, 8f)
                ).forEach { (px, py, rad) ->
                    drawCircle(Color(0xFFFFD166).copy(alpha = 0.78f), radius = rad, center = Offset(w * px, h * py))
                }
            }

            CompositionSketchStyle.LAYERED_MOUNTAINS -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFF4C095), Color(0xFFDC8566), Color(0xFF6C5B7B))
                    )
                )
                val layer1 = Path().apply {
                    moveTo(0f, h * 0.58f); quadraticTo(w * 0.3f, h * 0.35f, w * 0.65f, h * 0.52f)
                    quadraticTo(w * 0.85f, h * 0.44f, w, h * 0.56f); lineTo(w, h); lineTo(0f, h); close()
                }
                val layer2 = Path().apply {
                    moveTo(0f, h * 0.68f); quadraticTo(w * 0.28f, h * 0.56f, w * 0.55f, h * 0.66f)
                    quadraticTo(w * 0.82f, h * 0.52f, w, h * 0.68f); lineTo(w, h); lineTo(0f, h); close()
                }
                val layer3 = Path().apply {
                    moveTo(0f, h * 0.80f); quadraticTo(w * 0.35f, h * 0.68f, w * 0.72f, h * 0.80f)
                    lineTo(w, h * 0.74f); lineTo(w, h); lineTo(0f, h); close()
                }
                drawPath(layer1, Color(0xFF564B63))
                drawPath(layer2, Color(0xFF332E40))
                drawPath(layer3, Color(0xFF1A1822))
                drawCircle(Color(0xFFFFF1D0), radius = h * 0.08f, center = Offset(w * 0.68f, h * 0.28f))
            }

            CompositionSketchStyle.SILHOUETTE_ARCH -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFF3C68F), Color(0xFFD17A47), Color(0xFF4A2E2B))
                    )
                )
                // Dark enclosing arch framing the golden bright core
                val arch = Path().apply {
                    moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h); lineTo(0f, h); close()
                    moveTo(w * 0.24f, h)
                    lineTo(w * 0.24f, h * 0.45f)
                    cubicTo(w * 0.24f, h * 0.14f, w * 0.76f, h * 0.14f, w * 0.76f, h * 0.45f)
                    lineTo(w * 0.76f, h)
                    close()
                }
                arch.fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
                drawPath(arch, Color(0xFF171312))
                // Arch inner rim
                drawArc(
                    color = Color(0xFFE7BA7B).copy(alpha = 0.45f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.24f, h * 0.19f),
                    size = Size(w * 0.52f, h * 0.52f),
                    style = Stroke(width = 3f)
                )
                // Lone silhouette inside arch
                drawCircle(Color(0xFF1D1512), radius = h * 0.045f, center = Offset(w * 0.50f, h * 0.62f))
                drawLine(Color(0xFF1D1512), Offset(w * 0.50f, h * 0.66f), Offset(w * 0.50f, h * 0.88f), 9f)
            }
        }
    }
}
