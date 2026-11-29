package org.linuxdo.android.ui

/** 媒体/投票占位符替换为 Markdown，其他文字（包括末尾空行）逐字保留。 */
internal fun exportEditorMarkdown(text: CharSequence, replacements: List<Triple<Int, Int, String>>): String {
    val spans = replacements.filter { it.first >= 0 && it.second > it.first && it.second <= text.length }
        .sortedBy { it.first }
    if (spans.isEmpty()) return text.toString()
    return buildString {
        var cursor = 0
        for ((start, end, markdown) in spans) {
            if (start < cursor) continue
            append(text, cursor, start)
            append(markdown)
            cursor = end
        }
        append(text, cursor, text.length)
    }
}
