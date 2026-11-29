package org.linuxdo.android.data

import okhttp3.HttpUrl.Companion.toHttpUrl
import org.linuxdo.android.Config

internal sealed interface ForumListLink {
    data object Categories : ForumListLink
    data object Tags : ForumListLink
    data class Category(val id: Int, val slug: String) : ForumListLink
    data class Tag(val name: String) : ForumListLink
}

/** 仅接管有原生列表的主站地址；子站、管理页、JSON 和订阅地址继续使用原入口。 */
internal fun parseForumListLink(rawUrl: String): ForumListLink? {
    val url = Config.BASE_URL.toHttpUrl().resolve(rawUrl.trim()) ?: return null
    if (url.host.trimEnd('.') !in setOf(Config.HOST, "www.${Config.HOST}")) return null
    if (url.username.isNotEmpty() || url.password.isNotEmpty()) return null
    if (url.port != if (url.isHttps) 443 else 80) return null
    val path = url.pathSegments.dropLastWhile(String::isEmpty)
    if (path == listOf("categories")) return ForumListLink.Categories
    if (path == listOf("tags")) return ForumListLink.Tags
    if (path.firstOrNull() == "c" && path.size >= 2) {
        val id = path.last().toIntOrNull()?.takeIf { it > 0 } ?: return null
        val slugs = path.drop(1).dropLast(1)
        if (slugs.any { it.isBlank() || '/' in it }) return null
        return ForumListLink.Category(id, slugs.lastOrNull() ?: "")
    }
    if (path.size == 2 && path[0] in setOf("tag", "tags")) {
        val tag = path[1]
        if (tag.isNotBlank() && '/' !in tag && tag != "intersection" &&
            !tag.endsWith(".json", true) && !tag.endsWith(".rss", true)) {
            return ForumListLink.Tag(tag)
        }
    }
    return null
}
