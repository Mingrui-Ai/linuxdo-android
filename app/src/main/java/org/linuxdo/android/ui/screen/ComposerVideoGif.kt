package org.linuxdo.android.ui.screen

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import com.bumptech.glide.gifencoder.AnimatedGifEncoder
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.linuxdo.android.data.UploadLimits
import kotlin.math.roundToInt

private data class GifSize(val edge: Int, val fps: Int, val maxFrames: Int)

private val gifSizes = listOf(GifSize(480, 8, 144), GifSize(320, 6, 96), GifSize(240, 4, 64))

internal class GifConversionException(message: String) : IOException(message)

internal suspend fun convertComposerVideoToGif(context: Context, source: Uri, onProgress: (String) -> Unit): Uri =
    withContext(Dispatchers.IO) {
        val file = newVideoCacheFile(context, "gif")
        try {
            val reader = MediaMetadataRetriever()
            try {
                reader.setDataSource(context, source)
                val durationMs = reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                if (durationMs == null || durationMs <= 0) throw GifConversionException("无法读取视频时长，请重新选择视频。")
                val width = reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                val height = reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                if (width <= 0 || height <= 0) throw GifConversionException("无法读取视频画面，请重新选择视频。")
                // Android 8.0 decodes a full-size bitmap before downscaling.
                if (Build.VERSION.SDK_INT == 26 && width.toLong() * height * 4 > Runtime.getRuntime().maxMemory() / 4) {
                    throw GifConversionException("视频分辨率超过本机可处理的范围，请选择较低分辨率的视频或使用链接。")
                }
                val sourceEdge = maxOf(width, height)
                for ((attempt, size) in gifSizes.withIndex()) {
                    val fits = reader.encodeGif(file, size, sourceEdge, durationMs) { percent ->
                        withContext(Dispatchers.Main.immediate) {
                            onProgress(if (attempt == 0) "正在转为 GIF… $percent%" else "正在压缩 GIF… $percent%")
                        }
                    }
                    if (fits) {
                        return@withContext FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    }
                }
                throw GifConversionException("动图仍超过 4 MB，请选择较短的视频片段，或使用视频链接。")
            } finally {
                reader.release()
            }
        } catch (failure: Throwable) {
            file.delete()
            throw failure
        }
    }

/** A size retry samples the same full timeline with fewer pixels and frames. */
private suspend fun MediaMetadataRetriever.encodeGif(
    file: File, size: GifSize, sourceEdge: Int, durationMs: Long, progress: suspend (Int) -> Unit,
): Boolean {
    if (durationMs > size.maxFrames * 655350L) {
        throw GifConversionException("视频时长超出 GIF 可表示的范围，请选择较短的片段。")
    }
    val durationCs = ((durationMs + 5) / 10).coerceAtLeast(1)
    val frames = ((durationMs * size.fps + 999) / 1000).coerceIn(1, size.maxFrames.toLong()).toInt()
    val edge = minOf(sourceEdge, size.edge)
    file.outputStream().buffered().use { output ->
        val encoder = AnimatedGifEncoder().apply { setRepeat(0) }
        if (!encoder.start(output)) throw IOException("GIF encoder could not start")
        for (i in 0 until frames) {
            currentCoroutineContext().ensureActive()
            progress(i * 100 / frames)
            // Spread delays over the whole duration, rounding only once per boundary.
            val startCs = durationCs * i / frames
            val endCs = durationCs * (i + 1) / frames
            encoder.setDelay(((endCs - startCs) * 10).toInt())
            val frame = scaledVideoFrame(durationMs * 1000 * i / frames, edge)
            try {
                if (!encoder.addFrame(frame)) throw IOException("GIF frame could not be written")
            } finally {
                frame.recycle()
            }
            output.flush()
            if (file.length() + 1 > UploadLimits.MAX_BYTES) return false
        }
        if (!encoder.finish()) throw IOException("GIF encoder could not finish")
    }
    return true
}

private fun MediaMetadataRetriever.scaledVideoFrame(timeUs: Long, edge: Int): Bitmap {
    val option = MediaMetadataRetriever.OPTION_CLOSEST
    val frame = if (Build.VERSION.SDK_INT >= 27) getScaledFrameAtTime(timeUs, option, edge, edge)
        else getFrameAtTime(timeUs, option)
    if (frame == null) throw GifConversionException("无法解码视频画面，请尝试其他视频或使用链接。")
    val scale = edge.toDouble() / maxOf(frame.width, frame.height)
    if (scale >= 1.0) return frame
    return try {
        Bitmap.createScaledBitmap(frame, (frame.width * scale).roundToInt().coerceAtLeast(1),
            (frame.height * scale).roundToInt().coerceAtLeast(1), true)
    } finally {
        frame.recycle()
    }
}
