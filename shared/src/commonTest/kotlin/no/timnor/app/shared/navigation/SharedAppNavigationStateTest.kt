package no.timnor.app.shared.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class SharedAppNavigationStateTest {
    @Test
    fun projectsIsSeparateFromAccountAndPreservesHomeRoute() {
        val home = SharedAppNavigationState().openHomeRoute(SharedHomeRoute.MonthView)
        val projects = home.selectTab(SharedAppTab.Projects)
        assertEquals(SharedAppDestination.Projects, projects.destination)
        assertEquals(SharedAppDestination.Plannor, projects.selectTab(SharedAppTab.Plannor).destination)
        assertEquals(SharedAppDestination.MonthView, projects.onPlatformBack()?.destination)
        assertEquals(SharedAppDestination.MonthView, projects.selectTab(SharedAppTab.Home).destination)
    }

    @Test
    fun returningToHomeTabRestoresItsNestedRoute() {
        val settings = SharedAppNavigationState().openHomeRoute(SharedHomeRoute.Settings)
        val stopwatch = settings.selectTab(SharedAppTab.Stopwatch)

        assertEquals(SharedAppDestination.Stopwatch, stopwatch.destination)
        assertEquals(SharedAppDestination.Settings, stopwatch.selectTab(SharedAppTab.Home).destination)
    }

    @Test
    fun homeReselectionPopsOneNestedHomeRoute() {
        val nested = SharedAppNavigationState().openHomeRoute(SharedHomeRoute.MonthView)

        assertEquals(SharedAppDestination.Home, nested.selectTab(SharedAppTab.Home).destination)
    }

    @Test
    fun openingAndBackingOutOfHomeRoutesSelectsTheHomeTab() {
        val stopwatch = SharedAppNavigationState().selectTab(SharedAppTab.Stopwatch)
        val month = stopwatch.openHomeRoute(SharedHomeRoute.MonthView)

        assertEquals(SharedAppTab.Home, month.selectedTab)
        assertEquals(SharedAppDestination.MonthView, month.destination)
        assertEquals(SharedAppDestination.Home, month.backToHomeRoot().destination)
    }

    @Test
    fun platformBackPopsNestedHomeRouteButDoesNothingAtRootOrOnStopwatch() {
        val month = SharedAppNavigationState().openHomeRoute(SharedHomeRoute.MonthView)
        val stopwatch = SharedAppNavigationState().selectTab(SharedAppTab.Stopwatch)

        assertEquals(SharedAppDestination.Home, month.onPlatformBack()?.destination)
        assertEquals(null, SharedAppNavigationState().onPlatformBack())
        assertEquals(null, stopwatch.onPlatformBack())
    }

    @Test
    fun backupIsNestedInsideSettingsAndBackReturnsOneScreenAtATime() {
        val settings = SharedAppNavigationState().openHomeRoute(SharedHomeRoute.Settings)
        val backup = settings.openHomeRoute(SharedHomeRoute.Backup)

        assertEquals(SharedAppDestination.Backup, backup.destination)
        assertEquals(SharedAppDestination.Settings, backup.onPlatformBack()?.destination)
        assertEquals(SharedAppDestination.Home, settings.onPlatformBack()?.destination)
    }

    @Test
    fun switchingTabsPreservesTheCurrentSettingsDestination() {
        val backup = SharedAppNavigationState()
            .openHomeRoute(SharedHomeRoute.Settings)
            .openHomeRoute(SharedHomeRoute.Backup)

        val stopwatch = backup.selectTab(SharedAppTab.Stopwatch)
        assertEquals(SharedAppDestination.Stopwatch, stopwatch.destination)
        assertEquals(SharedAppDestination.Backup, stopwatch.selectTab(SharedAppTab.Home).destination)
    }

    @Test
    fun plannorTabRestoresTheHomeRouteAndBackReturnsToIt() {
        val state = SharedAppNavigationState().openHomeRoute(SharedHomeRoute.Backup)
        val account = state.selectTab(SharedAppTab.Plannor)
        assertEquals(SharedAppDestination.Plannor, account.destination)
        assertEquals(SharedAppDestination.Backup, account.selectTab(SharedAppTab.Home).destination)
        assertEquals(SharedAppDestination.Backup, account.onPlatformBack()?.destination)
        assertEquals(SharedAppDestination.Plannor, account.selectTab(SharedAppTab.Stopwatch)
            .selectTab(SharedAppTab.Plannor).destination)
    }

    @Test
    fun navigationContentAlphaMatchesLegacySelectedAndUnselectedStates() {
        assertEquals(1f, sharedNavigationContentAlpha(selected = true))
        assertEquals(0.55f, sharedNavigationContentAlpha(selected = false))
    }
}
