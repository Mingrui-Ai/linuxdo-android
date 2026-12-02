package org.linuxdo.android.net

import java.io.IOException
import java.io.InputStream
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source

/** Reopen the selected document for each authorized multipart attempt. */
internal class VideoUploadBody(
    mimeType: String,
    private val size: Long?,
    private val openStream: () -> InputStream?,
) : RequestBody() {
    private val type = mimeType.toMediaTypeOrNull()

    override fun contentType() = type
    override fun contentLength() = size ?: -1L
    override fun writeTo(sink: BufferedSink) {
        val stream = openStream() ?: throw IOException("无法读取所选视频")
        val written = stream.source().use { sink.writeAll(it) }
        if (written == 0L) throw IOException("视频文件为空")
    }
}
