package com.aliernfrog.ensimanager.util

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation3.ui.NavDisplay
import com.aliernfrog.ensimanager.R
import com.aliernfrog.ensimanager.data.api.APIEndpoints
import com.aliernfrog.ensimanager.impl.api.APIProfile
import com.aliernfrog.ensimanager.domain.StringsState
import com.aliernfrog.ensimanager.util.extension.removeLastIfMultiple
import io.github.aliernfrog.shared.ui.screen.settings.SettingsDestination
import io.github.aliernfrog.shared.ui.screen.settings.category
import io.github.aliernfrog.shared.util.SharedStringResolvable
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

class NavController {
    companion object {
        val INITIAL_DESTINATION = Destination.Profiles
        val INITIAL_MAIN_DESTINATION = MainDestination.DASHBOARD
    }

    val backStack = mutableStateListOf<Any>(INITIAL_DESTINATION)
    var currentMainDestination by mutableStateOf(INITIAL_MAIN_DESTINATION)
    val isAtMainDestination
        get() = backStack.last() == MainDestinationGroup

    fun add(
        navEntry: Any,
        clearBackStack: Boolean = navEntry is MainDestination
    ) {
        if (navEntry is MainDestination) {
            currentMainDestination = navEntry
            navigateToMainDestination(clearBackStack = clearBackStack)
            return
        }
        backStack.add(navEntry)
        if (clearBackStack) backStack.removeAll { it != navEntry }
    }

    fun navigateToMainDestination(clearBackStack: Boolean = true) {
        if (!backStack.contains(MainDestinationGroup))
            backStack.add(MainDestinationGroup)
        if (clearBackStack) backStack.removeAll { it != MainDestinationGroup }
    }

    fun removeLastIfMultiple() = backStack.removeLastIfMultiple()
}

object MainDestinationGroup

enum class MainDestination(
    @StringRes val label: Int,
    val vectorFilled: ImageVector,
    val vectorOutlined: ImageVector,
    val isAvailableInEndpoints: (APIEndpoints) -> Boolean,
    val floatingActionButton: (@Composable (modifier: Modifier, isFloatingBar: Boolean) -> Unit)? = null
) {
    DASHBOARD(
        label = R.string.dashboard,
        vectorFilled = Icons.Default.Home,
        vectorOutlined = Icons.Outlined.Home,
        isAvailableInEndpoints = {
            it.getDashboard != null
        }
    ),

    @OptIn(ExperimentalMaterial3Api::class)
    STRINGS(
        label = R.string.strings,
        vectorFilled = Icons.AutoMirrored.Filled.MenuBook,
        vectorOutlined = Icons.AutoMirrored.Outlined.MenuBook,
        isAvailableInEndpoints = {
            it.getStrings != null
        },
        floatingActionButton = { modifier, _ ->
            val stringsState = koinInject<StringsState>()
            val scope = rememberCoroutineScope()

            FloatingActionButton(
                modifier = modifier,
                onClick = { scope.launch {
                    stringsState.addStringSheetState.show()
                } }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.strings_add)
                )
            }
        }
    ),

    LOGS(
        label = R.string.logs,
        vectorFilled = Icons.Default.Terminal,
        vectorOutlined = Icons.Outlined.Terminal,
        isAvailableInEndpoints = {
            it.getLogs != null
        }
    )
}

sealed class Destination {
    object Profiles : Destination()
    class Profile(val data: ProfileScreenData) : Destination()
    object Updates : Destination()
}

data class ProfileScreenData(
    val editingProfile: APIProfile?
)

class AppSettingsDestination {
    companion object {
        val api = SettingsDestination(
            title = SharedStringResolvable.Resource(R.string.settings_api),
            description = SharedStringResolvable.Resource(R.string.settings_api_description),
            icon = Icons.Rounded.Api,
            iconContainerColor = Color.Gray
        )

        val security = SettingsDestination(
            title = SharedStringResolvable.Resource(R.string.settings_security),
            description = SharedStringResolvable.Resource(R.string.settings_security_description),
            icon = Icons.Rounded.Lock,
            iconContainerColor = Color.Red,
        )
    }
}

val appSettingsCategories = listOf(
    category(
        title = SharedStringResolvable.Resource(R.string.settings_category_api)
    ) {
        +AppSettingsDestination.api
        +AppSettingsDestination.security
    },

    category(
        title = SharedStringResolvable.Resource(R.string.settings_category_app)
    ) {
        +SettingsDestination.appearance
        +SettingsDestination.experimental
        +SettingsDestination.about
    }
)

val slideTransitionMetadata = NavDisplay.transitionSpec {
    slideIntoContainer(
        AnimatedContentTransitionScope.SlideDirection.Start
    ) + fadeIn() togetherWith slideOutOfContainer(
        AnimatedContentTransitionScope.SlideDirection.Start
    ) + fadeOut()
} + NavDisplay.popTransitionSpec {
    slideIntoContainer(
        AnimatedContentTransitionScope.SlideDirection.End
    ) togetherWith slideOutOfContainer(
        AnimatedContentTransitionScope.SlideDirection.End
    )
} + NavDisplay.predictivePopTransitionSpec {
    slideIntoContainer(
        AnimatedContentTransitionScope.SlideDirection.End
    ) togetherWith slideOutOfContainer(
        AnimatedContentTransitionScope.SlideDirection.End
    )
}

val slideVerticalTransitionMetadata = NavDisplay.transitionSpec {
    slideInVertically(
        initialOffsetY = { it }
    ) + fadeIn() togetherWith slideOutVertically(
        targetOffsetY = { -it }
    ) + fadeOut()
} + NavDisplay.popTransitionSpec {
    slideInVertically(
        initialOffsetY = { -it }
    ) + fadeIn() togetherWith slideOutVertically(
        targetOffsetY = { -it }
    ) + fadeOut()
} + NavDisplay.predictivePopTransitionSpec {
    slideInVertically(
        initialOffsetY = { -it }
    ) + fadeIn() togetherWith slideOutVertically(
        targetOffsetY = { it }
    ) + fadeOut()
}

enum class NavigationBarType {
    HIDDEN,
    BOTTOM_BAR,
    SIDE_RAIL
}