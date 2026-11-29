package localqa

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.*
import org.linuxdo.android.data.*
import org.linuxdo.android.ui.pendingTopicEditor

/** Headless ART checks against the installed app; no Activity, session, forum requests or writes. */
object ReviewChecks {
    @JvmStatic fun main(args: Array<String>) {
        var count = 0
        fun verify(name: String, ok: Boolean) { check(ok) { name }; println("PASS $name"); count++ }
        val json = Json { ignoreUnknownKeys = true }
        fun result(raw: String) = PostResult.decode(json.parseToJsonElement(raw), json)
        verify("published post", (result("""{"id":601,"topic_id":49}""") as PostResult.Success).post.topicId == 49L)
        verify("nested post", (result("""{"success":true,"post":{"id":601,"topic_id":49}}""") as PostResult.Success).post.id == 601L)
        verify("queue id is the review id", result("""{"action":"enqueued","pending_post":{"id":73,"raw":"sample"},"pending_count":2}""") == PostResult.Enqueued(73))
        verify("older queue receipt", result("""{"queued":true,"pending_count":42}""") == PostResult.Enqueued(null))
        verify("explicit rejection wins", runCatching { result("""{"success":false,"errors":["no"],"pending_post":{"id":73}}""") }.exceptionOrNull()?.message == "no")
        for (bad in listOf("[]", "{}", "{\"id\":0}", "{\"pending_count\":1}"))
            verify("ambiguous receipt $bad", runCatching { result(bad) }.exceptionOrNull() is SerializationException)

        val sample = """{"id":73,"created_by_id":9,"topic_id":null,"created_at":"2026-11-30T00:00:00Z","title":"Example","raw_text":"body","category_id":18}"""
        fun pending(vararg rows: String) = decodePendingTopics(json.parseToJsonElement("""{"pending_posts":[${rows.joinToString(",") }]}""").jsonObject, 9)
        val web = pending(sample).single()
        verify("new topic received from web", web.reviewId == 73L && web.draft.raw == "body" && web.draft.categoryId == 18 && !web.fromPhone)
        verify("other accounts and replies excluded", pending(sample.replace("\"created_by_id\":9", "\"created_by_id\":7"), sample.replace("\"topic_id\":null", "\"topic_id\":91")).isEmpty())
        verify("partial response is not an empty queue", runCatching { decodePendingTopics(JsonObject(emptyMap()), 9) }.isFailure)
        verify("missing author does not clear phone records", runCatching { pending(sample.replace("\"created_by_id\":9,", "")) }.isFailure)

        val upload = UploadedFile(31L, "upload://pic", "image.png", 24, 32, "https://example.invalid/image.png")
        val media = AttachedMedia("photo", "image.png", "content://fixture/image", upload)
        val raw = "first  \n\n[poll]\n* one\n* two\n[/poll]\n\n"
        val phone = web.copy(key = "phone-1", fromPhone = true, draft = web.draft.copy(raw = raw + upload.toMarkdown(), tags = listOf("标签", "test")), editorRaw = raw, media = listOf(media))
        fun merge(local: List<PendingTopic>, site: List<PendingTopic>, before: Set<String> = local.mapTo(mutableSetOf()) { it.key }) = mergePendingTopics(local, site, before)
        verify("server id joins without losing richer original", merge(listOf(phone), listOf(web)).single() == phone)
        val other = web.copy(key = "site-74", reviewId = 74)
        verify("identical titles with distinct ids remain separate", merge(listOf(phone), listOf(web, other)).size == 2)
        val end = merge(listOf(phone), emptyList()).single()
        verify("leaving the queue hides the row and preserves original", !end.listed && end.draft == phone.draft && end.media == phone.media)
        verify("older read cannot retire a newer submission", merge(listOf(phone), emptyList(), emptySet()).single().listed)
        verify("server-only removed row disappears", merge(listOf(web), emptyList()).isEmpty())
        val legacy = phone.copy(reviewId = null, draft = web.draft.copy(raw = "body\n"))
        verify("one exact legacy match", merge(listOf(legacy), listOf(web)).single().let { it.key == legacy.key && it.reviewId == web.reviewId })
        verify("two identical submissions cannot be matched by title", merge(listOf(legacy, legacy.copy(key = "new-copy")), listOf(web)).none { it.fromPhone && it.reviewId != null })
        verify("two possible web matches remain ambiguous", merge(listOf(legacy), listOf(web, other)).single { it.fromPhone }.reviewId == null)
        verify("different body does not match", merge(listOf(legacy), listOf(web.copy(draft = web.draft.copy(raw = "other")))).size == 2)
        verify("late same-text post does not match", merge(listOf(legacy), listOf(web.copy(submittedAt = web.submittedAt + 300_000))).size == 2)

        val restored = json.decodeFromString(PendingTopic.serializer(), json.encodeToString(PendingTopic.serializer(), phone))
        val fresh = pendingTopicEditor(restored, null, 18)
        verify("round trip keeps source metadata, trailing line breaks and poll", restored == phone && fresh.raw == raw && fresh.attachments == listOf(media) && fresh.tags == phone.draft.tags && fresh.title == phone.draft.title)
        verify("opens a new topic, not an edit or a reply", fresh.open && fresh.action == "createTopic" && fresh.replyTopicId == null && fresh.replyToPostNumber == null && !fresh.submitting)
        verify("independent draft key within site limit", fresh.draftKey.startsWith("new_topic_copy_") && fresh.draftKey.length <= 40 && fresh.draftKey != other.copyDraftKey)
        val working = LocalSyncedDraft(fresh.draftKey, phone.draft.copy(title = "revised", raw = "new content\n", tags = listOf("new")), sequence = 7, dirty = true)
        val reopened = pendingTopicEditor(restored, working, 35)
        verify("reopen uses the edited working copy including removed attachments", reopened.title == "revised" && reopened.raw == "new content\n" && reopened.tags == listOf("new") && reopened.attachments.isEmpty() && reopened.sequence == 7L && reopened.categoryId == 35)
        verify("original preserved after editing copy", restored == phone && fresh.draftKey == reopened.draftKey)
        verify("foreign working draft rejected", runCatching { pendingTopicEditor(phone, working.copy(key = "new_topic"), 18) }.isFailure)
        verify("restricted category requires selecting an allowed category", pendingTopicEditor(restored, null, null).categoryId == null)
        println("PASS_TOTAL=$count")
    }
}
