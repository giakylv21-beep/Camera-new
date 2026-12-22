package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.media.ExifInterface
import com.example.model.AspectRatioPreset
import com.example.model.FilmStock
import com.example.model.FocalLengthPreset
import com.example.model.WhiteBalancePreset
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

object ImageProcessingUtils {

    fun decodeAndTransformCapturedBytes(
        jpegBytes: ByteArray,
        focalLength: FocalLengthPreset,
        aspectRatio: AspectRatioPreset,
        filmStock: FilmStock,
        whiteBalance: WhiteBalancePreset = WhiteBalancePreset.AUTO,
        applyDateStamp: Boolean,
        isFrontCamera: Boolean
    ): Bitmap {
        val rawBitmap = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size)
            ?: error("Không thể giải mã ảnh vừa chụp.")

        val exifRotation = runCatching {
            jpegBytes.inputStream().use { stream ->
                when (ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            }
        }.getOrDefault(0f)

        val matrix = Matrix().apply {
            if (exifRotation != 0f) postRotate(exifRotation)
            if (isFrontCamera) postScale(-1f, 1f)
        }
        val oriented = if (exifRotation != 0f || isFrontCamera) {
            Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
                .also { if (it !== rawBitmap) rawBitmap.recycle() }
        } else {
            rawBitmap
        }

        // Hardware zoom is already applied by CameraX setZoomRatio — crop only for aspect ratio
        var targetW = oriented.width.coerceAtLeast(1)
        var targetH = oriented.height.coerceAtLeast(1)

        val isLandscape = targetW > targetH
        when (aspectRatio) {
            AspectRatioPreset.RATIO_1_1 -> {
                val side = min(targetW, targetH)
                targetW = side
                targetH = side
            }
            AspectRatioPreset.RATIO_3_4 -> {
                val desiredAspect = if (isLandscape) 4f / 3f else 3f / 4f
                val curAspect = targetW.toFloat() / targetH.toFloat()
                if (curAspect > desiredAspect) {
                    targetW = (targetH * desiredAspect).roundToInt().coerceAtLeast(1)
                } else {
                    targetH = (targetW / desiredAspect).roundToInt().coerceAtLeast(1)
                }
            }
            AspectRatioPreset.RATIO_16_9 -> {
                val desiredAspect = if (isLandscape) 16f / 9f else 9f / 16f
                val curAspect = targetW.toFloat() / targetH.toFloat()
                if (curAspect > desiredAspect) {
                    targetW = (targetH * desiredAspect).roundToInt().coerceAtLeast(1)
                } else {
                    targetH = (targetW / desiredAspect).roundToInt().coerceAtLeast(1)
                }
            }
            AspectRatioPreset.RATIO_FULL -> Unit
        }

        val left = ((oriented.width - targetW) / 2).coerceAtLeast(0)
        val top = ((oriented.height - targetH) / 2).coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(oriented, left, top, targetW, targetH)
        if (cropped !== oriented) oriented.recycle()

        // Scale down to max 1600px on long side for snappy storage + AI upload (<20MB)
        val scaled = downscaleBitmap(cropped, maxLongSide = 1600)
        if (scaled !== cropped) cropped.recycle()

        val output = Bitmap.createBitmap(scaled.width, scaled.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        // Pure RAW output: no film or white-balance color filters applied
        canvas.drawBitmap(scaled, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG))
        scaled.recycle()

        if (applyDateStamp) {
            drawRetroDateStamp(canvas, output.width, output.height)
        }
        return output
    }

    private fun drawRetroDateStamp(canvas: Canvas, width: Int, height: Int) {
        val dateText = SimpleDateFormat("''yy MM dd", Locale.US).format(Date())
        val textSizePx = (min(width, height) * 0.036f).coerceIn(24f, 64f)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(125, 255, 110, 20)
            textSize = textSizePx
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 138, 42)
            textSize = textSizePx
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val textWidth = stampPaint.measureText(dateText)
        val x = width - textWidth - (width * 0.045f)
        val y = height - (height * 0.045f)
        canvas.drawText(dateText, x + 2f, y + 2f, glowPaint)
        canvas.drawText(dateText, x, y, stampPaint)
    }

    fun downscaleBitmap(bitmap: Bitmap, maxLongSide: Int = 1024): Bitmap {
        val longSide = maxOf(bitmap.width, bitmap.height)
        if (longSide <= maxLongSide) return bitmap
        val ratio = maxLongSide.toFloat() / longSide.toFloat()
        val w = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    fun saveBitmapToAppStorage(context: Context, bitmap: Bitmap, prefix: String = "frame"): String {
        val dir = File(context.filesDir, "film_rolls").apply { mkdirs() }
        val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        return file.absolutePath
    }

    fun loadBitmapForAi(path: String, maxLongSide: Int = 1024): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        val longSide = maxOf(bounds.outWidth, bounds.outHeight)
        var sampleSize = 1
        while (longSide / sampleSize > maxLongSide * 2) {
            sampleSize *= 2
        }
        val decoded = BitmapFactory.decodeFile(
            path,
            BitmapFactory.Options().apply { inSampleSize = sampleSize }
        ) ?: return null
        val scaled = downscaleBitmap(decoded, maxLongSide)
        if (scaled !== decoded) decoded.recycle()
        return scaled
    }

    fun loadBitmapFromUri(context: Context, uri: Uri, maxLongSide: Int = 1400): Bitmap? {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val raw = BitmapFactory.decodeStream(stream) ?: return null
                val scaled = downscaleBitmap(raw, maxLongSide)
                if (scaled !== raw) raw.recycle()
                scaled
            }
        }.getOrNull()
    }

    fun exportToGalleryMediaStore(context: Context, sourceFilePath: String): Boolean {
        val file = File(sourceFilePath)
        if (!file.exists()) return false
        val resolver = context.contentResolver
        val fileName = "50mm_${file.nameWithoutExtension}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/50mm")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        return runCatching {
            resolver.openOutputStream(uri)?.use { out ->
                file.inputStream().use { input -> input.copyTo(out) }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        }.getOrDefault(false)
    }
}
