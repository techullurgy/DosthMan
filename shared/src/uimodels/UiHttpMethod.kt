package com.techullurgy.dosthman.shared.uimodels

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.techullurgy.dosthman.shared.theme.LocalDosthManColors

enum class UiHttpMethod {
    Get, Post, Put, Patch, Delete, Head, Options
}

/** Accent colour for this method, tuned for contrast in the current (light or dark) theme. */
@Composable
fun UiHttpMethod.accent(): Color {
    val colors = LocalDosthManColors.current
    return when (this) {
        UiHttpMethod.Get -> colors.methodGet
        UiHttpMethod.Post -> colors.methodPost
        UiHttpMethod.Put -> colors.methodPut
        UiHttpMethod.Patch -> colors.methodPatch
        UiHttpMethod.Delete -> colors.methodDelete
        UiHttpMethod.Head -> colors.methodHead
        UiHttpMethod.Options -> colors.methodOptions
    }
}
