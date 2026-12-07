package com.aliernfrog.ensimanager.ui.screen.profiles

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MiscellaneousServices
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aliernfrog.ensimanager.R
import com.aliernfrog.ensimanager.ui.component.api.ProfileIcon
import com.aliernfrog.ensimanager.ui.dialog.api.crypto.togglePasswordVisibilityText
import com.aliernfrog.ensimanager.ui.dialog.api.ssl.CertConfirmationDialog
import com.aliernfrog.ensimanager.ui.viewmodel.profiles.ProfileViewModel
import com.aliernfrog.ensimanager.util.extension.contrastingContentColor
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.aliernfrog.shared.ui.component.AppScaffoldNoContentPadding
import io.github.aliernfrog.shared.ui.component.AppSmallTopBar
import io.github.aliernfrog.shared.ui.component.FadeVisibility
import io.github.aliernfrog.shared.ui.component.IconButtonWithTooltip
import io.github.aliernfrog.shared.ui.component.VerticalSegmentor
import io.github.aliernfrog.shared.ui.component.expressive.ExpressiveRowIcon
import io.github.aliernfrog.shared.ui.component.expressive.ExpressiveSection
import io.github.aliernfrog.shared.ui.component.expressive.ExpressiveSwitchRow
import io.github.aliernfrog.shared.ui.component.form.ExpandableRow
import io.github.aliernfrog.shared.ui.component.util.AnimatedVisibilityShadowWorkaround
import io.github.aliernfrog.shared.ui.component.util.BottomSpacer
import io.github.aliernfrog.shared.ui.theme.AppFABPadding
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    vm: ProfileViewModel,
    onNavigateBackRequest: () -> Unit
) {
    val windowInfo = LocalWindowInfo.current
    val colorPickerController = rememberColorPickerController()
    val hazeState = rememberHazeState()
    val existingProfiles = vm.apiState.apiProfiles.collectAsStateWithLifecycle().value
    val textFieldColors = TextFieldDefaults.colors().copy(
        unfocusedContainerColor = Color.Transparent,
        focusedContainerColor = Color.Transparent
    )

    val isNameUnique = !existingProfiles.any {
        it.name == vm.name && it.id != vm.editingProfile?.id
    }
    val isURLUnique = !existingProfiles.any {
        it.endpointsURL == vm.endpointsURL && it.id != vm.editingProfile?.id
    }
    val isEndpointUnsecure by remember { derivedStateOf {
        vm.endpointsURL.let {
            it.contains("://") && !it.startsWith("https://", ignoreCase = true)
        }
    } }
    val valid by remember { derivedStateOf {
        vm.name.isNotEmpty() && vm.endpointsURL.isNotEmpty() && isNameUnique && isURLUnique
    } }

    val color = remember(vm.color) {
        Color(vm.color)
    }

    var previewColor by remember {
        mutableStateOf<Color?>(null)
    }

    vm.certDialogProfile?.let { profile ->
        CertConfirmationDialog(
            profile = profile,
            onTrust = {
                vm.saveProfile(profile)
            },
            onDismissRequest = { vm.certDialogProfile = null }
        )
    }

    LaunchedEffect(previewColor) {
        if (previewColor != null) {
            delay(3000.milliseconds)
            previewColor = null
        }
    }

    AppScaffoldNoContentPadding(
        topBar = { scrollBehavior ->
            AppSmallTopBar(
                title = vm.editingProfile?.name
                    ?: stringResource(R.string.profile_title_adding),
                hazeState = hazeState,
                scrollBehavior = scrollBehavior,
                onNavigationClick = onNavigateBackRequest
            )
        },
        floatingActionButton = {
            AnimatedVisibilityShadowWorkaround(
                visible = valid && !vm.insetsManager.isImeVisible,
                modifier = Modifier.navigationBarsPadding()
            ) {
                SmallExtendedFloatingActionButton(
                    onClick = {
                        vm.saveProfile(null)
                    },
                    icon = {
                        Icon(Icons.Default.Save, null)
                    },
                    text = {
                        Text(stringResource(R.string.profile_save))
                    }
                )
            }
        },
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .navigationBarsPadding()
        ) {
            ProfileIcon(
                profileName = vm.name,
                model = if (previewColor == null) vm.editingProfile?.endpoints?.metadata?.iconURL
                else null,
                containerColor = previewColor ?: color,
                size = 150.dp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(16.dp)
                    .clip(CircleShape)
            )

            FadeVisibility(
                visible = isEndpointUnsecure
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .size(32.dp)
                        )
                        Text(
                            text = stringResource(R.string.api_ssl_trustNew_notSecure),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            ExpressiveSection(
                title = stringResource(R.string.profile_appearance),
                leadingIcon = rememberVectorPainter(Icons.Rounded.Palette)
            ) {
                VerticalSegmentor(
                    {
                        TextField(
                            value = vm.name,
                            onValueChange = { vm.name = it },
                            label = { Text(stringResource(R.string.profile_appearance_name)) },
                            leadingIcon = {
                                ExpressiveRowIcon(
                                    painter = rememberVectorPainter(Icons.AutoMirrored.Rounded.Label),
                                    modifier = Modifier.padding(start = 18.dp, end = 12.dp)
                                )
                            },
                            supportingText = if (!isNameUnique) { {
                                Text(stringResource(R.string.profile_appearance_name_alreadyExists))
                            } } else null,
                            colors = textFieldColors,
                            isError = !isNameUnique,
                            readOnly = vm.fetching,
                            modifier = Modifier
                                .animateContentSize()
                                .fillMaxWidth()
                        )
                    },
                    {
                        var colorSelectionExpanded by rememberSaveable { mutableStateOf(false) }
                        ExpandableRow(
                            expanded = colorSelectionExpanded,
                            title = stringResource(R.string.profile_appearance_color),
                            description = stringResource(R.string.profile_appearance_color_description),
                            icon = {
                                val shownColor = previewColor ?: color
                                ExpressiveRowIcon(
                                    painter = rememberVectorPainter(Icons.Rounded.Colorize),
                                    containerColor = shownColor,
                                    contentColor = shownColor.contrastingContentColor
                                )
                            },
                            onClickHeader = {
                                colorSelectionExpanded = !colorSelectionExpanded
                            }
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                val effectiveWidth = if (constraints.hasBoundedWidth) maxWidth else windowInfo.containerDpSize.width
                                val effectiveHeight = if (constraints.hasBoundedHeight) maxHeight else windowInfo.containerDpSize.height
                                val smallestSize = minOf(effectiveWidth, effectiveHeight)
                                HsvColorPicker(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp)
                                        .height(smallestSize)
                                        .width(smallestSize),
                                    controller = colorPickerController,
                                    initialColor = remember { color },
                                    onColorChanged = { colorEnvelope ->
                                        previewColor = colorEnvelope.color
                                    },
                                    onFinish = {
                                        previewColor?.let {
                                            vm.color = it.toArgb()
                                            previewColor = null
                                        }
                                    }
                                )
                            }
                        }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            ExpressiveSection(
                title = stringResource(R.string.profile_configuration),
                leadingIcon = rememberVectorPainter(Icons.Rounded.Tune)
            ) {
                VerticalSegmentor(
                    {
                        TextField(
                            value = vm.endpointsURL,
                            onValueChange = { vm.endpointsURL = it },
                            label = { Text(stringResource(R.string.profile_configuration_endpointsURL)) },
                            leadingIcon = {
                                ExpressiveRowIcon(
                                    painter = rememberVectorPainter(Icons.Rounded.Api),
                                    modifier = Modifier.padding(start = 18.dp, end = 12.dp)
                                )
                            },
                            supportingText = {
                                Text(stringResource(
                                    if (isURLUnique) R.string.profile_configuration_endpointsURL_info
                                    else R.string.profile_configuration_endpointsURL_alreadyExists
                                ))
                            },
                            colors = textFieldColors,
                            isError = !isURLUnique,
                            singleLine = true,
                            readOnly = vm.fetching,
                            modifier = Modifier
                                .animateContentSize()
                                .fillMaxWidth()
                        )
                    },
                    {
                        SecureTextField(
                            state = vm.authorizationFieldState,
                            label = { Text(stringResource(R.string.profile_configuration_authorization)) },
                            leadingIcon = {
                                ExpressiveRowIcon(
                                    painter = rememberVectorPainter(Icons.Rounded.Key),
                                    modifier = Modifier.padding(start = 18.dp, end = 12.dp)
                                )
                            },
                            textObfuscationMode = if (vm.showAuthorization) TextObfuscationMode.Visible
                            else TextObfuscationMode.RevealLastTyped,
                            supportingText = { Text(stringResource(R.string.profile_configuration_authorization_info)) },
                            trailingIcon = {
                                IconButtonWithTooltip(
                                    icon = rememberVectorPainter(
                                        if (vm.showAuthorization) Icons.Rounded.VisibilityOff
                                        else Icons.Rounded.Visibility
                                    ),
                                    contentDescription = togglePasswordVisibilityText(vm.showAuthorization),
                                    onClick = {
                                        vm.showAuthorization = !vm.showAuthorization
                                    }
                                )
                            },
                            colors = textFieldColors,
                            keyboardOptions = KeyboardOptions.Default.copy(
                                keyboardType = if (vm.showAuthorization) KeyboardType.Text else KeyboardType.Password
                            ),
                            modifier = Modifier
                                .animateContentSize()
                                .fillMaxWidth()
                        )
                    },
                    {
                        TextField(
                            value = vm.sha256,
                            onValueChange = { vm.sha256 = it },
                            label = { Text(stringResource(R.string.profile_configuration_sha256)) },
                            leadingIcon = {
                                ExpressiveRowIcon(
                                    painter = rememberVectorPainter(Icons.Rounded.VerifiedUser),
                                    modifier = Modifier.padding(start = 18.dp, end = 12.dp)
                                )
                            },
                            supportingText = {
                                Text(stringResource(
                                    if (isEndpointUnsecure) R.string.profile_configuration_sha256_notHttps else R.string.profile_configuration_sha256_info
                                ))
                            },
                            colors = textFieldColors,
                            enabled = !isEndpointUnsecure,
                            readOnly = vm.fetching,
                            modifier = Modifier
                                .animateContentSize()
                                .fillMaxWidth()
                        )
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            ExpressiveSection(
                title = stringResource(R.string.profile_behavior),
                leadingIcon = rememberVectorPainter(Icons.Rounded.MiscellaneousServices)
            ) {
                VerticalSegmentor(
                    {
                        ExpressiveSwitchRow(
                            title = stringResource(R.string.profile_behavior_fetchManually),
                            description = stringResource(R.string.profile_behavior_fetchManually_description),
                            icon = {
                                ExpressiveRowIcon(
                                    rememberVectorPainter(Icons.Rounded.Refresh)
                                )
                            },
                            checked = vm.manualFetch,
                            onCheckedChange = { vm.manualFetch = it }
                        )
                    },{
                        ExpressiveSwitchRow(
                            title = stringResource(R.string.profile_behavior_hide),
                            description = stringResource(R.string.profile_behavior_hide_description),
                            icon = {
                                ExpressiveRowIcon(
                                    rememberVectorPainter(Icons.Rounded.VisibilityOff)
                                )
                            },
                            checked = vm.hide,
                            onCheckedChange = { vm.hide = it }
                        )
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            BottomSpacer(Modifier.padding(
                bottom = AppFABPadding
            ))
        }
    }
}