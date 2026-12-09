package com.techullurgy.dosthman.shared.screens.workspace.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techullurgy.dosthman.shared.modifiers.preserveFocusOnTapBounds
import com.techullurgy.dosthman.shared.theme.DosthManPill
import com.techullurgy.dosthman.shared.uimodels.EditableHttpRequest
import com.techullurgy.dosthman.shared.uimodels.UiHttpMethod
import com.techullurgy.dosthman.shared.uimodels.accent

/**
 * Floating "command bar" holding the method selector, URL field, and Save / Send actions.
 */
@Composable
internal fun WorkspaceUrlBar(
    editableHttpRequest: EditableHttpRequest,
    isSending: Boolean,
    isSaveable: Boolean,
    onSend: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var methodExpanded by remember { mutableStateOf(false) }
    val methodColor = editableHttpRequest.method.accent()

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(22.dp),
            )
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Method pill with dropdown
        Box {
            Box(
                modifier = Modifier
                    .clip(DosthManPill)
                    .background(methodColor.copy(alpha = 0.16f))
                    .border(1.dp, methodColor.copy(alpha = 0.45f), DosthManPill)
                    .clickable { methodExpanded = true }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = editableHttpRequest.method.name.uppercase(),
                        color = methodColor,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = "  ▾",
                        color = methodColor.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            DropdownMenu(
                expanded = methodExpanded,
                onDismissRequest = { methodExpanded = false },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                UiHttpMethod.entries.forEach { method ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = method.name.uppercase(),
                                color = method.accent(),
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        onClick = {
                            editableHttpRequest.method = method
                            methodExpanded = false
                        },
                    )
                }
            }
        }

        // URL field (borderless inside the bar)
        OutlinedTextField(
            state = editableHttpRequest.url,
            placeholder = {
                Text(
                    "https://api.example.com/v1/resource",
                    color = MaterialTheme.colorScheme.outline,
                )
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = DosthManPill,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                cursorColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
                .weight(1f)
                .preserveFocusOnTapBounds(),
        )

        // Save (tonal)
        FilledTonalButton(
            onClick = onSave,
            enabled = isSaveable,
            shape = DosthManPill,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Text("Save", fontWeight = FontWeight.SemiBold)
        }

        // Send (primary)
        Button(
            onClick = onSend,
            enabled = !isSending,
            shape = DosthManPill,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 22.dp, vertical = 10.dp),
        ) {
            if (isSending) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text("Send", fontWeight = FontWeight.Bold)
            }
        }
    }
}
