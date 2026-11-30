package com.nedal.vrcinema

import android.content.Context
import android.net.Uri
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.Charset
import java.util.Locale
import kotlin.math.max

data class SubtitleCue(val startMs: Long, val endMs: Long, val text: String)

class SubtitleParser {
    fun parse(context: Context, uri: Uri): List<SubtitleCue> {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return emptyList()
        val utf = bytes.toString(Charsets.UTF_8)
        val source = if (utf.contains('\uFFFD') || !utf.contains(Regex("[\\u0600-\\u06FF]"))) {
            try { bytes.toString(Charset.forName("windows-1256")) } catch (_: Exception) { utf }
        } else utf
        val lines = BufferedReader(InputStreamReader(source.byteInputStream(), Charsets.UTF_8)).readLines()
        val result = mutableListOf<SubtitleCue>(); var i = 0
        while (i < lines.size) {
            if (lines[i].trim().matches(Regex("\\d+"))) i++
            if (i >= lines.size) break
            val timing = Regex("(\\d{2}:\\d{2}:\\d{2}[,.]\\d{3})\\s*-->\\s*(\\d{2}:\\d{2}:\\d{2}[,.]\\d{3})").find(lines[i])
            if (timing == null) { i++; continue }
            val start = parseTime(timing.groupValues[1]); val end = parseTime(timing.groupValues[2]); i++
            val text = buildString { while (i < lines.size && lines[i].isNotBlank()) { if (isNotEmpty()) append('\n'); append(clean(lines[i])); i++ } }
            if (text.isNotBlank()) result += SubtitleCue(start, end, text)
            while (i < lines.size && lines[i].isBlank()) i++
        }
        return result
    }
    fun current(cues: List<SubtitleCue>, positionMs: Long, offsetMs: Long): String = cues.firstOrNull { positionMs + offsetMs in it.startMs..it.endMs }?.text ?: ""
    private fun parseTime(value: String): Long { val p = value.replace(',', '.').split(':', '.'); return (p[0].toLong()*3600000 + p[1].toLong()*60000 + p[2].toLong()*1000 + p[3].toLong()) }
    private fun clean(value: String) = value.replace(Regex("<[^>]*>"), "").replace("&nbsp;", " ").trim()
}
