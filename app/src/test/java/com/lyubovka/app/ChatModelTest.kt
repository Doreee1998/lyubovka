package com.lyubovka.app

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalTime

class ChatModelTest {
    @Test fun emptyDraftRejected() {
        assertNull(composeDemoMessage(1, " \n "))
    }

    @Test fun textTrimmedAndTimeFormatted() {
        val message = composeDemoMessage(7, "  Привет ❤️  ", LocalTime.of(9, 5))!!
        assertEquals(7L, message.id)
        assertEquals("Привет ❤️", message.text)
        assertEquals("09:05", message.time)
        assertEquals(Direction.OUTGOING, message.direction)
    }

    @Test fun excessiveTextRejected() {
        assertNull(composeDemoMessage(2, "а".repeat(MAX_MESSAGE_LENGTH + 1)))
    }

    @Test fun maximumAllowed() {
        assertNotNull(composeDemoMessage(2, "а".repeat(MAX_MESSAGE_LENGTH)))
    }
}
