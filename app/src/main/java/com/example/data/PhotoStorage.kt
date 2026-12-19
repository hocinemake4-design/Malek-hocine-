package com.example.data

import android.content.Context
import android.net.Uri
import com.example.R
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PhotoStorage {
    private const val PHOTOS_DIR = "couple_photos"
    private const val RES_PREFIX = "res://"

    suspend fun copyPickedPhotoToInternalStorage(
        context: Context,
        sourceUri: Uri
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.applicationContext.filesDir, PHOTOS_DIR)
            if (!dir.exists()) dir.mkdirs()

            val targetFile = File(dir, "memory_${UUID.randomUUID()}.jpg")
            val input = context.applicationContext.contentResolver.openInputStream(sourceUri)
                ?: return@withContext Result.failure(IllegalStateException("Impossible d’ouvrir cette photo"))

            input.use { stream ->
                targetFile.outputStream().use { out ->
                    stream.copyTo(out)
                }
            }
            Result.success(targetFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deletePhotoFileIfLocal(photoRef: String?) {
        if (photoRef.isNullOrBlank() || photoRef.startsWith(RES_PREFIX)) return
        runCatching {
            val file = File(photoRef)
            if (file.exists()) file.delete()
        }
    }

    fun resolveImageModel(photoRef: String?): Any? {
        if (photoRef.isNullOrBlank()) return null
        if (photoRef.startsWith(RES_PREFIX)) {
            return when (photoRef.removePrefix(RES_PREFIX)) {
                "img_memory_paris" -> R.drawable.img_memory_paris
                "img_memory_beach" -> R.drawable.img_memory_beach
                "img_memory_picnic" -> R.drawable.img_memory_picnic
                "img_hero_couple" -> R.drawable.img_hero_couple
                else -> null
            }
        }
        val file = File(photoRef)
        return if (file.exists()) file else null
    }
}
