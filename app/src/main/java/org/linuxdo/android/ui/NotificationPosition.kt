package org.linuxdo.android.ui

import androidx.compose.foundation.lazy.LazyListState
import org.linuxdo.android.data.ProfileEntry
import java.io.Serializable

/** 第 0 行代表列表顶部；从历史消息进入话题则用当时实际测量到的通知 ID 与行内偏移。 */
internal data class NotificationPosition(val index: Int, val id: String?, val offset: Int) : Serializable {
    fun restore(list: LazyListState, entries: List<ProfileEntry>) {
        val found = if (id == null) -1 else entries.indexOfFirst { it.id == id }
        val target = if (found >= 0) found else index.coerceAtMost(entries.lastIndex.coerceAtLeast(0))
        list.requestScrollToItem(target, if (found >= 0) offset else 0)
    }

    companion object {
        fun capture(list: LazyListState): NotificationPosition {
            val index = list.firstVisibleItemIndex
            if (index == 0) return NotificationPosition(0, null, 0)
            val first = list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
            return NotificationPosition(index, first?.key as? String, list.firstVisibleItemScrollOffset)
        }
    }
}
