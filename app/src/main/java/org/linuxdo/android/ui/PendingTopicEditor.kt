package org.linuxdo.android.ui

import org.linuxdo.android.data.LocalSyncedDraft
import org.linuxdo.android.data.PendingTopic

internal fun pendingTopicEditor(source: PendingTopic, working: LocalSyncedDraft?, category: Int?): TopicCreatorUiState {
    require(working == null || working.key == source.copyDraftKey)
    val fields = working?.content ?: source.draft
    return TopicCreatorUiState(open = true, draftKey = source.copyDraftKey, title = fields.title,
        raw = if (working == null) source.editorRaw else fields.raw, tags = fields.tags, categoryId = category,
        attachments = working?.media ?: source.media, sequence = working?.sequence ?: 0L)
}
