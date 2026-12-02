package org.linuxdo.android.data

import java.io.Serializable
import java.time.Instant
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** The notification floor is the first reply at creation time. original_post_id is the triggering reply. */
data class GroupedReplies(
    val lastPostId: Long?,
    val parentFloor: Int?,
    val watching: Boolean,
    val createdAt: String?,
) : Serializable

internal fun groupedReplies(type: Int, data: JsonObject, createdAt: String?): GroupedReplies? {
    if (type !in setOf(2, 9, 36)) return null
    fun field(key: String) = (data[key] as? JsonPrimitive)?.contentOrNull
    // Flat topics replace display_username with a localized reply count. An ordinary username
    // has no spaces. Newer nested notifications also carry an explicit consolidated_count.
    val display = field("display_username").orEmpty()
    val original = field("original_username")
    val grouped = listOf("consolidated_count", "count").any { (field(it)?.toIntOrNull() ?: 0) > 1 } ||
        (original != null && display != original && display.any(Char::isDigit)) ||
        (display.any(Char::isDigit) && display.any(Char::isWhitespace))
    if (!grouped) return null
    return GroupedReplies(field("original_post_id")?.toLongOrNull()?.takeIf { it > 0 },
        field("reply_to_post_number")?.toIntOrNull()?.takeIf { it > 0 }, type != 2, createdAt)
}

internal suspend fun GroupedReplies.firstUnreadFloor(
    topic: TopicDetail,
    firstFloor: Int,
    userId: Long,
    hasViewed: (Int) -> Boolean,
    fetchPosts: suspend (List<Long>) -> List<Post>,
): Int? {
    val window = topic.postStream.posts
    val stream = topic.postStream.stream
    val start = window.filter { it.postNumber >= firstFloor }.minByOrNull { it.postNumber } ?: return null
    val loaded = window.associateBy { it.id }
    val firstIndex = stream.indexOf(start.id)
    val lastIndex = lastPostId?.let(stream::indexOf) ?: -1
    val cutoff = createdAt?.let { runCatching { Instant.parse(it) }.getOrNull() }
    val myFloors = window.filter { it.yours || (userId > 0 && it.userId == userId) }.map { it.postNumber }.toMutableSet()
    val allReplies = watching || topic.details.notificationLevel == TopicNotificationLevel.Watching.code
    fun belongs(post: Post): Boolean = when {
        parentFloor != null -> (post.replyToPostNumber ?: 1) == parentFloor
        allReplies || post.postNumber == firstFloor || post.id == lastPostId -> true
        else -> (userId > 0 && post.replyToUser?.id == userId) || post.replyToPostNumber in myFloors
    }
    val ids = if (firstIndex >= 0) {
        val end = when {
            lastIndex >= firstIndex -> lastIndex + 1
            lastIndex >= 0 -> return null
            cutoff != null -> stream.size
            else -> firstIndex + 1
        }
        stream.subList(firstIndex, end)
    } else window.sortedBy { it.postNumber }.map { it.id }
    // Visit in stream order, reading at most one API page at a time. Stop as soon as a match is known.
    var index = 0
    while (index < ids.size) {
        val post = loaded[ids[index]]
        val batch = if (post != null) {
            index++
            listOf(post)
        } else {
            val missing = ids.subList(index, minOf(index + 20, ids.size)).takeWhile { it !in loaded }
            index += missing.size
            fetchPosts(missing).sortedBy { it.postNumber }
        }
        for (candidate in batch) {
            if (candidate.yours || (userId > 0 && candidate.userId == userId)) myFloors.add(candidate.postNumber)
            if (lastIndex < 0 && cutoff != null && candidate.createdAt?.let {
                    runCatching { Instant.parse(it) }.getOrNull()?.isAfter(cutoff)
                } == true) return null
            if (candidate.postNumber > 1 && candidate.postNumber >= firstFloor && belongs(candidate) &&
                !candidate.yours && !candidate.read && !hasViewed(candidate.postNumber)) return candidate.postNumber
            if (candidate.id == lastPostId) return null
        }
    }
    return null
}
