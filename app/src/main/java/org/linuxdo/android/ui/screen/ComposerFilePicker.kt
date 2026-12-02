package org.linuxdo.android.ui.screen

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.linuxdo.android.data.UploadLimits
import org.linuxdo.android.ui.RichMarkdownEditorView
import org.linuxdo.android.ui.design.IosTheme

private fun ContentResolver.videoType(uri: Uri): String? {
    val reported = runCatching { getType(uri) }.getOrNull()
    if (reported?.startsWith("video/", ignoreCase = true) == true) return reported.lowercase()
    val name = runCatching {
        query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment.orEmpty()
    val inferred = MimeTypeMap.getSingleton().getMimeTypeFromExtension(UploadLimits.extensionOf(name))
    return inferred?.takeIf { it.startsWith("video/") } ?: "video/*".takeIf { UploadLimits.isPlayableVideo(name) }
}

private val shareUrl = Regex("""https?://[^\s<>"，。！？【】]+""", RegexOption.IGNORE_CASE)

internal fun videoShareUrl(text: String): String? {
    val link = shareUrl.findAll(text).singleOrNull()?.value ?: return null
    val parsed = link.toHttpUrlOrNull() ?: return null
    return link.takeIf { parsed.username.isEmpty() && parsed.password.isEmpty() }
}

internal fun insertVideoLink(editor: RichMarkdownEditorView?, draft: String, link: String, update: (String) -> Unit) {
    if (editor != null) editor.insertBlockSnippet(link)
    else update(draft + (if (draft.isEmpty() || draft.endsWith('\n')) "" else "\n") + link + "\n")
}

/** Keep the selected document and the link prompt alive while the user visits the hosting app. */
@Composable
internal fun rememberComposerFilePicker(
    sessionKey: Any,
    onAttach: (Uri) -> Unit,
    onVideoLink: (String) -> Unit,
    onFinished: () -> Unit = {},
): () -> Unit = key(sessionKey) {
    val context = LocalContext.current
    val resolver = context.contentResolver
    var selected by rememberSaveable { mutableStateOf<Uri?>(null) }
    var videoMime by rememberSaveable { mutableStateOf<String?>(null) }
    var input by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val latestAttach by rememberUpdatedState(onAttach)
    val latestFinished by rememberUpdatedState(onFinished)

    fun finish() {
        selected = null
        videoMime = null
        input = ""
        error = null
        latestFinished()
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) finish() else selected = uri
    }
    val uri = selected
    LaunchedEffect(uri) {
        if (uri == null || videoMime != null) return@LaunchedEffect
        val mime = withContext(Dispatchers.IO) { resolver.videoType(uri) }
        if (mime != null) videoMime = mime else {
            finish()
            latestAttach(uri)
        }
    }
    val mime = videoMime
    if (uri != null && mime != null) {
        val scope = rememberCoroutineScope()
        var preparing by remember(uri) { mutableStateOf(false) }
        var shareCopy by rememberSaveable(uri) { mutableStateOf<Uri?>(null) }
        var converting by remember(uri) { mutableStateOf<Job?>(null) }
        var progress by remember(uri) { mutableStateOf("") }
        val busy = preparing || converting != null
        val cancel = { converting?.cancel(); finish() }
        val colors = IosTheme.colors
        val link = remember(input) { videoShareUrl(input) }
        AlertDialog(
            onDismissRequest = cancel,
            containerColor = colors.card,
            titleContentColor = colors.label,
            textContentColor = colors.secondaryLabel,
            title = { Text("插入视频") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("GIF 无声，会作为图片上传到站内。")
                    TextButton(enabled = !busy, onClick = {
                        error = null
                        progress = "正在读取视频…"
                        converting = scope.launch {
                            try {
                                val gif = convertComposerVideoToGif(context, uri) { progress = it }
                                latestAttach(gif)
                                finish()
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (failure: GifConversionException) {
                                error = failure.message
                            } catch (_: Exception) {
                                error = "转为 GIF 失败，请检查视频能否播放及手机剩余空间。"
                            } finally {
                                converting = null
                            }
                        }
                    }) { Text(if (converting != null) progress else "转为 GIF 并上传", color = colors.accent) }
                    Text("如需声音，可上传到视频平台后粘贴分享链接。")
                    TextButton(enabled = !busy, onClick = {
                        preparing = true
                        error = null
                        scope.launch {
                            try {
                                fun share(source: Uri) {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = mime
                                        putExtra(Intent.EXTRA_STREAM, source)
                                        clipData = ClipData.newRawUri("视频", source)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(send, "选择上传应用"))
                                }
                                try {
                                    share(shareCopy ?: uri)
                                } catch (_: SecurityException) {
                                    // Some document providers allow reading but forbid forwarding their URI grant.
                                    val copy = cacheVideoForShare(context, uri, mime)
                                    shareCopy = copy
                                    share(copy)
                                }
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: ActivityNotFoundException) {
                                error = "请到视频平台上传后，将链接粘贴到下方。"
                            } catch (_: Exception) {
                                error = "无法共享所选视频，请检查文件能否读取、存储空间是否充足，或到视频平台上传后粘贴链接。"
                            } finally {
                                preparing = false
                            }
                        }
                    }) { Text(if (preparing) "正在准备视频…" else "选择上传应用", color = colors.accent) }
                    error?.let { Text(it, color = colors.destructive) }
                    ComposerDialogField(input, { input = it }, "粘贴视频链接",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri))
                    if (input.isNotBlank() && link == null) Text("请输入一个完整的 http 或 https 链接。", color = colors.destructive)
                }
            },
            confirmButton = {
                TextButton(enabled = !busy && link != null, onClick = {
                    if (link != null) {
                        onVideoLink(link)
                        finish()
                    }
                }) { Text("插入链接", color = if (!busy && link != null) colors.accent else colors.tertiaryLabel) }
            },
            dismissButton = { TextButton(onClick = cancel) { Text("取消", color = colors.label) } },
        )
    }
    val launch: () -> Unit = { picker.launch(arrayOf("*/*")) }
    launch
}
