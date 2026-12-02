package com.example.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

object RichTextCodec {

    fun encode(data: RichDocumentData): String {
        val root = JSONObject()
        val spansArr = JSONArray()
        data.spans.forEach { span ->
            spansArr.put(
                JSONObject().apply {
                    put("s", span.start)
                    put("e", span.end)
                    if (span.bold) put("b", true)
                    if (span.italic) put("i", true)
                    if (span.underline) put("u", true)
                    span.textColorHex?.let { put("tc", it) }
                    span.highlightColorHex?.let { put("hc", it) }
                }
            )
        }
        val paraArr = JSONArray()
        data.paragraphs.forEach { p ->
            paraArr.put(
                JSONObject().apply {
                    put("idx", p.paragraphIndex)
                    put("h", p.heading.name)
                    put("a", p.alignment.name)
                    put("l", p.listType.name)
                    put("in", p.indentLevel)
                }
            )
        }
        root.put("spans", spansArr)
        root.put("paragraphs", paraArr)
        return root.toString()
    }

    fun decode(json: String?): RichDocumentData {
        if (json.isNullOrBlank() || json == "{}") return RichDocumentData()
        return try {
            val root = JSONObject(json)
            val spans = mutableListOf<TextSpanStyle>()
            val spansArr = root.optJSONArray("spans")
            if (spansArr != null) {
                for (i in 0 until spansArr.length()) {
                    val o = spansArr.getJSONObject(i)
                    val s = o.optInt("s", 0)
                    val e = o.optInt("e", 0)
                    if (e > s) {
                        spans.add(
                            TextSpanStyle(
                                start = s,
                                end = e,
                                bold = o.optBoolean("b", false),
                                italic = o.optBoolean("i", false),
                                underline = o.optBoolean("u", false),
                                textColorHex = if (o.has("tc")) o.optString("tc") else null,
                                highlightColorHex = if (o.has("hc")) o.optString("hc") else null
                            )
                        )
                    }
                }
            }
            val paragraphs = mutableListOf<ParagraphStyleMeta>()
            val paraArr = root.optJSONArray("paragraphs")
            if (paraArr != null) {
                for (i in 0 until paraArr.length()) {
                    val o = paraArr.getJSONObject(i)
                    paragraphs.add(
                        ParagraphStyleMeta(
                            paragraphIndex = o.optInt("idx", 0),
                            heading = runCatching { HeadingLevel.valueOf(o.optString("h", "BODY")) }
                                .getOrDefault(HeadingLevel.BODY),
                            alignment = runCatching { TextAlignMode.valueOf(o.optString("a", "LEFT")) }
                                .getOrDefault(TextAlignMode.LEFT),
                            listType = runCatching { ListStyleType.valueOf(o.optString("l", "NONE")) }
                                .getOrDefault(ListStyleType.NONE),
                            indentLevel = o.optInt("in", 0).coerceIn(0, 4)
                        )
                    )
                }
            }
            RichDocumentData(spans = spans, paragraphs = paragraphs)
        } catch (_: Exception) {
            RichDocumentData()
        }
    }

    fun buildAnnotatedString(
        text: String,
        richData: RichDocumentData,
        baseFontSizeSp: Int
    ): AnnotatedString {
        return buildAnnotatedString {
            append(text)
            val length = text.length
            // Apply heading sizes per paragraph line
            val lines = text.split("\n")
            var cursor = 0
            lines.forEachIndexed { idx, line ->
                val lineEnd = (cursor + line.length).coerceAtMost(length)
                val meta = richData.paragraphs.find { it.paragraphIndex == idx }
                if (meta != null && lineEnd > cursor) {
                    val headingStyle = when (meta.heading) {
                        HeadingLevel.H1 -> SpanStyle(
                            fontSize = (baseFontSizeSp + 10).sp,
                            fontWeight = FontWeight.Bold
                        )
                        HeadingLevel.H2 -> SpanStyle(
                            fontSize = (baseFontSizeSp + 6).sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        HeadingLevel.H3 -> SpanStyle(
                            fontSize = (baseFontSizeSp + 3).sp,
                            fontWeight = FontWeight.Medium
                        )
                        HeadingLevel.BODY -> null
                    }
                    if (headingStyle != null) {
                        addStyle(headingStyle, cursor, lineEnd)
                    }
                }
                cursor = lineEnd + 1
            }

            // Apply inline span styles
            richData.spans.forEach { span ->
                val s = span.start.coerceIn(0, length)
                val e = span.end.coerceIn(0, length)
                if (e > s) {
                    val fg = parseHexColor(span.textColorHex)
                    val bg = parseHexColor(span.highlightColorHex)
                    addStyle(
                        SpanStyle(
                            fontWeight = if (span.bold) FontWeight.Bold else null,
                            fontStyle = if (span.italic) FontStyle.Italic else null,
                            textDecoration = if (span.underline) TextDecoration.Underline else null,
                            color = fg ?: Color.Unspecified,
                            background = bg ?: Color.Unspecified
                        ),
                        start = s,
                        end = e
                    )
                }
            }
        }
    }

    fun parseHexColor(hex: String?): Color? {
        if (hex.isNullOrBlank()) return null
        return try {
            val cleaned = hex.removePrefix("#")
            val value = cleaned.toLong(16)
            when (cleaned.length) {
                6 -> Color(value or 0xFF000000L)
                8 -> Color(value)
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun countWords(text: String): Long {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0L
        return trimmed.split(Regex("\\s+")).count { it.isNotBlank() }.toLong()
    }

    fun countSyllablesInWord(rawWord: String): Int {
        val word = rawWord.lowercase().replace(Regex("[^a-z]"), "")
        if (word.isEmpty()) return 0
        if (word.length <= 3) return 1
        val cleaned = word
            .replace(Regex("(?:[^laeiouy]es|ed|[^laeiouy]e)$"), "")
            .replace(Regex("^y"), "")
        val matches = Regex("[aeiouy]{1,2}").findAll(cleaned).count()
        return matches.coerceAtLeast(1)
    }

    fun countSyllablesInLine(line: String): Int {
        return line.split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .sumOf { countSyllablesInWord(it) }
    }

    /**
     * Adjusts span ranges cleanly when the user edits plain text so formatting stays aligned.
     */
    fun adjustSpansForTextEdit(
        spans: List<TextSpanStyle>,
        oldText: String,
        newText: String
    ): List<TextSpanStyle> {
        if (oldText == newText) return spans
        var prefix = 0
        val minLen = minOf(oldText.length, newText.length)
        while (prefix < minLen && oldText[prefix] == newText[prefix]) {
            prefix++
        }
        var oldSuffix = oldText.length
        var newSuffix = newText.length
        while (oldSuffix > prefix && newSuffix > prefix && oldText[oldSuffix - 1] == newText[newSuffix - 1]) {
            oldSuffix--
            newSuffix--
        }
        val delta = newText.length - oldText.length
        return spans.mapNotNull { span ->
            val s = when {
                span.start <= prefix -> span.start
                span.start >= oldSuffix -> (span.start + delta).coerceAtLeast(prefix)
                else -> prefix
            }
            val e = when {
                span.end <= prefix -> span.end
                span.end >= oldSuffix -> (span.end + delta).coerceAtLeast(s)
                else -> (prefix + (newSuffix - prefix)).coerceAtLeast(s)
            }
            val clampedS = s.coerceIn(0, newText.length)
            val clampedE = e.coerceIn(0, newText.length)
            if (clampedE > clampedS) span.copy(start = clampedS, end = clampedE) else null
        }
    }
}
