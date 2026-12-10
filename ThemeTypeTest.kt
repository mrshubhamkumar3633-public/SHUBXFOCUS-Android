package com.shubxfocus.app

import com.shubxfocus.app.ui.theme.AppThemeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTypeTest {
    @Test fun unknownKeyFallsBackToDark() {
        assertEquals(AppThemeType.DARK, AppThemeType.fromKey(null))
        assertEquals(AppThemeType.DARK, AppThemeType.fromKey("nonsense"))
    }
    @Test fun everyKeyRoundTrips() {
        AppThemeType.entries.forEach { assertEquals(it, AppThemeType.fromKey(it.key)) }
    }
    @Test fun keysAreUnique() {
        assertTrue(AppThemeType.entries.map { it.key }.toSet().size == AppThemeType.entries.size)
    }
}
