package org.linuxdo.android.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.linuxdo.android.App
import org.linuxdo.android.data.PendingTopic
import org.linuxdo.android.net.UserErrorMessage
import org.linuxdo.android.ui.QueuedTopicNotice
import org.linuxdo.android.ui.design.IosDivider
import org.linuxdo.android.ui.design.IosTheme
import org.linuxdo.android.ui.format.RelativeTime
import java.time.Instant

internal data class ReviewSectionState(val rows: List<PendingTopic> = emptyList(), val liveIds: Set<Long> = emptySet(), val error: String? = null) {
    val hasContent get() = rows.isNotEmpty() || error != null
}

/** 只在本人可见的「话题」页读取一次；刷新读失败时保留手机原稿，不将失败解释成空队列。 */
@Composable
internal fun rememberReviewSection(username: String, owner: Long, generation: Long, active: Boolean, refresh: Int, topicsRevision: Long): ReviewSectionState {
    val container = (LocalContext.current.applicationContext as App).container
    var result by remember(username, owner, generation) { mutableStateOf(ReviewSectionState()) }
    LaunchedEffect(username, owner, generation, active, refresh, topicsRevision) {
        if (!active || owner <= 0) return@LaunchedEffect
        val session = container.sessionStore
        fun same() = !session.sessionChanging && session.currentUserId() == owner && session.sessionGeneration == generation
        if (!same()) return@LaunchedEffect
        try {
            val initial = withContext(Dispatchers.IO) { container.pendingTopics.entries(owner) }
            if (!same()) return@LaunchedEffect
            fun visible(all: List<PendingTopic>) = all.filter { it.listed }.sortedByDescending { it.submittedAt }
            result = ReviewSectionState(visible(initial))
            val remote = container.topicRepository.ownPendingTopics(username, owner, generation)
            val updated = withContext(Dispatchers.IO) {
                if (!same()) return@withContext emptyList()
                container.pendingTopics.sync(owner, remote, initial.mapTo(mutableSetOf()) { it.key })
                container.pendingTopics.entries(owner)
            }
            if (same()) result = ReviewSectionState(visible(updated), remote.mapNotNull { it.reviewId }.toSet())
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { if (same()) result = result.copy(liveIds = emptySet(), error = UserErrorMessage.format(e, "暂时无法更新审核状态")) }
    }
    return result
}

internal fun LazyListScope.pendingTopicItems(state: ReviewSectionState, onEdit: (String) -> Unit, retry: () -> Unit) {
    items(state.rows, key = { "review:${it.key}" }) { row ->
        val colors = IosTheme.colors
        Column(Modifier.fillMaxWidth().background(colors.card).padding(horizontal = 16.dp, vertical = 10.dp)) {
            val current = row.reviewId in state.liveIds
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (current) "待审核" else "上次记录：待审核", color = colors.accent, style = IosTheme.type.footnote,
                    modifier = Modifier.background(colors.accent.copy(alpha = .10f), RoundedCornerShape(6.dp)).padding(horizontal = 7.dp, vertical = 2.dp))
                if (row.submittedAt > 0) Text(RelativeTime.format(Instant.ofEpochMilli(row.submittedAt).toString()),
                    style = IosTheme.type.caption, color = colors.secondaryLabel)
            }
            Text(row.draft.title, style = IosTheme.type.headline, color = colors.label, modifier = Modifier.padding(top = 6.dp))
            Text(row.editorRaw, style = IosTheme.type.footnote, color = colors.secondaryLabel, maxLines = 2, overflow = TextOverflow.Ellipsis)
            TextButton(onClick = { onEdit(row.key) }, modifier = Modifier.align(Alignment.End)) { Text("重新编辑") }
        }
        IosDivider(startIndent = 16.dp)
    }
    state.error?.let { reason -> item("pending:error") {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("待审核列表未更新：$reason", modifier = Modifier.weight(1f), style = IosTheme.type.footnote, color = IosTheme.colors.secondaryLabel)
            TextButton(onClick = retry) { Text("重试") }
        }
    } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QueuedTopicSheet(notice: QueuedTopicNotice, onTopics: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = IosTheme.colors.card) {
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("话题已提交，等待审核", style = IosTheme.type.headline, color = IosTheme.colors.label)
            Text("《${notice.title}》已收到，审核通过后会出现在分区里，无需重复发布。", style = IosTheme.type.body, color = IosTheme.colors.label)
            if (!notice.originalSaved) Text("未能另存送审原稿，原草稿已保留。", style = IosTheme.type.footnote, color = IosTheme.colors.secondaryLabel)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onTopics) { Text("我的话题") }
                TextButton(onClick = onDismiss) { Text("继续浏览", color = IosTheme.colors.accent) }
            }
        }
    }
}
