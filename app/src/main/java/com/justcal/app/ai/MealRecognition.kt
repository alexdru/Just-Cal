package com.justcal.app.ai

import com.justcal.app.domain.RecognitionDraft
import kotlinx.serialization.json.*

/** Name-only aid. No photo-derived weights, calories, or per-100-g estimates are accepted. */
object MealRecognition {
    const val PROFILE_VERSION = "meal-name-v3"
    const val PROMPT = "Inspect the entire photo, including every panel of a collage, before naming any food. If there are multiple distinct foods that do not form one prepared dish, even if one is prominent, return {\"isFood\":true,\"singleDish\":false,\"name\":null}. An apple beside a banana is an example of multiple separate foods. Slices of the same prepared dish, such as pizza, count as one dish. If exactly one food or dish is clearly visible, set isFood and singleDish to true and supply only its short name. For non-food or unclear photos, return {\"isFood\":false,\"singleDish\":false,\"name\":null}. Return only the three JSON fields, without nutrition or weight."
    val schema = """
        {
          "type": "object",
          "additionalProperties": false,
          "required": ["isFood", "singleDish", "name"],
          "properties": {
            "isFood": {"type": "boolean"},
            "singleDish": {"type": "boolean"},
            "name": {"type": ["string", "null"], "maxLength": 120}
          }
        }
    """.trimIndent()

    data class Review(val draft: RecognitionDraft?, val raw: String, val failure: String?)

    /** Preserve rejected evidence without allowing it to become an editor prefill. */
    fun review(raw: String): Review = try {
        val draft = parse(raw)
        if (draft.name.isNullOrBlank()) Review(null, raw.take(2048), "MEAL_NO_SINGLE_FOOD")
        else Review(draft, raw.take(2048), null)
    } catch (_: Exception) {
        Review(null, raw.take(2048), "MEAL_INVALID_RESPONSE")
    }

    fun parse(raw: String): RecognitionDraft {
        val trimmed = raw.trim()
        val text = if (trimmed.startsWith("```json\n") && trimmed.endsWith("\n```"))
            trimmed.removePrefix("```json\n").removeSuffix("\n```") else trimmed
        require(text.length <= 2048)
        val obj = Json.parseToJsonElement(text).jsonObject
        require(obj.keys == setOf("isFood", "singleDish", "name")) { "Unexpected meal fields" }
        fun flag(key: String): Boolean {
            val value = obj.getValue(key).jsonPrimitive
            require(!value.isString)
            return requireNotNull(value.booleanOrNull)
        }
        val isFood = flag("isFood")
        val single = flag("singleDish")
        val name = obj.getValue("name").let {
            if (it == JsonNull) null else it.jsonPrimitive.let { value ->
                require(value.isString)
                val name = value.content.trim()
                require(name.length in 2..120 && name.none(Char::isDigit) && name.none(Char::isISOControl))
                name
            }
        }
        require((isFood && single) || name == null) { "Uncertain meal must not supply a name" }
        // A model boolean cannot override explicit evidence of separate foods in its name.
        val compound = name?.let { Regex("""\b(?:and|with)\b|\sи\s|[,;+&/]""", RegexOption.IGNORE_CASE).containsMatchIn(it) } == true
        return RecognitionDraft(name = name.takeUnless { compound }, source = "MEAL_NAME_SUGGESTION", evidence = raw)
    }
}
