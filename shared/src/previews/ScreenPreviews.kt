package com.techullurgy.dosthman.shared.previews

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import com.techullurgy.dosthman.domain.models.SavedHttpRequest
import com.techullurgy.dosthman.shared.screens.workspace.components.EmptyWorkspaceBody
import com.techullurgy.dosthman.shared.screens.workspace.components.WorkspaceSidebarContent
import com.techullurgy.dosthman.shared.screens.workspace.sections.DesktopTabWorkspaceContent
import com.techullurgy.dosthman.shared.screens.workspace.sections.DesktopWorkspaceLayout
import com.techullurgy.dosthman.shared.screens.workspace.sections.DesktopWorkspaceMainLayout
import com.techullurgy.dosthman.shared.screens.workspace.sections.MobileTabWorkspaceContent
import com.techullurgy.dosthman.shared.screens.workspace.sections.MobileWorkspaceLayout
import com.techullurgy.dosthman.shared.screens.workspace.sections.MobileWorkspaceTab
import com.techullurgy.dosthman.shared.uimodels.EditableHttpRequest
import com.techullurgy.dosthman.shared.uimodels.UiHttpRequest
import com.techullurgy.dosthman.shared.uimodels.UiHttpResponse

/** A complete workspace screen state. A null [request] means no tab is selected (empty workspace). */
internal data class WorkspaceSpec(
    val request: UiHttpRequest? = null,
    val requestName: String? = null,
    val response: UiHttpResponse? = null,
    val isSending: Boolean = false,
    val isSaveable: Boolean = false,
    val saved: List<SavedHttpRequest> = emptyList(),
    val openedTabs: List<String> = emptyList(),
    val mobileTab: MobileWorkspaceTab = MobileWorkspaceTab.Request,
)

private const val TAB = "s2"

internal class WorkspaceProvider : CaseProvider<WorkspaceSpec>(
    listOf(
        "empty workspace" to WorkspaceSpec(),
        "empty workspace, saved requests" to WorkspaceSpec(saved = Samples.savedRequests),
        "new untitled request" to WorkspaceSpec(
            request = Samples.emptyRequest, openedTabs = listOf("t1"), saved = Samples.savedRequests,
        ),
        "request, nothing sent" to WorkspaceSpec(
            request = Samples.getWithParams, requestName = "List users", saved = Samples.savedRequests,
            openedTabs = listOf(TAB, "s1"), isSaveable = true,
        ),
        "sending" to WorkspaceSpec(
            request = Samples.postJson, requestName = "Create user", saved = Samples.savedRequests,
            openedTabs = listOf(TAB), isSending = true, mobileTab = MobileWorkspaceTab.Response,
        ),
        "200 response" to WorkspaceSpec(
            request = Samples.postJson, requestName = "Create user", response = Samples.ok,
            saved = Samples.savedRequests, openedTabs = listOf("s1", TAB), mobileTab = MobileWorkspaceTab.Response,
        ),
        "404 response" to WorkspaceSpec(
            request = Samples.ofMethod(com.techullurgy.dosthman.shared.uimodels.UiHttpMethod.Delete),
            requestName = "Delete item", response = Samples.notFound, saved = Samples.savedRequests,
            openedTabs = listOf("s4"), mobileTab = MobileWorkspaceTab.Response,
        ),
        "failed request" to WorkspaceSpec(
            request = Samples.getWithParams, requestName = "List users", response = Samples.failure,
            saved = Samples.savedRequests, openedTabs = listOf("s1"), mobileTab = MobileWorkspaceTab.Response,
        ),
    )
)

/**
 * The whole workspace screen, laid out like `ResponsiveApiWorkspaceSection`: the desktop layout from
 * the Expanded breakpoint up, the mobile layout below it. Rendered at three window sizes. The mobile
 * sidebar drawer is not shown open: `SlidingContainer` animates open after the first frame, which a
 * static render never reaches; the sidebar itself is covered by `WorkspaceSidebarStates`.
 */
@AdaptivePreviews
@Composable
internal fun WorkspaceScreenStates(@PreviewParameter(WorkspaceProvider::class) case: PreviewCase<WorkspaceSpec>) {
    val spec = case.value
    PreviewScaffold(case) {
        PreviewEnvironment(
            saved = spec.saved,
            drafts = spec.request?.let { mapOf(spec.openedTabs.last() to it) }.orEmpty(),
            openedTabs = spec.openedTabs,
            selectedTab = if (spec.request != null) spec.openedTabs.lastOrNull() else null,
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val isDesktop = maxWidth >= WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND.dp
                if (isDesktop) DesktopScreen(spec) else MobileScreen(spec)
            }
        }
    }
}

@Composable
private fun DesktopScreen(spec: WorkspaceSpec) {
    val editable = remember(spec.request) { spec.request?.let { EditableHttpRequest(it) } }
    DesktopWorkspaceLayout(
        sidebar = { WorkspaceSidebarContent(savedRequests = spec.saved) },
        main = {
            DesktopWorkspaceMainLayout(
                openedTabs = spec.openedTabs,
                selectedTab = if (spec.request != null) spec.openedTabs.lastOrNull() else null,
                onSelectTab = {},
                onCloseTab = {},
                onAddTab = {},
                initialTitles = spec.saved.associate { it.requestKey to it.name },
            ) {
                if (spec.request != null) {
                    DesktopTabWorkspaceContent(
                        editableRequest = editable,
                        requestName = spec.requestName,
                        onRenameRequest = {},
                        isSending = spec.isSending,
                        isSaveable = spec.isSaveable,
                        onSend = {},
                        onSave = {},
                        response = spec.response,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    EmptyWorkspaceBody(
                        savedRequests = spec.saved,
                        onNewRequest = {},
                        showSavedRequests = false,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
    )
}

@Composable
private fun MobileScreen(spec: WorkspaceSpec) {
    val editable = remember(spec.request) { spec.request?.let { EditableHttpRequest(it) } }
    MobileWorkspaceLayout(
        isSidebarOpen = false,
        onSidebarOpenChange = {},
        sidebar = { WorkspaceSidebarContent(savedRequests = spec.saved, modifier = Modifier.fillMaxSize()) },
    ) {
        if (spec.request != null) {
            MobileTabWorkspaceContent(
                editableRequest = editable,
                requestName = spec.requestName,
                onRenameRequest = {},
                isSending = spec.isSending,
                isSaveable = spec.isSaveable,
                onSend = {},
                onSave = {},
                response = spec.response,
                isLoading = spec.isSending,
                onToggleSidebar = {},
                initialTab = spec.mobileTab,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            EmptyWorkspaceBody(
                savedRequests = spec.saved,
                onNewRequest = {},
                onToggleSidebar = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
