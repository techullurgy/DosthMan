package com.techullurgy.dosthman.shared.previews

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.dosthman.domain.HttpRequestPersistentStorage
import com.techullurgy.dosthman.domain.models.HttpRequest
import com.techullurgy.dosthman.domain.models.SavedHttpRequest
import com.techullurgy.dosthman.shared.HttpRequestDraftStore
import com.techullurgy.dosthman.shared.screens.workspace.core.LocalRequestsTabsSynchronizer
import com.techullurgy.dosthman.shared.screens.workspace.core.RequestsTabsSynchronizer
import com.techullurgy.dosthman.shared.theme.DosthManTheme
import com.techullurgy.dosthman.shared.uimodels.UiHttpRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.koin.compose.KoinIsolatedContext
import org.koin.dsl.koinApplication
import org.koin.dsl.module

// ---- Adaptive size classes ----------------------------------------------------------------------
// Compact and Medium both use the mobile layout, Expanded (>= 840dp wide) uses the desktop layout.

@Preview(name = "1-compact", widthDp = 360, heightDp = 740)
@Preview(name = "2-medium", widthDp = 700, heightDp = 900)
@Preview(name = "3-expanded", widthDp = 1280, heightDp = 800)
internal annotation class AdaptivePreviews

/** One size for a stand-alone component. */
@Preview(name = "component", widthDp = 420, heightDp = 360)
internal annotation class ComponentPreviews

@Preview(name = "component-short", widthDp = 420, heightDp = 160)
internal annotation class ShortComponentPreviews

@Preview(name = "component-tall", widthDp = 420, heightDp = 640)
internal annotation class TallComponentPreviews

// ---- Parameter cases ----------------------------------------------------------------------------

/** One rendering: a named state of [value] in the light or the dark theme. */
internal data class PreviewCase<T>(val label: String, val dark: Boolean, val value: T)

/**
 * Base provider: every named state is rendered in both the light and the dark theme, so a provider
 * with N states yields 2N previews per size.
 */
internal abstract class CaseProvider<T>(
    private val states: List<Pair<String, T>>,
) : PreviewParameterProvider<PreviewCase<T>> {
    override val values: Sequence<PreviewCase<T>> =
        states.asSequence().flatMap { (label, value) ->
            sequenceOf(false, true).map { dark -> PreviewCase(label, dark, value) }
        }
}

// ---- Scaffold -----------------------------------------------------------------------------------

/** Themes the content, fills the background and prints the state label in a thin header strip. */
@Composable
internal fun PreviewScaffold(
    case: PreviewCase<*>,
    content: @Composable () -> Unit,
) {
    DosthManTheme(darkTheme = case.dark) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Text(
                text = "${case.label} · ${if (case.dark) "dark" else "light"}",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        }
    }
}

// ---- Fake environment for components that read Koin / the tabs synchronizer ----------------------

internal class FakePersistentStorage(saved: List<SavedHttpRequest>) : HttpRequestPersistentStorage {
    private val state = MutableStateFlow(saved)

    override fun savedRequest(requestKey: String): Flow<HttpRequest?> =
        state.map { list -> list.firstOrNull { it.requestKey == requestKey }?.request }

    override fun savedRequestName(requestKey: String): Flow<String?> =
        state.map { list -> list.firstOrNull { it.requestKey == requestKey }?.name }

    override fun savedRequestDetails(requestKey: String): Flow<SavedHttpRequest?> =
        state.map { list -> list.firstOrNull { it.requestKey == requestKey } }

    override fun allSavedRequests(): Flow<List<SavedHttpRequest>> = state

    override suspend fun save(requestKey: String, httpRequest: HttpRequest) {
        state.value = state.value.filterNot { it.requestKey == requestKey } +
            SavedHttpRequest(requestKey, state.value.firstOrNull { it.requestKey == requestKey }?.name, httpRequest)
    }

    override suspend fun saveName(requestKey: String, name: String) {
        state.value = state.value.map { if (it.requestKey == requestKey) it.copy(name = name) else it }
    }

    override suspend fun delete(requestKey: String) {
        state.value = state.value.filterNot { it.requestKey == requestKey }
    }
}

/**
 * Runs [content] inside a throw-away Koin app (fake storage + draft store) and with a tabs
 * synchronizer holding [openedTabs] / [selectedTab].
 */
@Composable
internal fun PreviewEnvironment(
    saved: List<SavedHttpRequest> = emptyList(),
    drafts: Map<String, UiHttpRequest> = emptyMap(),
    openedTabs: List<String> = emptyList(),
    selectedTab: String? = null,
    content: @Composable () -> Unit,
) {
    val storage = remember(saved) { FakePersistentStorage(saved) }
    val draftStore = remember(drafts) {
        HttpRequestDraftStore().also { store -> drafts.forEach { (key, request) -> store.reset(key, request) } }
    }
    val synchronizer = remember(openedTabs, selectedTab) {
        RequestsTabsSynchronizer(
            openedTabKeys = SnapshotStateList<String>().also { it.addAll(openedTabs) },
            selectedTabKeyState = mutableStateOf(selectedTab),
        )
    }

    // An isolated Koin app per preview: the preview renderer keeps one JVM alive across previews,
    // so a global Koin would hand every preview the singletons of the first one.
    val koin = remember(storage, draftStore) {
        koinApplication {
            modules(
                module {
                    single<HttpRequestPersistentStorage> { storage }
                    single<HttpRequestDraftStore> { draftStore }
                }
            )
        }
    }

    KoinIsolatedContext(koin) {
        CompositionLocalProvider(LocalRequestsTabsSynchronizer provides synchronizer) {
            content()
        }
    }
}
