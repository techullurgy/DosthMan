package com.techullurgy.dosthman.shared.screens.workspace.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.ViewModelStoreProvider
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import com.techullurgy.dosthman.shared.components.EditableText
import com.techullurgy.dosthman.shared.screens.workspace.components.PillTabRow
import com.techullurgy.dosthman.shared.screens.workspace.components.EmptyWorkspaceContent
import com.techullurgy.dosthman.shared.screens.workspace.components.SlidingContainer
import com.techullurgy.dosthman.shared.screens.workspace.components.WorkspaceSidebar
import com.techullurgy.dosthman.shared.screens.workspace.components.WorkspaceUrlBar
import com.techullurgy.dosthman.shared.screens.workspace.core.LocalRequestsTabsSynchronizer
import com.techullurgy.dosthman.shared.screens.workspace.viewmodels.HttpRequestSectionViewModel
import com.techullurgy.dosthman.shared.screens.workspace.viewmodels.HttpRequestTabViewModel
import com.techullurgy.dosthman.shared.screens.workspace.viewmodels.HttpResponseSectionViewModel
import com.techullurgy.dosthman.shared.uimodels.EditableHttpRequest
import com.techullurgy.dosthman.shared.uimodels.UiHttpResponse
import kotlin.time.Clock
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private enum class MobileWorkspaceArea {
    SideBar, Main
}

internal enum class MobileWorkspaceTab(val label: String) {
    Request("Request"),
    Response("Response"),
}

@Composable
internal fun MobileApiWorkspaceSection(
    requestTabsViewModelStoreProvider: ViewModelStoreProvider,
    requestTabsSaveableStateHolder: SaveableStateHolder,
    modifier: Modifier = Modifier,
) {
    val requestsTabsSynchronizer = LocalRequestsTabsSynchronizer.current

    var isSidebarOpen by rememberSaveable { mutableStateOf(false) }

    fun closeTab(key: String) {
        requestsTabsSynchronizer.removeTab(key)

        requestTabsViewModelStoreProvider.clearKey(key)
        requestTabsSaveableStateHolder.removeState(key)
    }

    val selectedKey = requestsTabsSynchronizer.selectedTab

    MobileWorkspaceLayout(
        isSidebarOpen = isSidebarOpen,
        onSidebarOpenChange = { isSidebarOpen = it },
        sidebar = {
            WorkspaceSidebar(
                modifier = Modifier.fillMaxSize(),
                onCloseTab = ::closeTab,
                onSelectTabOverride = { key ->
                    requestsTabsSynchronizer.openTab(key)
                    isSidebarOpen = false
                },
            )
        },
        modifier = modifier,
    ) {
        if (selectedKey != null) {
            val viewModelStoreOwner = rememberViewModelStoreOwner(
                provider = requestTabsViewModelStoreProvider,
                key = selectedKey,
            )

            requestTabsSaveableStateHolder.SaveableStateProvider(selectedKey) {
                CompositionLocalProvider(LocalViewModelStoreOwner provides viewModelStoreOwner) {
                    val requestViewModel = koinViewModel<HttpRequestSectionViewModel> {
                        parametersOf(selectedKey)
                    }
                    val responseViewModel = koinViewModel<HttpResponseSectionViewModel> {
                        parametersOf(selectedKey)
                    }
                    val tabViewModel = koinViewModel<HttpRequestTabViewModel> {
                        parametersOf(selectedKey)
                    }

                    MobileTabWorkspace(
                        requestViewModel = requestViewModel,
                        responseViewModel = responseViewModel,
                        tabViewModel = tabViewModel,
                        onToggleSidebar = { isSidebarOpen = !isSidebarOpen },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        } else {
            EmptyWorkspaceContent(
                onNewRequest = {
                    val newKey = "${Clock.System.now().toEpochMilliseconds()}"
                    requestsTabsSynchronizer.openTab(newKey)
                    isSidebarOpen = false
                },
                onOpenRequest = { requestKey ->
                    requestsTabsSynchronizer.openTab(requestKey)
                    isSidebarOpen = false
                },
                onToggleSidebar = { isSidebarOpen = !isSidebarOpen },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Sidebar behind a sliding main layer: the compact (mobile) layout. */
@Composable
internal fun MobileWorkspaceLayout(
    isSidebarOpen: Boolean,
    onSidebarOpenChange: (Boolean) -> Unit,
    sidebar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    main: @Composable () -> Unit,
) {
    Grid(
        config = {
            row(1f)
            column(1f)

            area(
                MobileWorkspaceArea.SideBar,
                row = 1,
                column = 1,
            )

            area(
                MobileWorkspaceArea.Main,
                row = 1,
                column = 1,
            )
        },
        modifier = modifier.fillMaxSize(),
    ) {
        // Back Layer: WorkspaceSidebar constrained to 75% width
        Box(
            modifier = Modifier
                .gridItem(MobileWorkspaceArea.SideBar)
                .fillMaxHeight()
                .fillMaxWidth(0.75f)
        ) {
            sidebar()
        }

        // Front Layer: Main workspace section wrapped inside SlidingContainer (takes full size)
        Box(
            modifier = Modifier
                .gridItem(MobileWorkspaceArea.Main)
                .fillMaxSize()
        ) {
            SlidingContainer(
                isOpen = isSidebarOpen,
                onIsOpenChange = onSidebarOpenChange,
                modifier = Modifier.fillMaxSize(),
            ) {
                main()
            }
        }
    }
}

@Composable
private fun MobileTabWorkspace(
    requestViewModel: HttpRequestSectionViewModel,
    responseViewModel: HttpResponseSectionViewModel,
    tabViewModel: HttpRequestTabViewModel,
    onToggleSidebar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MobileTabWorkspaceContent(
        editableRequest = requestViewModel.editableHttpRequest,
        requestName = tabViewModel.savedRequestName,
        onRenameRequest = { tabViewModel.saveName(it) },
        isSending = requestViewModel.isSending,
        isSaveable = tabViewModel.isSaveable,
        onSend = { requestViewModel.send() },
        onSave = { tabViewModel.save() },
        response = responseViewModel.response,
        isLoading = responseViewModel.isLoading,
        onToggleSidebar = onToggleSidebar,
        modifier = modifier,
    )
}

/** Stateless body of one request tab in the compact (mobile) layout. */
@Composable
internal fun MobileTabWorkspaceContent(
    editableRequest: EditableHttpRequest?,
    requestName: String?,
    onRenameRequest: (String) -> Unit,
    isSending: Boolean,
    isSaveable: Boolean,
    onSend: () -> Unit,
    onSave: () -> Unit,
    response: UiHttpResponse?,
    isLoading: Boolean,
    onToggleSidebar: () -> Unit,
    modifier: Modifier = Modifier,
    initialTab: MobileWorkspaceTab = MobileWorkspaceTab.Request,
) {
    var activeTab by rememberSaveable { mutableStateOf(initialTab) }

    Column(modifier = modifier) {
        if (editableRequest != null) {
            val displayName = requestName?.takeIf { it.isNotBlank() } ?: "Untitled Request"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .clickable(onClick = onToggleSidebar),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "☰",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                EditableText(
                    text = displayName,
                    onTextChange = onRenameRequest,
                    textStyle = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
            }
            HorizontalDivider()

            WorkspaceUrlBar(
                editableHttpRequest = editableRequest,
                isSending = isSending,
                isSaveable = isSaveable,
                onSend = {
                    onSend()
                    activeTab = MobileWorkspaceTab.Response
                },
                onSave = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
            HorizontalDivider()
        }

        PillTabRow(
            labels = MobileWorkspaceTab.entries.map { tab ->
                when (tab) {
                    MobileWorkspaceTab.Request -> {
                        val count = (editableRequest?.params?.size ?: 0) +
                            (editableRequest?.headers?.size ?: 0)
                        if (count > 0) "Request ($count)" else "Request"
                    }
                    MobileWorkspaceTab.Response -> {
                        when (val resp = response) {
                            is UiHttpResponse.Data -> "Response (${resp.statusCode.code})"
                            is UiHttpResponse.Failure -> "Response (Error)"
                            null -> if (isLoading) "Response (...)" else "Response"
                        }
                    }
                }
            },
            selectedIndex = activeTab.ordinal,
            onSelect = { activeTab = MobileWorkspaceTab.entries[it] },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                MobileWorkspaceTab.Request -> RequestSectionContent(
                    request = editableRequest,
                    modifier = Modifier.fillMaxSize(),
                )
                MobileWorkspaceTab.Response -> ResponseSectionContent(
                    response = response,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
