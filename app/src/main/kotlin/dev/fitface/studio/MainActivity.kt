package dev.fitface.studio

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import dev.fitface.studio.core.ui.FitFaceTheme
import dev.fitface.studio.core.ui.LocalUpdateMark
import dev.fitface.studio.core.ui.UpdateMark
import dev.fitface.studio.feature.editor.EditorRoute
import dev.fitface.studio.feature.editor.PhotoAlbumRoute
import dev.fitface.studio.feature.library.LibraryRoute
import kotlinx.serialization.Serializable

@Serializable
private data object HomeDestination : NavKey

@Serializable
private data object SettingsDestination : NavKey

@Serializable
private data class LibraryDestination(val projects: Boolean = false) : NavKey

@Serializable
private data class EditorDestination(val projectId: Long) : NavKey

@Serializable
private data object PhotosDestination : NavKey

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by applicationContext.themeMode.collectAsStateWithLifecycle(initialValue = THEME_SYSTEM)
            val scope = rememberCoroutineScope()
            val darkTheme = when (themeMode) {
                THEME_DARK -> true
                THEME_LIGHT -> false
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            val localeTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            val selectedLanguage = localeTags.substringBefore('-').ifBlank { "system" }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            FitFaceTheme(darkTheme = darkTheme) {
                val backStack = rememberNavBackStack(HomeDestination)
                // Counts every pop that leaves the library on top. The library stays composed
                // while an editor's enter transition runs, so backing out during it never
                // recomposes the library afresh; this count is what tells it it was returned to.
                var libraryReturns by remember { mutableIntStateOf(0) }
                val popSafely: (Int) -> Unit = { requested ->
                    repeat(requested.coerceAtMost((backStack.size - 1).coerceAtLeast(0))) {
                        backStack.removeLastOrNull()
                    }
                    if (backStack.lastOrNull() is LibraryDestination) libraryReturns++
                }
                // The app menu's two dialogs are hosted here rather than in either screen.
                // Both top bars carry the menu, so hosting them below would mean two
                // copies of the same state; and a dialog composed outside `NavDisplay` is
                // not owned by a nav entry, so opening a face while a 36 MiB update
                // downloads leaves it alone. `remember` is enough — a dialog need not
                // survive process death, and the download it is watching lives in a
                // process-wide singleton either way.
                var menuRequest by remember { mutableStateOf<AppMenuRequest?>(null) }
                val appMenu: AppMenuViewModel = hiltViewModel()
                val updateNotice by appMenu.updateNotice.collectAsStateWithLifecycle()
                AppMenuDialogs(
                    request = menuRequest,
                    onDismiss = { menuRequest = null },
                    onShowWhatsNew = { menuRequest = AppMenuRequest.WhatsNew },
                    viewModel = appMenu,
                )
                // Every screen's menu reads this, rather than each screen passing it along.
                CompositionLocalProvider(
                    LocalUpdateMark provides UpdateMark(available = updateNotice != null, new = updateNotice?.seen == false),
                ) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { popSafely(1) },
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            rememberViewModelStoreNavEntryDecorator(),
                        ),
                        entryProvider = entryProvider {
                            entry<HomeDestination> {
                                HomeScreen(
                                    onOpenLibrary = { backStack.add(LibraryDestination(projects = false)) },
                                    onOpenProjects = { backStack.add(LibraryDestination(projects = true)) },
                                    onOpenSettings = { backStack.add(SettingsDestination) },
                                )
                            }
                            entry<SettingsDestination> {
                                SettingsScreen(
                                    themeMode = themeMode,
                                    selectedLanguage = selectedLanguage,
                                    onThemeModeChange = { mode ->
                                        scope.launch { applicationContext.setThemeMode(mode) }
                                    },
                                    onLanguageChange = { language ->
                                        val locales = if (language == "system") {
                                            LocaleListCompat.getEmptyLocaleList()
                                        } else {
                                            LocaleListCompat.forLanguageTags(language)
                                        }
                                        AppCompatDelegate.setApplicationLocales(locales)
                                    },
                                    onBack = { popSafely(1) },
                                )
                            }
                            entry<LibraryDestination> { destination ->
                                LibraryRoute(
                                    returns = libraryReturns,
                                    initialProjects = destination.projects,
                                    onOpenEditor = { projectId ->
                                        backStack.add(EditorDestination(projectId))
                                    },
                                    onOpenPhotos = { backStack.add(PhotosDestination) },
                                    onAbout = { menuRequest = AppMenuRequest.About },
                                    onCheckForUpdate = { menuRequest = AppMenuRequest.Update },
                                )
                            }
                            entry<EditorDestination> { destination ->
                                EditorRoute(
                                    projectId = destination.projectId,
                                    onBack = { popSafely(1) },
                                    onAbout = { menuRequest = AppMenuRequest.About },
                                    onCheckForUpdate = { menuRequest = AppMenuRequest.Update },
                                )
                            }
                            entry<PhotosDestination> {
                                PhotoAlbumRoute(
                                    onBack = { popSafely(1) },
                                    onAbout = { menuRequest = AppMenuRequest.About },
                                    onCheckForUpdate = { menuRequest = AppMenuRequest.Update },
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}
