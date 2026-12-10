package com.techullurgy.dosthman.shared.previews

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.techullurgy.dosthman.shared.components.EditableText
import com.techullurgy.dosthman.shared.components.TextField
import com.techullurgy.dosthman.shared.screens.workspace.components.EmptyWorkspaceBody
import com.techullurgy.dosthman.shared.screens.workspace.components.PillTabRow
import com.techullurgy.dosthman.shared.screens.workspace.components.WorkspaceSidebarContent
import com.techullurgy.dosthman.shared.screens.workspace.components.WorkspaceTabBar
import com.techullurgy.dosthman.shared.screens.workspace.components.WorkspaceUrlBar
import com.techullurgy.dosthman.shared.screens.workspace.sections.RequestSectionContent
import com.techullurgy.dosthman.shared.screens.workspace.sections.RequestTab
import com.techullurgy.dosthman.shared.screens.workspace.sections.ResponseSectionContent
import com.techullurgy.dosthman.shared.screens.workspace.sections.ResponseTab
import com.techullurgy.dosthman.shared.uimodels.EditableHttpRequest
import com.techullurgy.dosthman.shared.uimodels.UiHttpMethod
import com.techullurgy.dosthman.shared.uimodels.UiHttpRequest
import com.techullurgy.dosthman.shared.uimodels.UiHttpResponse

// =================================================================================================
// PillTabRow
// =================================================================================================

internal data class PillTabsSpec(val labels: List<String>, val selected: Int)

internal class PillTabRowProvider : CaseProvider<PillTabsSpec>(
    listOf(
        "two tabs, first" to PillTabsSpec(listOf("Request", "Response"), 0),
        "two tabs, second" to PillTabsSpec(listOf("Request", "Response"), 1),
        "three tabs with counts" to PillTabsSpec(listOf("Params (2)", "Headers (12)", "Body"), 1),
        "three tabs, last selected" to PillTabsSpec(listOf("Body", "Headers (4)", "Request Headers (2)"), 2),
        "long labels" to PillTabsSpec(listOf("A very long tab label", "Another long tab label", "Third"), 0),
    )
)

@ShortComponentPreviews
@Composable
internal fun PillTabRowStates(@PreviewParameter(PillTabRowProvider::class) case: PreviewCase<PillTabsSpec>) {
    PreviewScaffold(case) {
        Column(Modifier.padding(16.dp)) {
            PillTabRow(labels = case.value.labels, selectedIndex = case.value.selected, onSelect = {})
        }
    }
}

// =================================================================================================
// WorkspaceUrlBar
// =================================================================================================

internal data class UrlBarSpec(
    val request: UiHttpRequest,
    val isSending: Boolean = false,
    val isSaveable: Boolean = false,
)

internal class UrlBarProvider : CaseProvider<UrlBarSpec>(
    UiHttpMethod.entries.map { "method ${it.name}" to UrlBarSpec(Samples.ofMethod(it)) } +
        listOf(
            "empty url" to UrlBarSpec(Samples.emptyRequest),
            "saveable" to UrlBarSpec(Samples.postJson, isSaveable = true),
            "sending" to UrlBarSpec(Samples.postJson, isSending = true),
            "long url" to UrlBarSpec(Samples.manyHeaders, isSaveable = true),
        )
)

@ShortComponentPreviews
@Composable
internal fun WorkspaceUrlBarStates(@PreviewParameter(UrlBarProvider::class) case: PreviewCase<UrlBarSpec>) {
    PreviewScaffold(case) {
        val editable = remember(case.value.request) { EditableHttpRequest(case.value.request) }
        WorkspaceUrlBar(
            editableHttpRequest = editable,
            isSending = case.value.isSending,
            isSaveable = case.value.isSaveable,
            onSend = {},
            onSave = {},
            modifier = Modifier.padding(12.dp),
        )
    }
}

// =================================================================================================
// WorkspaceTabBar (reads tab names from the storage, so it runs inside PreviewEnvironment)
// =================================================================================================

internal data class TabBarSpec(val opened: List<String>, val selected: String?)

internal class TabBarProvider : CaseProvider<TabBarSpec>(
    listOf(
        "no tabs" to TabBarSpec(emptyList(), null),
        "one saved tab" to TabBarSpec(listOf("s1"), "s1"),
        "untitled tab" to TabBarSpec(listOf("1700000000000"), "1700000000000"),
        "many tabs, middle selected" to TabBarSpec(listOf("s1", "s2", "s3", "s4", "s5", "t1", "t2"), "s3"),
    )
)

@ShortComponentPreviews
@Composable
internal fun WorkspaceTabBarStates(@PreviewParameter(TabBarProvider::class) case: PreviewCase<TabBarSpec>) {
    PreviewScaffold(case) {
        PreviewEnvironment(
            saved = Samples.savedRequests,
            openedTabs = case.value.opened,
            selectedTab = case.value.selected,
        ) {
            WorkspaceTabBar(
                openedTabs = case.value.opened,
                selectedTab = case.value.selected,
                onSelectTab = {},
                onCloseTab = {},
                onAddTab = {},
                initialTitles = Samples.savedRequests.associate { it.requestKey to it.name },
            )
        }
    }
}

// =================================================================================================
// WorkspaceSidebar
// =================================================================================================

internal data class SidebarSpec(
    val saved: List<com.techullurgy.dosthman.domain.models.SavedHttpRequest>,
    val opened: List<String>,
    val selected: String?,
    val drafts: Map<String, UiHttpRequest> = emptyMap(),
)

internal class SidebarProvider : CaseProvider<SidebarSpec>(
    listOf(
        "nothing saved or opened" to SidebarSpec(emptyList(), emptyList(), null),
        "saved only" to SidebarSpec(Samples.savedRequests, emptyList(), null),
        "opened only (drafts)" to SidebarSpec(
            emptyList(), listOf("d1", "d2"), "d1",
            drafts = mapOf("d1" to Samples.getWithParams, "d2" to Samples.postJson),
        ),
        "opened and saved" to SidebarSpec(Samples.savedRequests, listOf("s1", "s3"), "s3"),
        "all opened" to SidebarSpec(Samples.savedRequests, Samples.savedRequests.map { it.requestKey }, "s2"),
    )
)

@TallComponentPreviews
@Composable
internal fun WorkspaceSidebarStates(@PreviewParameter(SidebarProvider::class) case: PreviewCase<SidebarSpec>) {
    PreviewScaffold(case) {
        PreviewEnvironment(
            saved = case.value.saved,
            drafts = case.value.drafts,
            openedTabs = case.value.opened,
            selectedTab = case.value.selected,
        ) {
            WorkspaceSidebarContent(savedRequests = case.value.saved, modifier = Modifier.fillMaxSize())
        }
    }
}

// =================================================================================================
// EmptyWorkspaceBody
// =================================================================================================

internal data class EmptyWorkspaceSpec(
    val saved: List<com.techullurgy.dosthman.domain.models.SavedHttpRequest>,
    val withSidebarButton: Boolean,
    val showSaved: Boolean = true,
)

internal class EmptyWorkspaceProvider : CaseProvider<EmptyWorkspaceSpec>(
    listOf(
        "no saved requests" to EmptyWorkspaceSpec(emptyList(), withSidebarButton = false),
        "saved requests" to EmptyWorkspaceSpec(Samples.savedRequests, withSidebarButton = false),
        "mobile: sidebar button" to EmptyWorkspaceSpec(Samples.savedRequests, withSidebarButton = true),
        "desktop: saved hidden" to EmptyWorkspaceSpec(Samples.savedRequests, withSidebarButton = false, showSaved = false),
    )
)

@TallComponentPreviews
@Composable
internal fun EmptyWorkspaceStates(@PreviewParameter(EmptyWorkspaceProvider::class) case: PreviewCase<EmptyWorkspaceSpec>) {
    PreviewScaffold(case) {
        EmptyWorkspaceBody(
            savedRequests = case.value.saved,
            onNewRequest = {},
            onToggleSidebar = if (case.value.withSidebarButton) ({}) else null,
            showSavedRequests = case.value.showSaved,
        )
    }
}

// =================================================================================================
// RequestSection
// =================================================================================================

internal data class RequestSectionSpec(val request: UiHttpRequest?, val tab: RequestTab)

internal class RequestSectionProvider : CaseProvider<RequestSectionSpec>(
    listOf(
        "loading (no draft yet)" to RequestSectionSpec(null, RequestTab.Params),
        "empty request, params" to RequestSectionSpec(Samples.emptyRequest, RequestTab.Params),
        "params with disabled row" to RequestSectionSpec(Samples.getWithParams, RequestTab.Params),
        "headers" to RequestSectionSpec(Samples.postJson, RequestTab.Headers),
        "many headers" to RequestSectionSpec(Samples.manyHeaders, RequestTab.Headers),
        "json body" to RequestSectionSpec(Samples.postJson, RequestTab.Body),
        "empty body" to RequestSectionSpec(Samples.emptyRequest, RequestTab.Body),
    )
)

@TallComponentPreviews
@Composable
internal fun RequestSectionStates(@PreviewParameter(RequestSectionProvider::class) case: PreviewCase<RequestSectionSpec>) {
    PreviewScaffold(case) {
        val editable = remember(case.value.request) { case.value.request?.let { EditableHttpRequest(it) } }
        RequestSectionContent(
            request = editable,
            initialTab = case.value.tab,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

// =================================================================================================
// ResponseSection
// =================================================================================================

internal data class ResponseSectionSpec(val response: UiHttpResponse?, val tab: ResponseTab = ResponseTab.Body)

internal class ResponseSectionProvider : CaseProvider<ResponseSectionSpec>(
    listOf(
        "no response yet" to ResponseSectionSpec(null),
        "failure" to ResponseSectionSpec(Samples.failure),
        "200 json body" to ResponseSectionSpec(Samples.ok),
        "201 created" to ResponseSectionSpec(Samples.created),
        "204 empty body" to ResponseSectionSpec(Samples.noContent),
        "301 redirect" to ResponseSectionSpec(Samples.redirect),
        "404 text body" to ResponseSectionSpec(Samples.notFound),
        "500 server error" to ResponseSectionSpec(Samples.serverError),
        "response headers" to ResponseSectionSpec(Samples.ok, ResponseTab.ResponseHeaders),
        "many response headers" to ResponseSectionSpec(Samples.response(200, "OK", manyHeaders = true), ResponseTab.ResponseHeaders),
        "request headers" to ResponseSectionSpec(Samples.ok, ResponseTab.RequestHeaders),
    )
)

@TallComponentPreviews
@Composable
internal fun ResponseSectionStates(@PreviewParameter(ResponseSectionProvider::class) case: PreviewCase<ResponseSectionSpec>) {
    PreviewScaffold(case) {
        ResponseSectionContent(
            response = case.value.response,
            initialTab = case.value.tab,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

// =================================================================================================
// Text inputs
// =================================================================================================

internal class TextInputProvider : CaseProvider<String>(
    listOf(
        "short text" to "https://api.example.com",
        "empty" to "",
        "long text" to "https://api.example.com/v1/reports/2026/quarterly/summary?include=details&format=json&locale=en_US&token=abcdefghijklmnop",
    )
)

@ShortComponentPreviews
@Composable
internal fun TextInputStates(@PreviewParameter(TextInputProvider::class) case: PreviewCase<String>) {
    PreviewScaffold(case) {
        Column(Modifier.padding(16.dp)) {
            val state = rememberTextFieldState(case.value)
            TextField(state = state, textStyle = MaterialTheme.typography.bodyLarge)
            EditableText(
                text = case.value.ifEmpty { "Untitled Request" },
                onTextChange = {},
                textStyle = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
