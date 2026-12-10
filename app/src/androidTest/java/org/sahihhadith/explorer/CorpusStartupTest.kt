package org.sahihhadith.explorer

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.fetchSemanticsNodes
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CorpusStartupTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()


    @Test
    fun ArabicVowelsAndLongVowelsRenderAsHinglish() {
        assertEquals("rasoolu", org.sahihhadith.explorer.data.ArabicHinglishTransliterator.transliterate("رَسُولُ"))
        assertEquals("sallaa", org.sahihhadith.explorer.data.ArabicHinglishTransliterator.transliterate("صَلَّى"))
        assertEquals("'alayhi", org.sahihhadith.explorer.data.ArabicHinglishTransliterator.transliterate("عَلَيْهِ"))
    }

    @Test
    fun bundledOfflineCorpusLoadsAndTopicNavigationWorks() {
        composeRule.waitUntil(timeoutMillis = 120_000) {
            composeRule.onAllNodesWithText("35,905 records loaded")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Topics").performClick()
        composeRule.onNodeWithText("Prayer (Salah)").performClick()
        composeRule.onNodeWithText("SAHIH NARRATIONS ONLY").assertExists()
        composeRule.onNodeWithText("SUBTOPICS AND SOURCE CHAPTERS").assertExists()
    }
}
