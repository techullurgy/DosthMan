package com.techullurgy.dosthman.shared.previews

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.techullurgy.dosthman.shared.screens.workspace.components.PillTabRow
import com.techullurgy.dosthman.shared.theme.DosthManTheme

@Preview
@Composable
fun PillTabRowPreview() {
    DosthManTheme {
        Column(Modifier.padding(16.dp)) {
            PillTabRow(
                labels = listOf("Params (2)", "Headers", "Body"),
                selectedIndex = 0,
                onSelect = {},
            )
        }
    }
}
