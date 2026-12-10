package com.shubxfocus.app

import com.shubxfocus.app.data.AuthValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {
    @Test fun acceptsNormalEmails() {
        assertTrue(AuthValidator.isValidEmail("a@b.com"))
        assertTrue(AuthValidator.isValidEmail("  user.name+tag@mail.co.in "))
    }
    @Test fun rejectsBadEmails() {
        assertFalse(AuthValidator.isValidEmail(""))
        assertFalse(AuthValidator.isValidEmail("abc"))
        assertFalse(AuthValidator.isValidEmail("a@b"))
        assertFalse(AuthValidator.isValidEmail("a b@c.com"))
    }
    @Test fun passwordNeedsEightChars() {
        assertFalse(AuthValidator.isValidPassword("1234567"))
        assertTrue(AuthValidator.isValidPassword("12345678"))
    }
}
