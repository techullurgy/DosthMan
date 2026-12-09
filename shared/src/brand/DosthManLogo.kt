package com.techullurgy.dosthman.shared.brand

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// The DosthMan mark: a "D" with a chevron inside. Path data is in a 100 x 100 box
// (same geometry as the supplied launcher icon), so it scales to any size.
private const val D_PATH = "M21 18H47A32 32 0 0 1 47 82H21Z M35 32H47A18 18 0 0 1 47 68H35Z"
private const val CHEVRON_PATH = "M45 40L55 50L45 60"
private const val VIEW_BOX = 100f

/** Draws the brand mark in [color] (white on the brand orange by default). */
@Composable
fun DosthManLogo(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
) {
    val dPath = remember { PathParser().parsePathString(D_PATH).toPath().apply { fillType = PathFillType.EvenOdd } }
    val chevronPath = remember { PathParser().parsePathString(CHEVRON_PATH).toPath() }

    Canvas(modifier) {
        val factor = minOf(size.width, size.height) / VIEW_BOX
        scale(scaleX = factor, scaleY = factor, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            drawPath(dPath, color)
            drawPath(
                chevronPath,
                color,
                style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

@Composable
fun DosthManLogo(size: Dp, modifier: Modifier = Modifier, color: Color = Color.White) {
    DosthManLogo(modifier = modifier.size(size), color = color)
}
