package com.example.dsy1105_004v2026.util

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

sealed interface ImageResult {
    data class Saved(val path: String) : ImageResult
    data class Rejected(val reason: String) : ImageResult
}

object ImageStorage {
    private const val MAX_INPUT_BYTES = 10L * 1024 * 1024
    private const val MAX_SIDE = 1280
    private const val JPEG_QUALITY = 80
    private val allowedTypes = setOf("image/jpeg", "image/png", "image/webp")

    private fun respaldosDir(context: Context): File =
        File(context.filesDir, "respaldos").apply { mkdirs() }

    fun createCameraTempUri(context: Context): Uri {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File.createTempFile("foto_", ".jpg", dir)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun saveRespaldo(context: Context, source: Uri): ImageResult {
        val resolver = context.contentResolver
        val mime = resolver.getType(source)
        if (mime == null || mime !in allowedTypes) {
            return ImageResult.Rejected("Formato no permitido. Usa imágenes JPG, PNG o WEBP")
        }
        val size = try {
            resolver.openAssetFileDescriptor(source, "r")?.use { it.length } ?: -1L
        } catch (e: Exception) {
            -1L
        }
        if (size > MAX_INPUT_BYTES) {
            return ImageResult.Rejected("La imagen supera el máximo de 10 MB")
        }

        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return ImageResult.Rejected("No se pudo leer la imagen")
            }
            var sample = 1
            while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2

            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = resolver.openInputStream(source)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return ImageResult.Rejected("No se pudo leer la imagen")
            val rotation = readRotation(resolver, source)
            val bitmap = if (rotation != 0f) {
                val matrix = Matrix().apply { postRotate(rotation) }
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            } else {
                decoded
            }

            val file = File(respaldosDir(context), "respaldo_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
            ImageResult.Saved(file.absolutePath)
        } catch (e: Exception) {
            ImageResult.Rejected("No se pudo procesar la imagen")
        } catch (e: OutOfMemoryError) {
            ImageResult.Rejected("La imagen es demasiado grande para procesarla")
        } finally {
            clearCameraCache(context)
        }
    }

    private fun readRotation(resolver: ContentResolver, uri: Uri): Float = try {
        resolver.openInputStream(uri)?.use { stream ->
            val orientation = ExifInterface(stream)
                .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
    } catch (e: Exception) {
        0f
    }

    fun deleteFile(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching { File(path).delete() }
    }

    private fun clearCameraCache(context: Context) {
        File(context.cacheDir, "camera").listFiles()?.forEach { runCatching { it.delete() } }
    }


    fun createFakeVoucher(context: Context, code: String, amount: Long): String {
        val bitmap = Bitmap.createBitmap(600, 800, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#FAF6EE"))

        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#98222E")
            textSize = 44f
            isFakeBoldText = true
        }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 32f
        }
        val small = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            textSize = 26f
        }
        canvas.drawText("COMPROBANTE FICTICIO", 40f, 100f, title)
        canvas.drawText("Cód. autorización:", 40f, 230f, body)
        canvas.drawText(code, 40f, 280f, title)
        canvas.drawText("Monto: " + DateUtils.formatClp(amount), 40f, 370f, body)
        canvas.drawText("Cliente: ficticio", 40f, 430f, body)
        canvas.drawText("Documento de prueba académica", 40f, 700f, small)
        canvas.drawText("No contiene datos reales", 40f, 740f, small)

        val file = File(respaldosDir(context), "demo_${code}_${System.nanoTime()}.jpg")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        return file.absolutePath
    }
}
