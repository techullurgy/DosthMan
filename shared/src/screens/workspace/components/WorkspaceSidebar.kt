package com.techullurgy.dosthman.shared.screens.workspace.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.dosthman.domain.HttpRequestPersistentStorage
import com.techullurgy.dosthman.domain.models.SavedHttpRequest
import com.techullurgy.dosthman.shared.HttpRequestDraftStore
import com.techullurgy.dosthman.shared.theme.DosthManPill
import com.techullurgy.dosthman.shared.theme.LocalDosthManColors
import com.techullurgy.dosthman.shared.screens.workspace.core.LocalRequestsTabsSynchronizer
import com.techullurgy.dosthman.shared.uimodels.UiHttpMethod
import com.techullurgy.dosthman.shared.uimodels.accent
import com.techullurgy.dosthman.shared.uimodels.toUiHttpRequest
import org.koin.compose.koinInject
import kotlin.time.Clock

@Composable
internal fun WorkspaceSidebar(
    modifier: Modifier = Modifier,
    onCloseTab: ((String) -> Unit)? = null,
    onSelectTabOverride: ((String) -> Unit)? = null,
) {
    val storage = koinInject<HttpRequestPersistentStorage>()
    val savedRequests by storage.allSavedRequests().collectAsState(initial = emptyList())

    WorkspaceSidebarContent(
        savedRequests = savedRequests,
        modifier = modifier,
        onCloseTab = onCloseTab,
        onSelectTabOverride = onSelectTabOverride,
    )
}

/** Stateless body of [WorkspaceSidebar]; [savedRequests] is collected by the wrapper. */
@Composable
internal fun WorkspaceSidebarContent(
    savedRequests: List<SavedHttpRequest>,
    modifier: Modifier = Modifier,
    onCloseTab: ((String) -> Unit)? = null,
    onSelectTabOverride: ((String) -> Unit)? = null,
) {
    val requestsTabsSynchronizer = LocalRequestsTabsSynchronizer.current

    val openedTabs = requestsTabsSynchronizer.openedTabs
    val selectedTab = requestsTabsSynchronizer.selectedTab

    val handleSelectTab: (String) -> Unit = { key ->
        if (onSelectTabOverride != null) {
            onSelectTabOverride(key)
        } else {
            requestsTabsSynchronizer.openTab(key)
        }
    }

    val onNewRequest = {
        val newKey = "${Clock.System.now().toEpochMilliseconds()}"
        handleSelectTab(newKey)
    }

    val draftStore = koinInject<HttpRequestDraftStore>()

    val savedMap = remember(savedRequests) { savedRequests.associateBy { it.requestKey } }

    val currentOpenTabs = openedTabs.toList()
    val unOpenedSavedRequests = savedRequests.filter { it.requestKey !in currentOpenTabs }

    var searchQuery by remember { mutableStateOf("") }

    val matchesFilter: (String, SavedHttpRequest?) -> Boolean = { key, saved ->
        if (searchQuery.isBlank()) {
            true
        } else {
            val draft = draftStore.drafts[key]
            val method = draft?.method ?: saved?.request?.toUiHttpRequest()?.method ?: UiHttpMethod.Get
            val url = draft?.url?.text?.toString() ?: saved?.request?.url ?: ""
            val name = saved?.name
            val displayName = name?.takeIf { it.isNotBlank() } ?: url.ifBlank { "Untitled Request" }

            displayName.contains(searchQuery, ignoreCase = true) ||
                url.contains(searchQuery, ignoreCase = true) ||
                method.name.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredOpenedTabs = currentOpenTabs.filter { matchesFilter(it, savedMap[it]) }
    val filteredUnOpenedSavedRequests = unOpenedSavedRequests.filter { matchesFilter(it.requestKey, it) }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        // Sidebar Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "Requests",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${savedRequests.size} saved",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
            // Circular accent "+" button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onNewRequest),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }

        // Search Filter
        if (currentOpenTabs.isNotEmpty() || unOpenedSavedRequests.isNotEmpty()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search requests...",
                        style = MaterialTheme.typography.bodySmall,
                    )
                },
                leadingIcon = {
                    Text(
                        text = "⌕",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.outline,
                    )
                },
                singleLine = true,
                shape = DosthManPill,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        Spacer(Modifier.height(4.dp))

        if (filteredOpenedTabs.isEmpty() && filteredUnOpenedSavedRequests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (currentOpenTabs.isEmpty() && unOpenedSavedRequests.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "No requests",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Click + to create a request",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }
                } else {
                    Text(
                        text = "No matches found",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 4.dp),
            ) {
                // Section 1: Opened Tabs
                if (filteredOpenedTabs.isNotEmpty()) {
                    item(key = "header_opened_tabs") {
                        Text(
                            text = "OPENED TABS · ${filteredOpenedTabs.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = LocalDosthManColors.current.brandText,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }

                    items(filteredOpenedTabs, key = { "opened_$it" }) { key ->
                        SidebarRequestItem(
                            requestKey = key,
                            isSelected = key == selectedTab,
                            isSaved = key in savedMap,
                            isOpened = true,
                            savedRequest = savedMap[key],
                            onClick = { handleSelectTab(key) },
                            onClose = onCloseTab?.let { close -> { close(key) } },
                        )
                    }
                }

                // Section 2: UnOpened Saved Tabs
                if (filteredUnOpenedSavedRequests.isNotEmpty()) {
                    item(key = "header_saved_tabs") {
                        Text(
                            text = "SAVED REQUESTS · ${filteredUnOpenedSavedRequests.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.outline,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }

                    items(filteredUnOpenedSavedRequests, key = { "saved_${it.requestKey}" }) { saved ->
                        SidebarRequestItem(
                            requestKey = saved.requestKey,
                            isSelected = saved.requestKey == selectedTab,
                            isSaved = true,
                            isOpened = false,
                            savedRequest = saved,
                            onClick = { handleSelectTab(saved.requestKey) },
                            onClose = null,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarRequestItem(
    requestKey: String,
    isSelected: Boolean,
    isSaved: Boolean,
    isOpened: Boolean,
    savedRequest: SavedHttpRequest?,
    onClick: () -> Unit,
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val storage = koinInject<HttpRequestPersistentStorage>()
    val draftStore = koinInject<HttpRequestDraftStore>()

    val savedName by storage.savedRequestName(requestKey).collectAsState(initial = savedRequest?.name)
    val draft = draftStore.drafts[requestKey]

    val savedUi = savedRequest?.request?.toUiHttpRequest()
    val method = draft?.method ?: savedUi?.method ?: UiHttpMethod.Get
    val url = draft?.url?.text?.toString() ?: savedRequest?.request?.url ?: ""
    val name = savedName?.takeIf { it.isNotBlank() } ?: savedRequest?.name
    val displayName = name?.takeIf { it.isNotBlank() } ?: url.ifBlank { "Untitled Request" }

    // Check if the tab has unsaved changes:
    // 1. Never saved (not in persistent storage)
    // 2. Saved, but draft exists and differs from persistent storage
    val isUnsaved = remember(isSaved, draft, savedUi) {
        if (!isSaved) {
            true
        } else if (draft != null && savedUi != null) {
            !draft.matches(savedUi)
        } else {
            false
        }
    }

    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.surfaceContainerHighest
    } else {
        Color.Transparent
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Selected accent bar
        Box(
            modifier = Modifier
                .padding(start = 4.dp)
                .width(3.dp)
                .height(28.dp)
                .clip(DosthManPill)
                .background(if (isSelected) method.accent() else Color.Transparent),
        )

        Spacer(Modifier.width(8.dp))

        // Method Badge (pill)
        Box(
            modifier = Modifier
                .width(56.dp)
                .clip(DosthManPill)
                .background(method.accent().copy(alpha = 0.16f))
                .padding(vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = method.name.uppercase(),
                color = method.accent(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        // Request Name & URL
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )

                // Unsaved indicator dot
                if (isUnsaved) {
                    Box(
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .size(7.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                    )
                }

                if (!isSaved) {
                    Text(
                        text = "Draft",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
            if (name?.isNotBlank() == true && url.isNotBlank()) {
                Text(
                    text = url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Close button for opened tabs
        if (isOpened && onClose != null) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(24.dp),
            ) {
                Text(
                    text = "✕",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
