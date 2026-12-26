package no.timnor.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.savedstate.compose.serialization.serializers.MutableStateSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SerialName("org.examples.time_manager.navigation.AppRoute")
@Serializable
sealed interface AppRoute : NavKey {
    @SerialName("org.examples.time_manager.navigation.AppRoute.Home")
    @Serializable
    data object Home : AppRoute, TopLevelRoute

    @SerialName("org.examples.time_manager.navigation.AppRoute.Stopwatch")
    @Serializable
    data object Stopwatch : AppRoute, TopLevelRoute

    @SerialName("org.examples.time_manager.navigation.AppRoute.Account")
    @Serializable
    data object Account : AppRoute, TopLevelRoute

    @Serializable
    data object ProjectHub : AppRoute, TopLevelRoute

    @Serializable
    data object AccountProjects : AppRoute

    @Serializable
    data object AccountCreateTime : AppRoute

    @SerialName("org.examples.time_manager.navigation.AppRoute.MonthView")
    @Serializable
    data class MonthView(
        val year: Int,
        val month: Int,
        val selectedDay: Int,
    ) : AppRoute

    @SerialName("org.examples.time_manager.navigation.AppRoute.Settings")
    @Serializable
    data object Settings : AppRoute

    @SerialName("org.examples.time_manager.navigation.AppRoute.PlannorAccount")
    @Serializable
    data object PlannorAccount : AppRoute

    @SerialName("org.examples.time_manager.navigation.AppRoute.Projects")
    @Serializable
    data object Projects : AppRoute

    @SerialName("org.examples.time_manager.navigation.AppRoute.ShareTime")
    @Serializable
    data object ShareTime : AppRoute

    @SerialName("org.examples.time_manager.navigation.AppRoute.CreateSharedTime")
    @Serializable
    data object CreateSharedTime : AppRoute

    @SerialName("org.examples.time_manager.navigation.AppRoute.AllocationsReview")
    @Serializable
    data object AllocationsReview : AppRoute

    @SerialName("org.examples.time_manager.navigation.AppRoute.BackupRestore")
    @Serializable
    data object BackupRestore : AppRoute
}

sealed interface TopLevelRoute : NavKey

/** Saveable state for the top-level destinations. */
class NavigationState(
    val homeStack: NavBackStack<NavKey>,
    val stopwatchStack: NavBackStack<NavKey>,
    selectedRoute: MutableState<NavKey>,
    val accountStack: NavBackStack<NavKey> = NavBackStack(AppRoute.Account),
    val projectStack: NavBackStack<NavKey> = NavBackStack(AppRoute.ProjectHub),
) {
    private val routeState = selectedRoute
    var selectedTopLevelRoute: TopLevelRoute
        get() = routeState.value as TopLevelRoute
        private set(value) {
            routeState.value = value
        }

    val backStacks: Map<TopLevelRoute, NavBackStack<NavKey>>
        get() = mapOf(
            AppRoute.Home to homeStack,
            AppRoute.Stopwatch to stopwatchStack,
            AppRoute.Account to accountStack,
            AppRoute.ProjectHub to projectStack,
        )

    fun select(route: TopLevelRoute) {
        selectedTopLevelRoute = route
    }

    @Composable
    fun toDecoratedEntries(
        entryProvider: (NavKey) -> NavEntry<NavKey>,
    ): List<NavEntry<NavKey>> {
        val decoratedStacks = backStacks.mapValues { (_, stack) ->
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                    rememberViewModelStoreNavEntryDecorator<NavKey>(),
                ),
                entryProvider = entryProvider,
            )
        }
        return if (selectedTopLevelRoute == AppRoute.Home) {
            decoratedStacks.getValue(AppRoute.Home)
        } else {
            decoratedStacks.getValue(AppRoute.Home) + decoratedStacks.getValue(selectedTopLevelRoute)
        }
    }
}

@Composable
fun rememberNavigationState(): NavigationState {
    val selectedRoute = rememberSerializable(
        serializer = MutableStateSerializer(NavKeySerializer()),
    ) { mutableStateOf<NavKey>(AppRoute.Home) }
    val homeStack = rememberNavBackStack(AppRoute.Home)
    val stopwatchStack = rememberNavBackStack(AppRoute.Stopwatch)
    val accountStack = rememberNavBackStack(AppRoute.Account)
    val projectStack = rememberNavBackStack(AppRoute.ProjectHub)
    return remember(homeStack, stopwatchStack, accountStack, projectStack, selectedRoute) {
        NavigationState(homeStack, stopwatchStack, selectedRoute, accountStack, projectStack)
    }
}
