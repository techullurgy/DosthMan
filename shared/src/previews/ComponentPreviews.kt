package com.techullurgy.dosthman.shared.previews

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.techullurgy.dosthman.shared.brand.DosthManLogo
import com.techullurgy.dosthman.shared.brand.SplashScreen
import com.techullurgy.dosthman.shared.screens.workspace.components.PillTabRow
import com.techullurgy.dosthman.shared.theme.DosthManPill
import com.techullurgy.dosthman.shared.theme.DosthManPrimary
import com.techullurgy.dosthman.shared.theme.DosthManPrimaryDeep
import com.techullurgy.dosthman.shared.theme.DosthManTheme
import com.techullurgy.dosthman.shared.theme.LocalDosthManColors
import com.techullurgy.dosthman.shared.uimodels.UiHttpMethod
import com.techullurgy.dosthman.shared.uimodels.accent

// ---- Tab row ---------------------------------------------------------------------------------

@Composable
private fun PillTabRowSample(darkTheme: Boolean) {
    DosthManTheme(darkTheme = darkTheme) {
        Column(Modifier.padding(16.dp)) {
            PillTabRow(
                labels = listOf("Params (2)", "Headers", "Body"),
                selectedIndex = 0,
                onSelect = {},
            )
        }
    }
}

@Preview
@Composable
fun PillTabRowPreview() = PillTabRowSample(darkTheme = true)

@Preview
@Composable
fun PillTabRowLightPreview() = PillTabRowSample(darkTheme = false)

// ---- Style sheet: surfaces, brand, method and status colours, controls ------------------------

@Composable
private fun StyleSheet(darkTheme: Boolean) {
    DosthManTheme(darkTheme = darkTheme) {
        val scheme = MaterialTheme.colorScheme
        val colors = LocalDosthManColors.current
        Column(
            modifier = Modifier.width(420.dp).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("DosthMan · ${if (darkTheme) "Dark" else "Light"}", style = MaterialTheme.typography.titleLarge)

            // Layered surface tiers inside a card
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "Lowest" to scheme.surfaceContainerLowest,
                    "Low" to scheme.surfaceContainerLow,
                    "Base" to scheme.surfaceContainer,
                    "High" to scheme.surfaceContainerHigh,
                    "Highest" to scheme.surfaceContainerHighest,
                ).forEach { (name, color) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(color)
                            .border(1.dp, scheme.outlineVariant, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(name, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    }
                }
            }

            // HTTP method badges
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                UiHttpMethod.entries.forEach { method ->
                    val accent = method.accent()
                    Box(
                        modifier = Modifier
                            .clip(DosthManPill)
                            .background(accent.copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = method.name.uppercase().take(4),
                            color = accent,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            // Status chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("200 OK" to colors.success, "301" to colors.info, "404" to colors.warning, "500" to colors.danger)
                    .forEach { (label, color) ->
                        Box(
                            modifier = Modifier
                                .clip(DosthManPill)
                                .background(color.copy(alpha = 0.16f))
                                .border(1.dp, color.copy(alpha = 0.5f), DosthManPill)
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        ) {
                            Text(label, color = color, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
            }

            // Controls
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = {}) { Text("Send") }
                FilledTonalButton(onClick = {}) { Text("Save") }
                OutlinedButton(onClick = {}) { Text("Cancel") }
            }
            OutlinedTextField(
                value = "https://api.example.com/users",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                shape = DosthManPill,
                singleLine = true,
            )
            Text(
                "Brand text on surface",
                color = colors.brandText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Preview
@Composable
fun StyleSheetDarkPreview() = StyleSheet(darkTheme = true)

@Preview
@Composable
fun StyleSheetLightPreview() = StyleSheet(darkTheme = false)

// ---- Brand: splash and hero orb ---------------------------------------------------------------

@Preview
@Composable
fun SplashScreenPreview() {
    Box(Modifier.size(width = 360.dp, height = 640.dp)) {
        SplashScreen()
    }
}

@Composable
private fun HeroOrbSample(darkTheme: Boolean) {
    DosthManTheme(darkTheme = darkTheme) {
        Box(Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(DosthManPrimary, DosthManPrimaryDeep)))
                    .border(1.dp, DosthManPrimary.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                DosthManLogo(size = 64.dp, color = Color.White)
            }
        }
    }
}

@Preview
@Composable
fun HeroOrbDarkPreview() = HeroOrbSample(darkTheme = true)

@Preview
@Composable
fun HeroOrbLightPreview() = HeroOrbSample(darkTheme = false)
