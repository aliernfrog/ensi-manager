package com.aliernfrog.ensimanager.ui.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aliernfrog.ensimanager.R
import com.aliernfrog.ensimanager.domain.APIState
import com.aliernfrog.ensimanager.domain.AppState
import com.aliernfrog.ensimanager.ui.component.api.ProfileIcon
import io.github.aliernfrog.shared.ui.component.AppModalBottomSheet
import io.github.aliernfrog.shared.ui.component.ButtonIcon
import io.github.aliernfrog.shared.ui.component.IconButtonWithTooltip
import io.github.aliernfrog.shared.ui.component.VerticalSegmentor
import io.github.aliernfrog.shared.ui.component.expressive.ExpressiveButtonRow
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSwitchSheet(
    sheetState: SheetState,
    onNavigateSettingsRequest: () -> Unit,
    onNavigateApiProfilesRequest: () -> Unit
) {
    val appState = koinInject<AppState>()
    val apiState = koinInject<APIState>()
    val scope = rememberCoroutineScope()

    val apiProfiles = apiState.apiProfiles.collectAsStateWithLifecycle().value

    AppModalBottomSheet(
        sheetState = sheetState
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            modifier = Modifier
                .align(Alignment.End)
                .padding(horizontal = 12.dp)
        ) {
            OutlinedButton(
                shapes = ButtonDefaults.shapes(),
                onClick = { scope.launch {
                    onNavigateApiProfilesRequest()
                    sheetState.hide()
                } }
            ) {
                ButtonIcon(
                    rememberVectorPainter(Icons.Default.ManageAccounts)
                )
                Text(stringResource(R.string.profileSwitcher_manageProfiles))
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val onSettingsClick: () -> Unit = {
                    scope.launch {
                        onNavigateSettingsRequest()
                        sheetState.hide()
                        appState.showUpdateNotification = false
                    }
                }

                OutlinedButton(
                    shapes = ButtonDefaults.shapes(),
                    onClick = onSettingsClick
                ) {
                    ButtonIcon(
                        rememberVectorPainter(Icons.Default.Settings)
                    )
                    Text(stringResource(R.string.settings))
                }

                if (appState.showUpdateNotification) Text(
                    text = stringResource(R.string.profileSwitcher_update),
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable(onClick = onSettingsClick)
                        .padding(
                            vertical = 2.dp,
                            horizontal = 4.dp
                        )
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        val profileButtons: List<@Composable () -> Unit> = apiProfiles.filter {
            !it.hide || apiState.showHiddenProfiles
        }.map { profile -> {
            val isAvailable = profile.isAvailable
            val profileColor = remember(profile) {
                Color(profile.color)
            }

            ExpressiveButtonRow(
                title = profile.name,
                enabled = isAvailable,
                icon = {
                    ProfileIcon(
                        profileName = profile.name,
                        model = profile.endpoints?.metadata?.iconURL,
                        containerColor = profileColor,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                trailingComponent = {
                    if (isAvailable) RadioButton(
                        selected = apiState.chosenProfile?.id == profile.id,
                        onClick = { apiState.chosenProfile = profile }
                    )
                    else if (profile.isFetching) CircularProgressIndicator()
                    else IconButtonWithTooltip(
                        icon = rememberVectorPainter(Icons.Default.Refresh),
                        contentDescription = stringResource(R.string.profiles_fetch),
                        onClick = { scope.launch { profile.fetchAPIEndpoints() } }
                    )
                }
            ) {
                if (isAvailable) scope.launch {
                    apiState.chosenProfile = profile
                    sheetState.hide()
                }
            }
        } }

        VerticalSegmentor(
            *profileButtons.toTypedArray(),
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}