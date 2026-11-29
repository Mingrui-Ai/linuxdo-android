package org.linuxdo.android.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import java.time.Instant
import java.util.UUID

/** 本机保留编辑器的原始文字与附件，线上只比较实际提交的 Markdown。 */
@Serializable
data class PendingTopic(
    val key: String,
    val reviewId: Long?,
    val draft: SyncedDraftContent,
    val editorRaw: String = draft.raw,
    val media: List<AttachedMedia> = emptyList(),
    val submittedAt: Long,
    val fromPhone: Boolean,
    val listed: Boolean = true,
) {
    val copyDraftKey: String get() = "new_topic_copy_" + UUID.nameUUIDFromBytes(key.toByteArray()).toString().replace("-", "").take(24)
}

internal fun decodePendingTopics(response: JsonObject, owner: Long): List<PendingTopic> {
    val rows = response["pending_posts"] as? JsonArray ?: error("未取得待审核列表")
    return rows.mapNotNull { element ->
        val row = element.jsonObject
        fun field(name: String) = (row[name] as? JsonPrimitive)?.contentOrNull
        // 有 topic_id 的是回帖，不应出现在「我的话题」。
        if (field("created_by_id")?.toLongOrNull() != owner || (field("topic_id")?.toLongOrNull() ?: 0) > 0) return@mapNotNull null
        val id = field("id")?.toLongOrNull()?.takeIf { it > 0 } ?: error("待审核记录缺少编号")
        val draft = SyncedDraftContent(title = field("title") ?: error("待审核话题缺少标题"),
            raw = field("raw_text") ?: error("待审核话题缺少原文"), categoryId = field("category_id")?.toIntOrNull(),
            tags = (row["tags"] as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.contentOrNull })
        PendingTopic("site-$id", id, draft, submittedAt = runCatching { Instant.parse(field("created_at")).toEpochMilli() }.getOrDefault(0), fromPhone = false)
    }.distinctBy { it.reviewId }
}

/** 只用确定的审核编号对账。旧站无编号时，只有唯一且同时间、同分区、同正文的记录才关联。 */
internal fun mergePendingTopics(local: List<PendingTopic>, remote: List<PendingTopic>, atStart: Set<String>): List<PendingTopic> {
    val available = remote.associateBy { it.reviewId }.toMutableMap()
    val knownIds = local.mapNotNull { it.reviewId }.toSet()
    fun matches(a: PendingTopic, b: PendingTopic) = a.reviewId == null && a.listed &&
        a.draft.title.trim() == b.draft.title && a.draft.raw.trim() == b.draft.raw && a.draft.categoryId == b.draft.categoryId &&
        kotlin.math.abs(a.submittedAt - b.submittedAt) <= 120_000
    val merged = local.mapNotNull { row ->
        val match = if (row.reviewId != null) available[row.reviewId] else available.values.singleOrNull {
            it.reviewId !in knownIds && matches(row, it) && local.count { l -> matches(l, it) } == 1
        }
        when {
            match != null -> {
                available.remove(match.reviewId)
                if (row.fromPhone) row.copy(reviewId = match.reviewId, listed = true) else match
            }
            row.key !in atStart || row.reviewId == null -> row
            row.fromPhone -> row.copy(listed = false) // 离开队列不等于通过；保留原稿，不伪造发布结果。
            else -> null
        }
    }
    return merged + available.values
}

class PendingTopicStore(context: Context) {
    private val prefs = SafeEncryptedPrefs.open(context, "pending_topic_originals")
    private val json = Json { ignoreUnknownKeys = true }
    private val changes = MutableStateFlow(0L)
    val revision = changes.asStateFlow()

    @Synchronized fun entries(owner: Long): List<PendingTopic> = if (owner <= 0) emptyList() else
        prefs.getString("topics_$owner", null)?.let { json.decodeFromString<List<PendingTopic>>(it) }.orEmpty()

    @Synchronized fun record(owner: Long, entry: PendingTopic) {
        val old = entries(owner)
        save(owner, listOf(entry) + old.filterNot { it.key == entry.key || entry.reviewId != null && it.reviewId == entry.reviewId })
    }

    @Synchronized fun sync(owner: Long, remote: List<PendingTopic>, atStart: Set<String>) {
        val old = entries(owner)
        val new = mergePendingTopics(old, remote, atStart)
        if (old != new) save(owner, new)
    }

    private fun save(owner: Long, rows: List<PendingTopic>) {
        require(owner > 0)
        check(prefs.edit().putString("topics_$owner", json.encodeToString(rows)).commit()) { "送审原稿未能保存到手机" }
        changes.value++
    }
}
