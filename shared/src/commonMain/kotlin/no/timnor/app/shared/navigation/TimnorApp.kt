package no.timnor.app.shared.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import no.timnor.app.shared.ui.theme.timnorDimensions
import no.timnor.app.shared.generated.resources.plannor_tab
import no.timnor.app.shared.generated.resources.plannor_account_title
import no.timnor.app.shared.generated.resources.plannor_sign_in_description
import no.timnor.app.shared.generated.resources.plannor_link_24
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.back_to_home
import no.timnor.app.shared.generated.resources.backup_restore_section
import no.timnor.app.shared.generated.resources.settings_backup_summary
import no.timnor.app.shared.generated.resources.icon_import_export
import no.timnor.app.shared.generated.resources.settings_title
import no.timnor.app.shared.features.month_view.presentation.TimnorMonthViewScreen
import no.timnor.app.shared.features.root.domain.TimnorHomeViewModel
import no.timnor.app.shared.features.root.presentation.home.TimnorHomeScreen
import no.timnor.app.shared.features.root.presentation.projects.TimnorProjectsScreen
import no.timnor.app.shared.features.root.presentation.stopwatch.TimnorStopwatchScreen
import no.timnor.app.shared.features.settings.presentation.TimnorSettingsSection
import no.timnor.app.shared.features.settings.presentation.TimnorSettingsOverview
import no.timnor.app.shared.features.settings.presentation.TimnorSettingsEntry
import no.timnor.app.shared.features.settings.domain.TimnorSettingsEffect
import no.timnor.app.shared.features.settings.domain.TimnorSettingsViewModel
import no.timnor.app.shared.features.shared_hours.presentation.LocalPlannorSpotlight
import no.timnor.app.shared.features.shared_hours.presentation.PlannorSpotlightHelpButton
import org.jetbrains.compose.resources.stringResource

/** Shared application shell. Screen state and business actions remain in the feature ViewModel. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimnorApp(
    viewModel: TimnorHomeViewModel,
    settingsViewModel: TimnorSettingsViewModel,
    accountContent: @Composable () -> Unit = {},
    onSettingsEffect: suspend (TimnorSettingsEffect) -> Unit = {},
    onPlatformBackHandlerChanged: (canGoBack: Boolean, handleBack: () -> Unit) -> Unit = { _, _ -> },
) {
    var selectedTab by rememberSaveable { mutableStateOf(SharedAppTab.Home) }
    var homeRoute by rememberSaveable { mutableStateOf(SharedHomeRoute.Home) }
    var homeReselectionCount by rememberSaveable { mutableIntStateOf(0) }
    var monthViewEntryKey by rememberSaveable { mutableIntStateOf(0) }
    var calendarBackEnabled by rememberSaveable { mutableStateOf(false) }
    val navigationState = SharedAppNavigationState(selectedTab, homeRoute)
    val destination = navigationState.destination
    val state by viewModel.state.collectAsState()
    val settingsState = settingsViewModel.state.collectAsState().value
    val screenStateHolder = rememberSaveableStateHolder()

    LaunchedEffect(settingsViewModel) {
        settingsViewModel.effects.collect { effect -> onSettingsEffect(effect) }
    }

    val spotlight = LocalPlannorSpotlight.current
    val canHandlePlatformBack = spotlight?.isShowing == true || selectedTab == SharedAppTab.Plannor || selectedTab == SharedAppTab.Projects || (selectedTab == SharedAppTab.Home &&
        (homeRoute != SharedHomeRoute.Home || calendarBackEnabled))
    val handlePlatformBack: () -> Unit = {
        if (spotlight?.isShowing == true) {
            spotlight.dismiss()
        } else if (selectedTab == SharedAppTab.Home && homeRoute == SharedHomeRoute.Home && calendarBackEnabled) {
            homeReselectionCount++
        } else {
            navigationState.onPlatformBack()?.let { next ->
                selectedTab = next.selectedTab
                homeRoute = next.homeRoute
            }
        }
    }
    SideEffect {
        onPlatformBackHandlerChanged(canHandlePlatformBack, handlePlatformBack)
    }
    DisposableEffect(onPlatformBackHandlerChanged) {
        onDispose { onPlatformBackHandlerChanged(false) {} }
    }

    val onSelectTab: (SharedAppTab) -> Unit = { destination ->
        if (destination == SharedAppTab.Home && selectedTab == SharedAppTab.Home) {
            homeReselectionCount++
        }
        val next = navigationState.selectTab(destination)
        selectedTab = next.selectedTab
        homeRoute = next.homeRoute
    }

    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = { if (!imeVisible) SharedNavigationBar(selectedTab, onSelectTab) },
    ) { insets ->
        screenStateHolder.SaveableStateProvider(destination.name) {
            when (destination) {
                SharedAppDestination.Home -> TimnorHomeScreen(
                    state = state,
                    viewModel = viewModel,
                    homeReselectionCount = homeReselectionCount,
                    onMonthView = { date ->
                        viewModel.selectCalendarDate(date)
                        monthViewEntryKey++
                        calendarBackEnabled = false
                        val next = navigationState.openHomeRoute(SharedHomeRoute.MonthView)
                        selectedTab = next.selectedTab
                        homeRoute = next.homeRoute
                    },
                    onSettings = {
                        calendarBackEnabled = false
                        val next = navigationState.openHomeRoute(SharedHomeRoute.Settings)
                        selectedTab = next.selectedTab
                        homeRoute = next.homeRoute
                    },
                    onExportSpreadsheet = { year, month, projectIds ->
                        settingsViewModel.exportSpreadsheet(year, month, projectIds)
                    },
                    onShareMonth = settingsViewModel::shareText,
                    onCalendarBackEnabledChange = { calendarBackEnabled = it },
                    modifier = Modifier.padding(insets).consumeWindowInsets(insets),
                )
                SharedAppDestination.Projects -> TimnorProjectsScreen(
                    state = state,
                    viewModel = viewModel,
                    modifier = Modifier.padding(insets).consumeWindowInsets(insets),
                )
                SharedAppDestination.Stopwatch -> TimnorStopwatchScreen(
                    state = state,
                    viewModel = viewModel,
                    modifier = Modifier.padding(insets).consumeWindowInsets(insets),
                )
                SharedAppDestination.MonthView -> TimnorMonthViewScreen(
                    state = state,
                    viewModel = viewModel,
                    modifier = Modifier.padding(insets).consumeWindowInsets(insets),
                    scrollToSelectedDateKey = monthViewEntryKey,
                    onBack = {
                        val next = navigationState.backToHomeRoot()
                        selectedTab = next.selectedTab
                        homeRoute = next.homeRoute
                    },
                )
                SharedAppDestination.Plannor -> {
                    PlannorTabScreen(
                        modifier = Modifier.padding(insets).consumeWindowInsets(insets),
                        content = accountContent,
                    )
                }
                SharedAppDestination.Settings -> {
                    TimnorSettingsOverview(
                        entries = listOf(
                            TimnorSettingsEntry(
                                key = "account",
                                title = stringResource(Res.string.plannor_account_title),
                                summary = stringResource(Res.string.plannor_sign_in_description),
                                icon = org.jetbrains.compose.resources.painterResource(Res.drawable.plannor_link_24),
                                onClick = { onSelectTab(SharedAppTab.Plannor) },
                            ),
                            TimnorSettingsEntry(
                                key = "backup",
                                title = stringResource(Res.string.backup_restore_section),
                                summary = stringResource(Res.string.settings_backup_summary),
                                icon = org.jetbrains.compose.resources.painterResource(Res.drawable.icon_import_export),
                                onClick = {
                                    val next = navigationState.openHomeRoute(SharedHomeRoute.Backup)
                                    selectedTab = next.selectedTab
                                    homeRoute = next.homeRoute
                                },
                            ),
                        ),
                        modifier = Modifier.padding(insets).consumeWindowInsets(insets),
                        backLabel = stringResource(Res.string.back_to_home),
                        onBack = {
                            val next = navigationState.backToHomeRoot()
                            selectedTab = next.selectedTab
                            homeRoute = next.homeRoute
                        },
                    )
                }
                SharedAppDestination.Backup -> {
                    TimnorSettingsSection(
                        state = settingsState,
                        modifier = Modifier.padding(insets).consumeWindowInsets(insets),
                        onBack = {
                            val next = navigationState.openHomeRoute(SharedHomeRoute.Settings)
                            selectedTab = next.selectedTab
                            homeRoute = next.homeRoute
                        },
                        onCreateBackup = settingsViewModel::createBackup,
                        onRestoreBackup = settingsViewModel::requestBackupRestore,
                        onConfirmRestore = settingsViewModel::restoreBackup,
                        onCancelRestore = settingsViewModel::cancelRestorePreview,
                        onGoToStopwatch = { selectedTab = SharedAppTab.Stopwatch },
                        backLabelOverride = stringResource(Res.string.settings_title),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlannorTabScreen(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(Res.string.plannor_tab)) },
                actions = { PlannorSpotlightHelpButton() })
        },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = MaterialTheme.timnorDimensions.formMaxWidth).fillMaxSize()) { content() }
        }
    }
}
