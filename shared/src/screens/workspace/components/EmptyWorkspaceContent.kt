package com.techullurgy.dosthman.shared.screens.workspace.components

import com.techullurgy.dosthman.shared.theme.LocalDosthManColors
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.dosthman.shared.brand.DosthManLogo
import com.techullurgy.dosthman.shared.screens.workspace.viewmodels.EmptyWorkspaceViewModel
import com.techullurgy.dosthman.shared.theme.DosthManPill
import com.techullurgy.dosthman.shared.theme.DosthManPrimaryDeep
import com.techullurgy.dosthman.domain.models.SavedHttpRequest
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun EmptyWorkspaceContent(
    onNewRequest: () -> Unit,
    onOpenRequest: (String) -> Unit = {},
    onToggleSidebar: (() -> Unit)? = null,
    showSavedRequests: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<EmptyWorkspaceViewModel>()

    EmptyWorkspaceBody(
        savedRequests = viewModel.savedRequests,
        onNewRequest = onNewRequest,
        onOpenRequest = onOpenRequest,
        onToggleSidebar = onToggleSidebar,
        showSavedRequests = showSavedRequests,
        modifier = modifier,
    )
}

/** Stateless body of [EmptyWorkspaceContent]; [savedRequests] comes from the view model. */
@Composable
internal fun EmptyWorkspaceBody(
    savedRequests: List<SavedHttpRequest>,
    onNewRequest: () -> Unit,
    onOpenRequest: (String) -> Unit = {},
    onToggleSidebar: (() -> Unit)? = null,
    showSavedRequests: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.10f), Color.Transparent),
                    radius = 900f,
                )
            ),
    ) {
        if (onToggleSidebar != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable(onClick = onToggleSidebar),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "☰",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
        ) {
            // Glowing hero orb
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(primary, DosthManPrimaryDeep),
                        )
                    )
                    .border(1.dp, primary.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                DosthManLogo(size = 64.dp)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "No request selected",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Create a new request or pick one from your collection.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onNewRequest,
                    shape = DosthManPill,
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                ) {
                    Text("New Request", fontWeight = FontWeight.Bold)
                }
                if (onToggleSidebar != null) {
                    OutlinedButton(
                        onClick = onToggleSidebar,
                        shape = DosthManPill,
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                    ) {
                        Text("View Requests")
                    }
                }
            }

            if (showSavedRequests && savedRequests.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "SAVED REQUESTS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = LocalDosthManColors.current.brandText,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    items(savedRequests) { saved ->
                        val label = saved.name?.takeIf { it.isNotBlank() }
                            ?: saved.request.url.ifBlank { "Untitled" }
                        Column(
                            modifier = Modifier
                                .width(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    RoundedCornerShape(16.dp),
                                )
                                .clickable { onOpenRequest(saved.requestKey) }
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(DosthManPill)
                                    .background(primary.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = saved.request.method.name.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = primary,
                                )
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = saved.request.url.ifBlank { "No URL" },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                    }
                }
            }
        }
    }
}
