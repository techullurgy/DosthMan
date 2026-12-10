package com.techullurgy.dosthman.shared.screens.workspace.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techullurgy.dosthman.domain.models.ContentType
import com.techullurgy.dosthman.shared.screens.workspace.components.PillTabRow
import com.techullurgy.dosthman.shared.screens.workspace.viewmodels.HttpResponseSectionViewModel
import com.techullurgy.dosthman.shared.theme.DosthManPill
import com.techullurgy.dosthman.shared.theme.LocalDosthManColors
import com.techullurgy.dosthman.shared.uimodels.UiHttpResponse
import com.techullurgy.dosthman.shared.uimodels.UiHttpStatusCode

internal enum class ResponseTab(val label: String) {
    Body("Body"),
    ResponseHeaders("Headers"),
    RequestHeaders("Request Headers"),
}

@Composable
internal fun ResponseSection(
    viewModel: HttpResponseSectionViewModel,
    modifier: Modifier = Modifier,
) {
    ResponseSectionContent(
        response = viewModel.response,
        modifier = modifier,
    )
}

/** Stateless body of [ResponseSection]: empty, failure or data state for [response]. */
@Composable
internal fun ResponseSectionContent(
    response: UiHttpResponse?,
    modifier: Modifier = Modifier,
    initialTab: ResponseTab = ResponseTab.Body,
) {
    when (response) {
        null -> EmptyResponseState(modifier = modifier)
        is UiHttpResponse.Failure -> FailureResponseState(
            message = response.message,
            modifier = modifier,
        )
        is UiHttpResponse.Data -> ResponseDataContent(
            response = response,
            initialTab = initialTab,
            modifier = modifier,
        )
    }
}

@Composable
private fun ResponseDataContent(
    response: UiHttpResponse.Data,
    initialTab: ResponseTab,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ResponseMetaBar(
            statusCode = response.statusCode,
            timeTaken = response.timeTaken,
            contentType = response.contentType,
        )

        PillTabRow(
            labels = ResponseTab.entries.map { tab ->
                val count = when (tab) {
                    ResponseTab.Body -> 0
                    ResponseTab.ResponseHeaders -> response.responseHeaders.size
                    ResponseTab.RequestHeaders -> response.requestHeaders.size
                }
                if (count > 0) "${tab.label} ($count)" else tab.label
            },
            selectedIndex = selectedTab.ordinal,
            onSelect = { selectedTab = ResponseTab.entries[it] },
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedTab) {
                ResponseTab.Body -> ResponseBodyViewer(
                    content = response.content,
                    contentType = response.contentType,
                )

                ResponseTab.ResponseHeaders -> HeadersViewer(
                    headers = response.responseHeaders,
                )

                ResponseTab.RequestHeaders -> HeadersViewer(
                    headers = response.requestHeaders,
                )
            }
        }
    }
}

@Composable
private fun ResponseMetaBar(
    statusCode: UiHttpStatusCode,
    timeTaken: Long,
    contentType: ContentType,
    modifier: Modifier = Modifier,
) {
    val statusColor = statusColorFor(statusCode.code)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Colour-coded status pill
        Box(
            modifier = Modifier
                .clip(DosthManPill)
                .background(statusColor.copy(alpha = 0.16f))
                .border(1.dp, statusColor.copy(alpha = 0.5f), DosthManPill)
                .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
            Text(
                text = "${statusCode.code} ${statusCode.text}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = statusColor,
            )
        }
        MetaChip(text = "$timeTaken ms")
        MetaChip(
            text = contentType.toString(),
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

@Composable
private fun statusColorFor(code: Int): Color {
    val colors = LocalDosthManColors.current
    return when (code) {
        in 200..299 -> colors.success
        in 300..399 -> colors.info
        in 400..499 -> colors.warning
        else -> colors.danger
    }
}

@Composable
private fun MetaChip(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(DosthManPill)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ResponseBodyViewer(
    content: String,
    contentType: ContentType,
    modifier: Modifier = Modifier,
) {
    if (content.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Empty response body",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    if (contentType == ContentType.ApplicationJson) {
//        JsonViewer(
//            json = content,
//            modifier = modifier
//                .fillMaxSize()
//                .padding(vertical = 8.dp),
//        )
    } else {
        SelectionContainer(
            modifier = modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
        ) {
            Text(
                text = content,
                style = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace),
            )
        }
    }
}

@Composable
private fun HeadersViewer(
    headers: Map<String, List<String>>,
    modifier: Modifier = Modifier,
) {
    val entries = remember(headers) {
        headers.entries.flatMap { (key, values) ->
            values.map { value -> key to value }
        }
    }

    if (entries.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "No headers",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    SelectionContainer(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(entries) { (key, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = key,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(0.4f),
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                        ),
                        modifier = Modifier.weight(0.6f),
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun EmptyResponseState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "⇄",
                    style = MaterialTheme.typography.headlineSmall,
                    color = LocalDosthManColors.current.brandText,
                )
            }
            Text(
                text = "Send a request to see the response",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FailureResponseState(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f))
                .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Request failed",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
            )
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}