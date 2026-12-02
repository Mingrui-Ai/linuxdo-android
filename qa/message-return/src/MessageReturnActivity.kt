package localqa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import org.linuxdo.android.data.*
import org.linuxdo.android.ui.*
import org.linuxdo.android.ui.design.IosTheme
import org.linuxdo.android.ui.nav.*
import org.linuxdo.android.ui.screen.TopicCreatorSheet

/** Production message screen and navigation host; only the topic content and forum data are fixtures. */
class MessageReturnActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.getBooleanExtra("videoComposer", false)) {
            setContent {
                IosTheme(dark = false) {
                    var raw by rememberSaveable { mutableStateOf("Draft before") }
                    var attached by rememberSaveable { mutableStateOf<String?>(null) }
                    var media by remember { mutableStateOf<List<AttachedMedia>>(emptyList()) }
                    TopicCreatorSheet(
                        state = TopicCreatorUiState(open = true, title = "Video fixture", raw = raw, notice = attached, attachments = media),
                        categories = CategoriesUiState(), onTogglePinCategory = {}, onTitleChange = {},
                        onRawChange = { raw = it }, onCategoryChange = {}, onTagsChange = {},
                        onSearchTags = { _, _, _ -> DiscourseTagSearchResult() },
                        onAttach = { uri ->
                            if (uri.authority == "$packageName.fileprovider" && contentResolver.getType(uri) == "image/gif") {
                                val name = uri.lastPathSegment!!.substringAfterLast('/')
                                val bytes = UploadLimits.readBytes(name, null) { contentResolver.openInputStream(uri) }
                                val movie = android.graphics.Movie.decodeByteArray(bytes, 0, bytes.size)!!
                                check(movie.duration() > 0)
                                java.io.File(getExternalFilesDir(null), "converted.gif").writeBytes(bytes)
                                val uploaded = UploadedFile(42, "upload://fixture.gif", name, movie.width(), movie.height())
                                media = listOf(AttachedMedia(name = name, previewUrl = uri.toString(), uploaded = uploaded))
                                attached = "Fixture GIF accepted"
                            } else attached = "Fixture attachment accepted"
                        }, onRemoveAttachment = {},
                        onSaveDraft = {}, onSubmit = {}, onClose = {}, onClearNotice = {}, onViewTopics = {},
                    )
                }
            }
            return
        }
        setContent { IosTheme(dark = false) {
            val stack = rememberSaveable(saver = NavStack.Saver) { NavStack(Route.Notifications) }
            val bars = remember(stack.entries.last().id) { mutableStateOf(true) }
            var read by rememberSaveable { mutableStateOf(arrayListOf<Long>()) }
            var prepended by rememberSaveable { mutableIntStateOf(0) }
            var refreshes by rememberSaveable { mutableIntStateOf(0) }
            var section by rememberSaveable { mutableStateOf(MessageSection.Notifications) }
            var filter by rememberSaveable { mutableStateOf(NotificationFilter.All) }
            val entries = ((-prepended until 0) + (1..60)).map { n -> ProfileEntry(id = n.toString(),
                title = "Title $n", actor = "Actor $n", subtitle = "Details $n", topicId = n.toLong(),
                unread = n.toLong() !in read, notificationType = 2) }.map { entry ->
                if (entry.id == "3") entry.copy(notificationType = 12, topicId = null, title = "Award notice",
                    grantedBadge = GrantedBadgeNotice(42, "Fixture medal")) else entry
            }
            IosNavHost(stack, listBars = bars.takeIf { stack.current == Route.Notifications }) { route ->
                if (route == Route.Notifications) {
                    MessagesScreen(feedDisplayMode = "", section = section, onSection = { section = it }, leading = {},
                        showDirectMessageQuickBar = true, currentUsername = "fixture", notifications = ProfileUiState(
                            content = ProfilePage(entries = entries), loaded = true), notificationPages = emptyMap(), chat = ChatUiState(),
                        filter = filter, unreadFilters = emptySet(), unreadNotifications = entries.count { it.unread },
                        active = stack.current == route, scrollToTopRequest = 0, onFilter = { filter = it },
                        onRefreshNotifications = { refreshes++; android.util.Log.i("MessageReturnQa", "refresh=$refreshes") },
                        onMore = {}, onMarkAllRead = {}, onMarkAllChatRead = {}, onRead = { read = ArrayList(read + it) },
                        onOpenTopic = { id, title, _, _ -> stack.push(Route.TopicDetail(id, title)) }, onOpenUser = {},
                        onRefreshChat = {}, onOpenChannel = {}, onStartDirectMessage = {}, onSearchUsers = { emptyList() },
                        loadGrantedBadge = { notice ->
                            check(notice.id == 42L)
                            UserBadgeItem(42, 42, notice.name, "Short description", null, null, 2, grantCount = 9,
                                grantedAt = "2026-12-01", count = 2, descriptionHtml = "<p>Short description</p>",
                                longDescriptionHtml = "<p>First condition</p><p>Second condition</p>",
                                allowTitle = true, multipleGrant = true)
                        })
                } else Column(Modifier.fillMaxSize()) {
                    Text("Detail ${(route as Route.TopicDetail).topicId}")
                    TextButton(onClick = { stack.pop() }) { Text("Back to list") }
                    TextButton(onClick = { prepended += 4 }) { Text("Insert four") }
                    TextButton(onClick = { stack.push(Route.TopicDetail(999, "Nested")) }) { Text("Nested topic") }
                }
            }
        } }
    }
}
