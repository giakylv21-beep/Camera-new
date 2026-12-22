package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Generates and caches tileable procedural textures for authentic camera body materials:
 * - Matte stippled graphite body (Portrait shell)
 * - Pebble-grain black leatherette (Portrait grip & Landscape Classic M body)
 * - Brushed silver aluminum (Landscape Classic M top plate)
 */
object CameraBodyTextures {

    @Volatile
    private var cachedMatte: ImageBitmap? = null

    @Volatile
    private var cachedLeather: ImageBitmap? = null

    @Volatile
    private var cachedBrushedSilver: ImageBitmap? = null

    fun matteGraphite(): ImageBitmap {
        cachedMatte?.let { return it }
        val size = 192
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(size * size)
        val rng = Random(4201)

        for (y in 0 until size) {
            for (x in 0 until size) {
                // Fine stippled anodized powder-coat look
                val base = 31
                val coarse = ((x * 13 + y * 29) xor (x * 7)) % 5 - 2
                val speckle = rng.nextInt(-10, 11)
                val v = (base + coarse + speckle).coerceIn(14, 54)
                pixels[y * size + x] = Color.rgb(v, v + 1, v)
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp.asImageBitmap().also { cachedMatte = it }
    }

    fun pebbleLeather(): ImageBitmap {
        cachedLeather?.let { return it }
        val size = 192
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(size * size)
        val rng = Random(9077)

        // Tileable Voronoi feature points for organic leatherette pebbles
        val cellCount = 14
        val cellSize = size.toFloat() / cellCount
        val ptsX = FloatArray(cellCount * cellCount)
        val ptsY = FloatArray(cellCount * cellCount)
        val cellTone = FloatArray(cellCount * cellCount)

        for (cy in 0 until cellCount) {
            for (cx in 0 until cellCount) {
                val idx = cy * cellCount + cx
                ptsX[idx] = (cx + 0.16f + rng.nextFloat() * 0.68f) * cellSize
                ptsY[idx] = (cy + 0.16f + rng.nextFloat() * 0.68f) * cellSize
                cellTone[idx] = 0.85f + rng.nextFloat() * 0.30f
            }
        }

        val halfSize = size * 0.5f
        for (y in 0 until size) {
            val baseCy = (y / cellSize).toInt().coerceIn(0, cellCount - 1)
            for (x in 0 until size) {
                val baseCx = (x / cellSize).toInt().coerceIn(0, cellCount - 1)
                var d1 = Float.MAX_VALUE
                var d2 = Float.MAX_VALUE
                var bestDx = 0f
                var bestDy = 0f
                var bestTone = 1f

                for (oy in -1..1) {
                    val ncy = (baseCy + oy + cellCount) % cellCount
                    for (ox in -1..1) {
                        val ncx = (baseCx + ox + cellCount) % cellCount
                        val idx = ncy * cellCount + ncx
                        var dx = x - ptsX[idx]
                        var dy = y - ptsY[idx]
                        if (dx > halfSize) dx -= size else if (dx < -halfSize) dx += size
                        if (dy > halfSize) dy -= size else if (dy < -halfSize) dy += size
                        val dist = sqrt(dx * dx + dy * dy)
                        if (dist < d1) {
                            d2 = d1
                            d1 = dist
                            bestDx = dx
                            bestDy = dy
                            bestTone = cellTone[idx]
                        } else if (dist < d2) {
                            d2 = dist
                        }
                    }
                }

                // Ridge valley height from Voronoi edge distance
                val edge = (d2 - d1).coerceIn(0f, cellSize * 0.7f) / (cellSize * 0.7f)
                // Fake top-left directional bevel lighting on each leather pebble
                val nx = (bestDx / (cellSize * 0.6f)).coerceIn(-1f, 1f)
                val ny = (bestDy / (cellSize * 0.6f)).coerceIn(-1f, 1f)
                val light = ((-nx * 0.48f - ny * 0.72f) + 0.35f).coerceIn(0f, 1.25f)

                val micro = rng.nextInt(-3, 4)
                val crevice = (edge * edge).coerceIn(0f, 1f)
                val lum = (7f + crevice * (14f + light * 29f) * bestTone + micro).toInt().coerceIn(5, 68)
                pixels[y * size + x] = Color.rgb(lum, lum, (lum + 1).coerceAtMost(70))
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp.asImageBitmap().also { cachedLeather = it }
    }

    fun brushedSilver(): ImageBitmap {
        cachedBrushedSilver?.let { return it }
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(212, 214, 218))

        val rng = Random(31415)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Subtle horizontal anisotropic brushing streaks
        for (i in 0 until 750) {
            val y = rng.nextFloat() * size
            val shade = rng.nextInt(175, 248)
            val alpha = rng.nextInt(18, 56)
            paint.color = Color.argb(alpha, shade, shade, (shade + 2).coerceAtMost(255))
            paint.strokeWidth = if (rng.nextFloat() > 0.85f) 1.5f else 0.8f
            val x1 = rng.nextFloat() * size
            val len = 32f + rng.nextFloat() * 140f
            canvas.drawLine(x1, y, x1 + len, y, paint)
            if (x1 + len > size) {
                canvas.drawLine(0f, y, (x1 + len) - size, y, paint)
            }
        }

        // Tiny authentic brushed patina micro-scratches
        for (i in 0 until 36) {
            val sx = rng.nextFloat() * size
            val sy = rng.nextFloat() * size
            val angleLen = 8f + rng.nextFloat() * 24f
            val dy = (rng.nextFloat() - 0.5f) * 14f
            paint.color = Color.argb(rng.nextInt(20, 44), 255, 255, 255)
            paint.strokeWidth = 0.7f
            canvas.drawLine(sx, sy, sx + angleLen, sy + dy, paint)
        }

        // Slight tonal variation across vertical axis
        val pixels = IntArray(size * size)
        bmp.getPixels(pixels, 0, size, 0, 0, size, size)
        for (y in 0 until size) {
            val wave = (abs(((y * 2) % 32) - 16) - 8) / 3
            for (x in 0 until size) {
                val c = pixels[y * size + x]
                val r = (Color.red(c) + wave).coerceIn(155, 250)
                val g = (Color.green(c) + wave).coerceIn(155, 250)
                val b = (Color.blue(c) + wave + 1).coerceIn(156, 252)
                pixels[y * size + x] = Color.rgb(r, g, b)
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp.asImageBitmap().also { cachedBrushedSilver = it }
    }
}

@Composable
fun rememberMatteGraphiteTexture(): ImageBitmap = remember { CameraBodyTextures.matteGraphite() }

@Composable
fun rememberPebbleLeatherTexture(): ImageBitmap = remember { CameraBodyTextures.pebbleLeather() }

@Composable
fun rememberBrushedSilverTexture(): ImageBitmap = remember { CameraBodyTextures.brushedSilver() }
