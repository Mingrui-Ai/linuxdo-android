package org.linuxdo.android.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.linuxdo.android.Config
import org.linuxdo.android.data.Category
import org.linuxdo.android.data.ForumListLink
import org.linuxdo.android.data.flattenCategories
import org.linuxdo.android.data.parseForumListLink
import org.linuxdo.android.data.parseInternalTopicUrl
import org.linuxdo.android.data.parseInternalUserProfileUrl

/** 查询目标时不导航，返回的动作只在点击或重定向 effect 中执行。 */
internal val LocalNativeForumLink = staticCompositionLocalOf<(String) -> (() -> Unit)?> { { null } }

@Composable
internal fun ProvideNativeForumNavigation(
    stack: NavStack,
    categories: List<Category>,
    onDirectory: (tags: Boolean) -> Unit,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalNativeForumLink provides { raw ->
        val listLink = parseForumListLink(raw)
        val url = Config.BASE_URL.toHttpUrl().resolve(raw.trim())?.toString().orEmpty()
        val route = when (listLink) {
            ForumListLink.Categories, ForumListLink.Tags -> Route.CategoryList
            is ForumListLink.Category -> {
                val category = flattenCategories(categories).firstOrNull { it.id == listLink.id }
                Route.CategoryTopics(listLink.id, category?.slug ?: listLink.slug,
                    category?.name ?: listLink.slug.ifBlank { "分区 #${listLink.id}" })
            }
            is ForumListLink.Tag -> Route.TagTopics(listLink.name)
            null -> parseInternalUserProfileUrl(url)?.let { Route.UserProfile(it) }
                ?: parseInternalTopicUrl(url)?.let { Route.TopicDetail(it.topicId, "", it.postNumber) }
        }
        route?.let { destination ->
            {
                if (listLink == ForumListLink.Categories || listLink == ForumListLink.Tags) {
                    onDirectory(listLink == ForumListLink.Tags)
                }
                if (stack.current != destination) stack.push(destination)
            }
        }
    }, content = content)
}
