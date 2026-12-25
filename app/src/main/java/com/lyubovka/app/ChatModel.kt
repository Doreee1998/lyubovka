package com.lyubovka.app

import java.time.LocalTime
import java.time.format.DateTimeFormatter

internal const val MAX_MESSAGE_LENGTH = 4000
internal const val MAX_DEMO_MESSAGES = 200

internal enum class Direction { INCOMING, OUTGOING }

internal data class ChatMessage(
    val id: Long,
    val text: String,
    val time: String,
    val direction: Direction
)

/** Offline prototype only. Never represents a delivery to another device. */
internal fun composeDemoMessage(
    id: Long,
    draft: String,
    now: LocalTime = LocalTime.now()
): ChatMessage? {
    val text = draft.trim()
    if (text.isEmpty() || text.length > MAX_MESSAGE_LENGTH) return null
    return ChatMessage(id, text, now.format(DateTimeFormatter.ofPattern("HH:mm")), Direction.OUTGOING)
}
