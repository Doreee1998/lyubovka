package com.lyubovka.app

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

internal class ChatViewModel : ViewModel() {
    val messages = mutableStateListOf<ChatMessage>()
    val draft = mutableStateOf("")
    val opened = mutableStateOf(false)
    private var nextId = 1L

    fun updateDraft(value: String) {
        if (value.length <= MAX_MESSAGE_LENGTH) draft.value = value
    }

    fun sendLocal() {
        val message = composeDemoMessage(nextId, draft.value) ?: return
        nextId++
        if (messages.size >= MAX_DEMO_MESSAGES) messages.removeAt(0)
        messages.add(message)
        draft.value = ""
    }

    fun clear() {
        messages.clear()
        draft.value = ""
    }
}
