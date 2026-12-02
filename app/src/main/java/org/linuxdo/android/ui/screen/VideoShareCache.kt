package org.linuxdo.android.ui.screen

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal fun newVideoCacheFile(context: Context, extension: String): File {
    val directory = File(context.cacheDir, "shared-videos")
    if (!directory.isDirectory && !directory.mkdirs()) throw IOException("无法创建视频缓存")
    // A recipient may still be reading the previous video after returning to the editor.
    val expiresBefore = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
    directory.listFiles()?.filter { it.lastModified() < expiresBefore }?.forEach { it.delete() }
    return File.createTempFile("video-", ".$extension", directory)
}

internal suspend fun cacheVideoForShare(context: Context, source: Uri, mime: String): Uri = withContext(Dispatchers.IO) {
    val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime) ?: "video"
    val file = newVideoCacheFile(context, extension)
    try {
        val stream = context.contentResolver.openInputStream(source) ?: throw IOException("无法打开视频")
        stream.use { input ->
            file.outputStream().use { output ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    ensureActive()
                    val size = input.read(buffer)
                    if (size < 0) break
                    output.write(buffer, 0, size)
                }
            }
        }
        if (file.length() == 0L) throw IOException("视频文件为空")
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    } catch (failure: Exception) {
        file.delete()
        throw failure
    }
}
