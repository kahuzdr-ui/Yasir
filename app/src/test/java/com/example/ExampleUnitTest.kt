package com.example

import com.example.data.media.MediaLimits
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.UrduStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun languageMappingResolvesEnglishAndUrdu() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.URDU, AppLanguage.fromCode("ur"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(null))
    }

    @Test
    fun bilingualStringsProvideBrandAndDisclaimers() {
        assertEquals("YASIR EDITOR", EnglishStrings.brandTitle)
        assertEquals("YASIR EDITOR", UrduStrings.brandTitle)
        assertTrue(EnglishStrings.faceRefDisclaimer.contains("not guaranteed"))
        assertTrue(UrduStrings.faceRefDisclaimer.isNotBlank())
        assertTrue(EnglishStrings.aiNoticeBannerBody.contains("Firebase"))
        assertTrue(UrduStrings.aiNoticeBannerBody.contains("Firebase"))
    }

    @Test
    fun mediaLimitsEnforceExpectedBounds() {
        assertEquals(100L * 1024L * 1024L, MediaLimits.MAX_VIDEO_SIZE_BYTES)
        assertEquals(120_000L, MediaLimits.MAX_VIDEO_DURATION_MS)
        assertEquals(15L * 1024L * 1024L, MediaLimits.MAX_PHOTO_SIZE_BYTES)
    }
}
