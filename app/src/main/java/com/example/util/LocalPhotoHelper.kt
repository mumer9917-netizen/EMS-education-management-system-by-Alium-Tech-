package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LocalPhotoHelper {
  fun savePickedPhotoToInternalStorage(
    context: Context,
    uri: Uri,
    prefix: String = "stu",
  ): Result<String> =
    runCatching {
      val bitmap = decodeAndScaleBitmap(context, uri, maxDimension = 512)
        ?: error("Unable to read selected photo.")
      val dir = File(context.filesDir, "ems_photos").apply { mkdirs() }
      val target = File(dir, "${prefix}_${UUID.randomUUID().toString().take(8)}.jpg")
      FileOutputStream(target).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
        out.flush()
      }
      if (!bitmap.isRecycled) bitmap.recycle()
      target.absolutePath
    }

  private fun decodeAndScaleBitmap(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
    val raw =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
          val w = info.size.width
          val h = info.size.height
          val maxSide = maxOf(w, h)
          if (maxSide > maxDimension) {
            val ratio = maxDimension.toFloat() / maxSide.toFloat()
            decoder.setTargetSize((w * ratio).toInt().coerceAtLeast(1), (h * ratio).toInt().coerceAtLeast(1))
          }
          decoder.isMutableRequired = false
        }
      } else {
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream)
        }
      } ?: return null

    val maxSide = maxOf(raw.width, raw.height)
    if (maxSide <= maxDimension) return raw
    val ratio = maxDimension.toFloat() / maxSide.toFloat()
    val scaled =
      Bitmap.createScaledBitmap(
        raw,
        (raw.width * ratio).toInt().coerceAtLeast(1),
        (raw.height * ratio).toInt().coerceAtLeast(1),
        true,
      )
    if (scaled !== raw && !raw.isRecycled) raw.recycle()
    return scaled
  }

  fun loadImageBitmapSync(path: String): ImageBitmap? {
    if (path.isBlank()) return null
    val file = File(path)
    if (!file.exists() || !file.canRead()) return null
    return runCatching {
      BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
    }.getOrNull()
  }
}

@Composable
fun rememberLocalPhotoBitmap(photoPath: String): ImageBitmap? {
  val state by produceState<ImageBitmap?>(initialValue = null, key1 = photoPath) {
    value =
      if (photoPath.isBlank()) null
      else withContext(Dispatchers.IO) { LocalPhotoHelper.loadImageBitmapSync(photoPath) }
  }
  return state
}
