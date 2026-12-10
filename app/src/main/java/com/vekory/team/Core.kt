package com.vekory.team

import androidx.compose.ui.graphics.Color

data class VkTheme(val name: String, val top: Color, val bottom: Color, val dark: Boolean, val pro: Boolean = false)

val themes = listOf(
    VkTheme("السماء الصافية", Color(0xFFE0F7FA), Color(0xFF81D4FA), false),
    VkTheme("المحيط العميق", Color(0xFF0A192F), Color(0xFF112240), true),
    VkTheme("الجليد الفضي", Color(0xFFF5F7FA), Color(0xFFC3CFE2), false),
    VkTheme("الشفق القطبي (Pro)", Color(0xFF003B46), Color(0xFF07889B), true, true),
    VkTheme("الذهبي الليلي (Pro)", Color(0xFF0B0B0B), Color(0xFF3A2F0B), true, true)
)

object Storage {
    const val QUOTA = 10L * 1024 * 1024 * 1024
    private const val FREE_FILE = 250L * 1024 * 1024
    private const val PRO_FILE = 2L * 1024 * 1024 * 1024

    // The quota applies to Pro users too
    fun check(used: Long, size: Long, pro: Boolean): String = when {
        size > (if (pro) PRO_FILE else FREE_FILE) -> "الملف أكبر من الحد المسموح"
        used + size > QUOTA -> "المساحة لا تكفي"
        else -> "الملف ضمن الحدود (الرفع لم يُربط بعد)"
    }
}
