package com.techullurgy.dosthman.shared.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Colours that Material's scheme has no slot for: status feedback, readable brand text and the
 * HTTP method accents. Each has a dark and a light variant so contrast holds in both themes.
 */
@Immutable
class DosthManExtendedColors(
    val success: Color,
    val warning: Color,
    val info: Color,
    val danger: Color,
    /** Brand orange tuned to stay readable as small text on the surface tiers. */
    val brandText: Color,
    val methodGet: Color,
    val methodPost: Color,
    val methodPut: Color,
    val methodPatch: Color,
    val methodDelete: Color,
    val methodHead: Color,
    val methodOptions: Color,
)

val DosthManDarkExtendedColors = DosthManExtendedColors(
    success = DosthManSuccess,
    warning = DosthManWarning,
    info = DosthManInfo,
    danger = DosthManError,
    brandText = Color(0xFFFF7A3D),
    methodGet = Color(0xFF49DF95),
    methodPost = Color(0xFFFFB74D),
    methodPut = Color(0xFF64D2FF),
    methodPatch = Color(0xFF2DD4BF),
    methodDelete = Color(0xFFFF6B6B),
    methodHead = Color(0xFFC084FC),
    methodOptions = Color(0xFF818CF8),
)

val DosthManLightExtendedColors = DosthManExtendedColors(
    success = Color(0xFF0E7C45),
    warning = Color(0xFF9A5200),
    info = Color(0xFF0B6A96),
    danger = Color(0xFFBA1A1A),
    brandText = Color(0xFFC23C00),
    methodGet = Color(0xFF0E7C45),
    methodPost = Color(0xFF9A5B00),
    methodPut = Color(0xFF0B6A96),
    methodPatch = Color(0xFF0B7A6E),
    methodDelete = Color(0xFFC62828),
    methodHead = Color(0xFF7B3FC4),
    methodOptions = Color(0xFF4A55D6),
)

val LocalDosthManColors = staticCompositionLocalOf { DosthManDarkExtendedColors }
