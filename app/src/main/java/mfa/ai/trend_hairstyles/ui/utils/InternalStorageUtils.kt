package mfa.ai.trend_hairstyles.ui.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InternalStorageUtils {
    /**
     * Saves a Bitmap to the app's internal storage.
     *
     * @param context Android context for accessing internal storage.
     * @param bitmap The Bitmap to save.
     * @param fileName Optional file name (default: timestamp-based name).
     * @param format Bitmap compression format (default: JPEG).
     * @param quality Compression quality (0-100, default: 90).
     * @return The absolute file path of the saved image, or null if failed.
     */
    fun saveBitmapToInternalStorage(
        context: Context,
        bitmap: Bitmap,
        fileName: String = "IMG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg",
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        quality: Int = 90
    ): String? {
        try {
            // Access the app's internal files directory (e.g., /data/user/0/com.yourpackage/files)
            val file = File(context.filesDir, fileName)
            FileOutputStream(file).use { outputStream ->
                bitmap.compress(format, quality, outputStream)
                outputStream.flush()
            }
            return file.absolutePath
        } catch (e: Exception) {
            Log.e("InternalStorageUtils", "Failed to save bitmap: ${e.message}")
            return null
        }
    }

    suspend fun saveImageWithDetectionsExternal(context: Context, bitmap: Bitmap): String? {
        return withContext(Dispatchers.IO) {
            try {
                val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val fileName = "Detection_$timeStamp.jpg"

                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                }

                val resolver = context.contentResolver
                val uri =
                    resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                uri?.let {
                    resolver.openOutputStream(it).use { outputStream ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream!!)
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        contentValues.clear()
                        contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                        resolver.update(uri, contentValues, null, null)
                    }
                    return@withContext uri.toString()
                }
                null
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }


}