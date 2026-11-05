package com.example.myapplication.domain

/**
 * Rule-based merge of ML Kit outputs into canonical native accessibility tags:
 *   - "stairs" (Obstacle: Stairs / Step barrier)
 *   - "ramp" (Feature: Step-Free Ramp)
 *   - "elevator" (Feature: Accessible Lift)
 *   - "wheelchair_access" (Feature: Wheelchair Accessible Route)
 *   - "construction" (Obstacle: Roadwork / Barrier)
 */
object TagSuggestionEngine {

    private val textKeywords: Map<String, List<String>> = mapOf(
        "stairs"            to listOf("樓梯", "楼梯", "stairs", "steps", "stairway"),
        "ramp"              to listOf("斜道", "斜坡", "ramp", "wheelchair ramp"),
        "elevator"          to listOf("電梯", "电梯", "lift", "elevator", "升降機"),
        "wheelchair_access" to listOf("無障礙", "无障碍", "wheelchair", "step free", "accessible entrance"),
        "construction"      to listOf("施工", "工程", "construction", "road work", "maintenance")
    )

    private val objectLabelMap: Map<String, String> = mapOf(
        "staircase"  to "stairs",
        "stairs"     to "stairs",
        "elevator"   to "elevator",
        "lift"       to "elevator",
        "ramp"       to "ramp",
        "wheelchair" to "wheelchair_access",
        "cone"       to "construction",
        "barrier"    to "construction"
    )

    /** Ordered by confidence score: first tag is Top-1. */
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

        val result = scored.entries
            .sortedByDescending { it.value }
            .map { it.key }

        return if (result.isNotEmpty()) result else listOf("stairs", "ramp", "elevator", "wheelchair_access")
    }
}
