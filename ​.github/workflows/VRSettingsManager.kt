package com.nedal.vrcinema

import android.content.Context
import kotlin.math.max

 data class VRSettings(
    var distortionK1: Float = -0.12f,
    var distortionK2: Float = 0.03f,
    var screenScale: Float = 0.92f,
    var screenDistance: Float = 1.0f,
    var horizontalShift: Float = 0f,
    var subtitleSize: Float = 1.0f,
    var subtitleHeight: Float = 0.80f,
    var subtitleOffsetMs: Long = 0L,
    var profile: String = "Default"
)

class VRSettingsManager(context: Context) {
    private val prefs = context.getSharedPreferences("vr_cinema_settings", Context.MODE_PRIVATE)
    private fun key(name: String, profile: String) = "${profile}_$name"
    fun load(profile: String = currentProfile()): VRSettings = VRSettings(
        prefs.getFloat(key("k1", profile), -0.12f), prefs.getFloat(key("k2", profile), 0.03f),
        prefs.getFloat(key("scale", profile), 0.92f), prefs.getFloat(key("distance", profile), 1f),
        prefs.getFloat(key("shift", profile), 0f), prefs.getFloat(key("subSize", profile), 1f),
        prefs.getFloat(key("subHeight", profile), 0.80f), prefs.getLong(key("subOffset", profile), 0L), profile
    )
    fun save(s: VRSettings) { prefs.edit().putFloat(key("k1", s.profile), s.distortionK1).putFloat(key("k2", s.profile), s.distortionK2).putFloat(key("scale", s.profile), s.screenScale).putFloat(key("distance", s.profile), s.screenDistance).putFloat(key("shift", s.profile), s.horizontalShift).putFloat(key("subSize", s.profile), s.subtitleSize).putFloat(key("subHeight", s.profile), s.subtitleHeight).putLong(key("subOffset", s.profile), s.subtitleOffsetMs).apply() }
    fun profiles(): Set<String> = prefs.getStringSet("profiles", setOf("Default")) ?: setOf("Default")
    fun addProfile(name: String) { val n = name.trim().ifEmpty { "Default" }; prefs.edit().putStringSet("profiles", profiles() + n).putString("active_profile", n).apply() }
    fun currentProfile(): String = prefs.getString("active_profile", "Default") ?: "Default"
    fun setCurrentProfile(name: String) { prefs.edit().putString("active_profile", name).apply() }
}
