package com.example.myapplication

import com.example.myapplication.domain.TagSuggestionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TagSuggestionEngineTest {

    @Test
    fun suggestTags_mapsStairsObjectLabelToStairsCategory() {
        val objectLabels = listOf("staircase", "building")
        val texts = emptyList<String>()

        val tags = TagSuggestionEngine.suggestTags(objectLabels, texts)

        assertTrue("Suggested tags must contain 'stairs'", tags.contains("stairs"))
        assertEquals("Top-1 tag should be 'stairs'", "stairs", tags.first())
    }

    @Test
    fun suggestTags_prioritizesChineseOcrKeywords() {
        val objectLabels = listOf("cone")
        val texts = listOf("前面 施工 進行中") // Chinese for "construction ahead"

        val tags = TagSuggestionEngine.suggestTags(objectLabels, texts)

        assertTrue("Suggested tags must contain 'construction'", tags.contains("construction"))
        assertEquals("Top-1 category should be 'construction'", "construction", tags.first())
    }
}
