package com.techullurgy.dosthman.shared.screens.workspace.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techullurgy.dosthman.domain.HttpRequestPersistentStorage
import com.techullurgy.dosthman.shared.components.EditableText
import com.techullurgy.dosthman.shared.theme.DosthManPill
import com.techullurgy.dosthman.shared.theme.LocalDosthManColors
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/**
 * Horizontal strip of pill-shaped request tabs followed by a circular "+" button.
 */
@Composable
internal fun WorkspaceTabBar(
    openedTabs: List<String>,
    selectedTab: String?,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onAddTab: () -> Unit,
    modifier: Modifier = Modifier,
    initialTitles: Map<String, String?> = emptyMap(),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (openedTabs.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                openedTabs.forEach { tabKey ->
                    WorkspaceTabItem(
                        tabKey = tabKey,
                        isSelected = tabKey == selectedTab,
                        onSelectTab = onSelectTab,
                        onCloseTab = onCloseTab,
                        initialTitle = initialTitles[tabKey],
                    )
                }
            }
        } else {
            Box(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                Text(
                    text = "No open tabs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        // Circular tonal "+" button
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(DosthManPill)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .clickable(onClick = onAddTab),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "+",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = LocalDosthManColors.current.brandText,
            )
        }
    }
}

@Composable
private fun WorkspaceTabItem(
    tabKey: String,
    isSelected: Boolean,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    initialTitle: String? = null,
) {
    val storage = koinInject<HttpRequestPersistentStorage>()
    val coroutineScope = rememberCoroutineScope()
    val savedName by storage.savedRequestName(tabKey).collectAsState(initial = initialTitle)
    val tabTitle = savedName?.takeIf { it.isNotBlank() } ?: "Tab $tabKey"

    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .clip(DosthManPill)
            .background(containerColor)
            .border(
                width = 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                shape = DosthManPill,
            )
            .clickable { onSelectTab(tabKey) }
            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Accent dot marks the active tab
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(DosthManPill)
                .background(
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                ),
        )

        EditableText(
            text = tabTitle,
            onTextChange = { newName ->
                coroutineScope.launch {
                    storage.saveName(tabKey, newName)
                }
            },
            singleLine = true,
            overflow = TextOverflow.Ellipsis,
            textStyle = MaterialTheme.typography.labelLarge.copy(
                color = contentColor,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            modifier = Modifier,
        )

        // Close chip
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(DosthManPill)
                .clickable { onCloseTab(tabKey) },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "✕",
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.7f),
            )
        }
    }
}
