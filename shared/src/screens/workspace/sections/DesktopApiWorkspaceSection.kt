package com.techullurgy.dosthman.shared.screens.workspace.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.ViewModelStoreProvider
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import com.techullurgy.dosthman.shared.components.EditableText
import com.techullurgy.dosthman.shared.screens.workspace.components.EmptyWorkspaceContent
import com.techullurgy.dosthman.shared.screens.workspace.components.WorkspaceSidebar
import com.techullurgy.dosthman.shared.screens.workspace.components.WorkspaceTabBar
import com.techullurgy.dosthman.shared.screens.workspace.components.WorkspaceUrlBar
import com.techullurgy.dosthman.shared.screens.workspace.core.LocalRequestsTabsSynchronizer
import com.techullurgy.dosthman.shared.screens.workspace.viewmodels.HttpRequestSectionViewModel
import com.techullurgy.dosthman.shared.screens.workspace.viewmodels.HttpRequestTabViewModel
import com.techullurgy.dosthman.shared.screens.workspace.viewmodels.HttpResponseSectionViewModel
import com.techullurgy.dosthman.shared.uimodels.EditableHttpRequest
import com.techullurgy.dosthman.shared.uimodels.UiHttpResponse
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Clock

private enum class WorkspaceArea {
    SideBar, Main
}

@Composable
internal fun DesktopApiWorkspaceSection(
    requestTabsViewModelStoreProvider: ViewModelStoreProvider,
    requestTabsSaveableStateHolder: SaveableStateHolder,
    modifier: Modifier = Modifier,
) {
    DesktopWorkspaceLayout(
        sidebar = { WorkspaceSidebar() },
        main = {
            DesktopWorkspaceMain(
                requestTabsViewModelStoreProvider = requestTabsViewModelStoreProvider,
                requestTabsSaveableStateHolder = requestTabsSaveableStateHolder,
            )
        },
        modifier = modifier,
    )
}

/** Sidebar + main grid of the expanded (desktop) layout. */
@Composable
internal fun DesktopWorkspaceLayout(
    sidebar: @Composable () -> Unit,
    main: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Grid(
        config = {
            val sidebarWidthPercentage = minOf(
                constraints.maxWidth * 0.25f,
                300.dp.toPx()
            ) / constraints.maxWidth

            row(1f)
            column(sidebarWidthPercentage)
            column(1f - sidebarWidthPercentage)

            area(
                WorkspaceArea.SideBar,
                row = 1,
                column = 1
            )

            area(
                WorkspaceArea.Main,
                row = 1,
                column = 2
            )
        },
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier.gridItem(WorkspaceArea.SideBar).fillMaxSize()
        ) {
            sidebar()
        }

        Box(Modifier.gridItem(WorkspaceArea.Main).fillMaxSize()) {
            main()
        }
    }
}

@Composable
private fun DesktopWorkspaceMain(
    requestTabsViewModelStoreProvider: ViewModelStoreProvider,
    requestTabsSaveableStateHolder: SaveableStateHolder,
) {
    val requestsTabsSynchronizer = LocalRequestsTabsSynchronizer.current

    fun closeTab(key: String) {
        requestsTabsSynchronizer.removeTab(key)

        requestTabsViewModelStoreProvider.clearKey(key)
        requestTabsSaveableStateHolder.removeState(key)
    }

    val selectedKey = requestsTabsSynchronizer.selectedTab

    DesktopWorkspaceMainLayout(
        openedTabs = requestsTabsSynchronizer.openedTabs,
        selectedTab = selectedKey,
        onSelectTab = { requestsTabsSynchronizer.openTab(it) },
        onCloseTab = ::closeTab,
        onAddTab = {
            val newKey = "${Clock.System.now().toEpochMilliseconds()}"
            requestsTabsSynchronizer.openTab(newKey)
        },
    ) {
        if (selectedKey != null) {
            val viewModelStoreOwner = rememberViewModelStoreOwner(
                key = selectedKey,
                provider = requestTabsViewModelStoreProvider,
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

                    DesktopTabWorkspace(
                        requestViewModel = requestViewModel,
                        responseViewModel = responseViewModel,
                        tabViewModel = tabViewModel,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                }
            }
        } else {
            EmptyWorkspaceContent(
                onNewRequest = {
                    val newKey = "${Clock.System.now().toEpochMilliseconds()}"
                    requestsTabsSynchronizer.openTab(newKey)
                },
                onOpenRequest = { requestKey ->
                    requestsTabsSynchronizer.openTab(requestKey)
                },
                showSavedRequests = false,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    }
}

/** Tab bar, divider and the body of the selected tab (or the empty state) in the desktop layout. */
@Composable
internal fun DesktopWorkspaceMainLayout(
    openedTabs: List<String>,
    selectedTab: String?,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onAddTab: () -> Unit,
    modifier: Modifier = Modifier,
    initialTitles: Map<String, String?> = emptyMap(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxSize()) {
        WorkspaceTabBar(
            initialTitles = initialTitles,
            openedTabs = openedTabs,
            selectedTab = selectedTab,
            onSelectTab = onSelectTab,
            onCloseTab = onCloseTab,
            onAddTab = onAddTab,
        )

        HorizontalDivider()

        content()
    }
}

@Composable
private fun DesktopTabWorkspace(
    requestViewModel: HttpRequestSectionViewModel,
    responseViewModel: HttpResponseSectionViewModel,
    tabViewModel: HttpRequestTabViewModel,
    modifier: Modifier = Modifier,
) {
    DesktopTabWorkspaceContent(
        editableRequest = requestViewModel.editableHttpRequest,
        requestName = tabViewModel.savedRequestName,
        onRenameRequest = { tabViewModel.saveName(it) },
        isSending = requestViewModel.isSending,
        isSaveable = tabViewModel.isSaveable,
        onSend = { requestViewModel.send() },
        onSave = { tabViewModel.save() },
        response = responseViewModel.response,
        modifier = modifier,
    )
}

/** Stateless body of one request tab in the desktop layout (title card + request/response cards). */
@Composable
internal fun DesktopTabWorkspaceContent(
    editableRequest: EditableHttpRequest?,
    requestName: String?,
    onRenameRequest: (String) -> Unit,
    isSending: Boolean,
    isSaveable: Boolean,
    onSend: () -> Unit,
    onSave: () -> Unit,
    response: UiHttpResponse?,
    modifier: Modifier = Modifier,
) {

    Column(
        modifier = modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (editableRequest != null) {
            val displayName = requestName?.takeIf { it.isNotBlank() } ?: "Untitled Request"

            // Title card: request name + command bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                    EditableText(
                        text = displayName,
                        onTextChange = onRenameRequest,
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                }

                WorkspaceUrlBar(
                    editableHttpRequest = editableRequest,
                    isSending = isSending,
                    isSaveable = isSaveable,
                    onSend = onSend,
                    onSave = onSave,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Request card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(4.dp),
            ) {
                RequestSectionContent(
                    request = editableRequest,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Response card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(4.dp),
            ) {
                ResponseSectionContent(
                    response = response,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}