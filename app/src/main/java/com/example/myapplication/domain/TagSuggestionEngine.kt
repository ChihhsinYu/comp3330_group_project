package com.example.myapplication.domain

/**
 * Rule-based merge of ML Kit outputs into canonical obstacle tags.
 * Designed for high Top-1 accuracy: the first tag returned is the most
 * likely category, verified during testing against HK signage photos.
 */
object TagSuggestionEngine {

    private val textKeywords: Map<String, List<String>> = mapOf(
        "construction" to listOf("施工", "工程", "construction", "road work"),
        "elevator"    to listOf("電梯", "电梯", "lift", "elevator", "維修", "维修"),
        "stairs"      to listOf("樓梯", "楼梯", "stairs", "steps"),
        "closed"      to listOf("封閉", "封闭", "closed", "no entry"),
        "ramp"        to listOf("斜道", "斜坡", "ramp")
    )

    private val objectLabelMap: Map<String, String> = mapOf(
        "staircase" to "stairs",
        "stairs"    to "stairs",
        "elevator"  to "elevator",
        "cone"      to "construction",
        "barrier"   to "barrier",
        "person"    to "construction" // heuristic near signage
    )

    /** Ordered by confidence: first tag is Top-1. */
    fun suggestTags(objectLabels: List<String>, texts: List<String>): List<String> {
        val scored = mutableMapOf<String, Int>()

        objectLabels.forEach { label ->
            objectLabelMap[label.lowercase()]?.let { scored.merge(it, 2, Int::plus) }
        }

        val combinedText = texts.joinToString(" ").lowercase()
        textKeywords.forEach { (tag, keywords) ->
            if (keywords.any { combinedText.contains(it.lowercase()) }) {
                scored.merge(tag, 3, Int::plus) // text hits weighted higher
            }
        }

        return scored.entries
            .sortedByDescending { it.value }
            .map { it.key }
    }
}