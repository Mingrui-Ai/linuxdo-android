package org.linuxdo.android

import java.io.ByteArrayInputStream
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import okhttp3.MultipartBody
import okio.Buffer
import okio.ByteString.Companion.encodeUtf8
import org.linuxdo.android.data.*
import org.linuxdo.android.net.VideoUploadBody

/** Runs in an isolated ART process against the debug APK, with no forum traffic. */
object ComposerNotificationChecks {
    @JvmStatic fun main(args: Array<String>) = runBlocking {
        fun notification(type: Int, raw: String) =
            groupedReplies(type, Json.parseToJsonElement(raw).jsonObject, "2026-12-01T12:00:00Z")
        val nested = checkNotNull(notification(2, """{"consolidated_count":3,"reply_to_post_number":2,"original_post_id":28}"""))
        val flat = checkNotNull(notification(2, """{"display_username":"3 个回复","original_username":"sam","original_post_id":28}"""))
        check(notification(2, """{"display_username":"user27","original_username":"user27"}""") == null)
        check(notification(5, """{"count":3}""") == null)
        val posts = (1..35).map { n ->
            Post(n.toLong(), postNumber = n, read = n == 4, yours = n == 7,
                replyToPostNumber = if (n in listOf(4, 7, 9, 24, 28, 30)) 2 else 3,
                replyToUser = if (n in listOf(4, 7, 9, 24, 28, 30)) DiscourseUser(id = 42) else null)
        }
        val detail = TopicDetail(1, "fixture", postStream = PostStream(posts.take(10), posts.map { it.id }))
        val requests = mutableListOf<List<Long>>()
        suspend fun target(group: GroupedReplies, viewed: Set<Int> = emptySet(), topic: TopicDetail = detail) =
            group.firstUnreadFloor(topic, 4, 42, viewed::contains) { ids ->
                requests += ids
                posts.filter { it.id in ids }
            }
        check(target(nested) == 9 && requests.isEmpty())
        check(target(nested, setOf(9)) == 24 && requests.single() == (11L..28L).toList())
        check(target(nested, setOf(9, 24)) == 28)
        check(target(nested, setOf(9, 24, 28)) == null)
        check(target(flat, setOf(9)) == 24)
        check(target(flat.copy(watching = true)) == 5)
        val root = detail.copy(postStream = PostStream(listOf(
            Post(4, postNumber = 4, read = true), Post(5, postNumber = 5, replyToPostNumber = 3),
            Post(6, postNumber = 6)), listOf(4, 5, 6)))
        check(target(nested.copy(parentFloor = 1, lastPostId = 6), topic = root) == 6)
        val deletedTrigger = root.copy(postStream = root.postStream.copy(posts = root.postStream.posts.map {
            it.copy(createdAt = "2026-12-01T13:00:00Z")
        }))
        check(target(flat.copy(watching = true), topic = deletedTrigger) == null)
        println("PASS grouped, individual, read holes, reopen, pagination, boundaries, nested and watched replies")

        val bytes = ByteArray(5 * 1024 * 1024 + 7) { (it % 253).toByte() }
        var opened = 0
        val body = VideoUploadBody("video/mp4", null) { opened++; ByteArrayInputStream(bytes) }
        val multipart = MultipartBody.Builder("qa").setType(MultipartBody.FORM)
            .addFormDataPart("files[]", "clip.MP4", body).build()
        check(opened == 0 && multipart.contentLength() == -1L)
        repeat(2) {
            val sink = Buffer()
            multipart.writeTo(sink)
            val headerEnd = sink.indexOf("\r\n\r\n".encodeUtf8())
            check(headerEnd > 0)
            val headers = sink.readUtf8(headerEnd + 4)
            check("files[]" in headers && "video/mp4" in headers && "clip.MP4" in headers)
            check(sink.readByteArray(bytes.size.toLong()).contentEquals(bytes))
        }
        check(opened == 2)
        check(runCatching { VideoUploadBody("video/mp4", null) { ByteArrayInputStream(ByteArray(0)) }.writeTo(Buffer()) }.isFailure)
        val video = UploadedFile(19, "upload://sample.mp4", "[clip]|one.MP4", 640, 360)
        val md = "![clipone|video](upload://sample.mp4)"
        check(video.toMarkdown() == md)
        val media = AttachedMedia(name = video.fileName, previewUrl = "", uploaded = video, isImage = false)
        val draft = prepareChatMessage(md, listOf(media))
        check(draft?.message == md && draft.uploadIds == listOf(19L))
        check(video.copy(fileName = "a.png").toMarkdown() == "![a.png|640x360](upload://sample.mp4)")
        check(video.copy(fileName = "a.pdf", width = 0).toMarkdown() == "[a.pdf|attachment](upload://sample.mp4)")
        println("PASS multipart video >4 MiB, unknown size, retry, empty file, web markup and chat draft")
    }
}
