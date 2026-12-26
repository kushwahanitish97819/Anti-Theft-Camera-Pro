package com.example

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream

object PrivatePhotoStore {
  const val PHOTOS_DIR_NAME = "security_photos"

  fun getPhotosDir(context: Context): File {
    val folder = File(context.applicationContext.filesDir, PHOTOS_DIR_NAME)
    if (!folder.exists()) {
      folder.mkdirs()
    }
    return folder
  }

  fun createAttemptPhotoFile(context: Context): File =
    File(getPhotosDir(context), "attempt_${System.currentTimeMillis()}.jpg")

  fun savePhoto(context: Context, bitmap: Bitmap): String? =
    try {
      val file = createAttemptPhotoFile(context)
      FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
      file.name
    } catch (_: Exception) {
      null
    }

  fun getPhotos(context: Context): List<File> =
    getPhotosDir(context)
      .listFiles()
      ?.filter { it.extension.equals("jpg", ignoreCase = true) }
      ?.sortedByDescending { it.lastModified() }
      ?: emptyList()

  fun deletePhoto(file: File): Boolean =
    runCatching { if (file.exists()) file.delete() else false }.getOrDefault(false)
}
