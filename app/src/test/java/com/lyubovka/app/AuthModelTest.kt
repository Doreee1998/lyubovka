package com.lyubovka.app

import org.junit.Assert.*
import org.junit.Test

class AuthModelTest {
    @Test fun usernameMapping() {
        assertEquals("sample_1@login.lyubovka.invalid", emailForLogin(" Sample_1 "))
        assertNull(emailForLogin("a@b.com"))
        assertNull(emailForLogin("../"))
    }
    @Test fun serverConfigFailsClosed() {
        assertFalse(AuthConfig("", "").configured)
        assertFalse(AuthConfig("http://abc.supabase.co", "sb_publishable_test").configured)
        assertFalse(AuthConfig("https://abc.supabase.co.evil.test", "sb_publishable_test").configured)
        assertFalse(AuthConfig("https://abc.supabase.co", "sb_secret_test").configured)
        assertTrue(AuthConfig("https://abc.supabase.co", "sb_publishable_test").configured)
    }
    @Test fun sessionExpires() {
        val s = AuthSession("test", 1, "fake-token", 100)
        assertTrue(s.validAt(99))
        assertFalse(s.validAt(100))
    }
}
