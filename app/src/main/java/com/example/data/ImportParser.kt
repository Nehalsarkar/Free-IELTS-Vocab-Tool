package com.example.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Multi-format parser supporting:
 * 1. JSON array of objects (word/term, pos/type, definition/meaning, example/sentence, category, ipa)
 * 2. Pipe/Tab separated: word | pos | definition | example | category
 * 3. Category headers: "Category 7: Economics"
 * 4. Dash format: "word (pos) - definition"
 * 5. Simple plain word list (one term per line)
 */
object ImportParser {
  fun parse(
    rawText: String,
    defaultCategoryName: String,
    nextCategoryIndex: Int,
  ): List<VocabWord> {
    val trimmed = rawText.trim()
    if (trimmed.isEmpty()) return emptyList()

    if (trimmed.startsWith("[")) {
      runCatching {
        return parseJsonArray(trimmed, defaultCategoryName, nextCategoryIndex)
      }
    }

    val results = mutableListOf<VocabWord>()
    var activeCategoryName = defaultCategoryName.ifBlank { "Custom Pack" }.take(100)
    var activeCategoryIndex = nextCategoryIndex.coerceIn(1, 1000)
    val seenCategories = mutableMapOf(activeCategoryName.lowercase() to activeCategoryIndex)
    var nextCat = (nextCategoryIndex + 1).coerceIn(1, 1000)

    val headerRegex = Regex("""^(?:category|cat)\s*(\d+)?\s*[:\-–—]\s*(.+)$""", RegexOption.IGNORE_CASE)
    val dashWithPosRegex = Regex("""^([A-Za-z][A-Za-z0-9\-\s']{0,40}?)\s*\(([^)]+)\)\s*[:\-–—]\s*(.+)$""")
    val dashSimpleRegex = Regex("""^([A-Za-z][A-Za-z0-9\-']{0,35})\s*[:\-–—]\s*(.+)$""")

    trimmed.lines().forEach { rawLine ->
      val line = rawLine.trim().removePrefix("- ").removePrefix("* ").removePrefix("• ").trim()
      if (line.isBlank()) return@forEach

      val headerMatch = headerRegex.matchEntire(line)
      if (headerMatch != null) {
        val parsedNum = headerMatch.groupValues[1].toIntOrNull()?.coerceIn(1, 1000)
        val parsedName = headerMatch.groupValues[2].trim().take(100)
        if (parsedName.isNotEmpty()) {
          activeCategoryName = parsedName
          activeCategoryIndex =
            parsedNum
              ?: seenCategories.getOrPut(parsedName.lowercase()) { (nextCat++).coerceIn(1, 1000) }
          seenCategories[parsedName.lowercase()] = activeCategoryIndex
          return@forEach
        }
      }

      val cleaned = line.replace(Regex("""^\d+[.)]\s*"""), "").trim()
      if (cleaned.isBlank()) return@forEach

      if (cleaned.contains("|") || cleaned.contains("\t")) {
        val delimiter = if (cleaned.contains("|")) "|" else "\t"
        val parts = cleaned.split(delimiter).map { it.trim() }
        val word = parts.getOrNull(0).orEmpty().take(80)
        if (word.isNotBlank()) {
          val pos = normalizePos(parts.getOrNull(1).orEmpty().ifBlank { "n." })
          val def = parts.getOrNull(2).orEmpty().ifBlank { "Academic IELTS vocabulary term." }.take(500)
          val example = parts.getOrNull(3).orEmpty().ifBlank { "Using '$word' accurately elevates academic writing clarity." }.take(600)
          val catName = parts.getOrNull(4).orEmpty().ifBlank { activeCategoryName }.take(100)
          val catIdx = seenCategories.getOrPut(catName.lowercase()) {
            if (catName.equals(activeCategoryName, ignoreCase = true)) activeCategoryIndex else (nextCat++).coerceIn(1, 1000)
          }
          results += VocabWord(
            word = word,
            pos = pos,
            ipa = "",
            definition = def,
            example = example,
            categoryIndex = catIdx.toLong(),
            categoryName = catName,
            custom = true,
          )
        }
        return@forEach
      }

      val posMatch = dashWithPosRegex.matchEntire(cleaned)
      if (posMatch != null) {
        val word = posMatch.groupValues[1].trim().take(80)
        val pos = normalizePos(posMatch.groupValues[2].trim())
        val def = posMatch.groupValues[3].trim().take(500)
        results += VocabWord(
          word = word,
          pos = pos,
          ipa = "",
          definition = def,
          example = "Try crafting an IELTS sentence using \"$word\" in context.",
          categoryIndex = activeCategoryIndex.toLong(),
          categoryName = activeCategoryName,
          custom = true,
        )
        return@forEach
      }

      val simpleDashMatch = dashSimpleRegex.matchEntire(cleaned)
      if (simpleDashMatch != null) {
        val word = simpleDashMatch.groupValues[1].trim().take(80)
        val def = simpleDashMatch.groupValues[2].trim().take(500)
        results += VocabWord(
          word = word,
          pos = "n.",
          ipa = "",
          definition = def,
          example = "Try crafting an IELTS sentence using \"$word\" in context.",
          categoryIndex = activeCategoryIndex.toLong(),
          categoryName = activeCategoryName,
          custom = true,
        )
        return@forEach
      }

      if (cleaned.length <= 42 && cleaned.split(Regex("\\s+")).size <= 4) {
        results += VocabWord(
          word = cleaned.take(80),
          pos = "n.",
          ipa = "",
          definition = "Custom imported IELTS term. Practice spelling or audio anytime.",
          example = "In academic discourse, \"$cleaned\" should be applied precisely.",
          categoryIndex = activeCategoryIndex.toLong(),
          categoryName = activeCategoryName,
          custom = true,
        )
      }
    }

    return results
  }

  private fun parseJsonArray(
    json: String,
    defaultCategoryName: String,
    nextCategoryIndex: Int,
  ): List<VocabWord> {
    val array = JSONArray(json)
    val list = mutableListOf<VocabWord>()
    val seenCats = mutableMapOf<String, Int>()
    var nextCat = nextCategoryIndex.coerceIn(1, 1000)

    for (i in 0 until array.length()) {
      val obj: JSONObject = array.optJSONObject(i) ?: continue
      val word = obj.optString("word").ifBlank { obj.optString("term") }.trim().take(80)
      if (word.isBlank()) continue
      val pos = normalizePos(obj.optString("pos").ifBlank { obj.optString("type").ifBlank { "n." } })
      val ipa = obj.optString("ipa").ifBlank { obj.optString("phonetic") }.trim().take(120)
      val def = obj.optString("definition").ifBlank { obj.optString("meaning").ifBlank { "Academic vocabulary term." } }.trim().take(500)
      val example = obj.optString("example").ifBlank { obj.optString("sentence").ifBlank { "Use \"$word\" in an academic context." } }.trim().take(600)
      val collocations = obj.optString("collocations").trim().take(300)
      val catName = obj.optString("category").ifBlank { defaultCategoryName.ifBlank { "Imported Pack" } }.trim().take(100)
      val rawIndex = obj.optInt("categoryIndex", 0)
      val catIndex = if (rawIndex in 1..1000) rawIndex else seenCats.getOrPut(catName.lowercase()) { (nextCat++).coerceIn(1, 1000) }

      list += VocabWord(
        word = word,
        pos = pos,
        ipa = ipa,
        definition = def,
        example = example,
        collocations = collocations,
        categoryIndex = catIndex.toLong(),
        categoryName = catName,
        custom = true,
      )
    }
    return list
  }

  fun normalizePos(raw: String): String {
    val clean = raw.lowercase().trim().removeSuffix(".")
    return when {
      clean.startsWith("v") -> "v."
      clean.startsWith("adj") -> "adj."
      clean.startsWith("adv") -> "adv."
      clean.startsWith("n") -> "n."
      clean.isNotBlank() -> "$clean."
      else -> "n."
    }
  }
}
