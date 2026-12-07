package com.aliernfrog.ensimanager.ui.dialog.api.crypto

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aliernfrog.ensimanager.R
import io.github.aliernfrog.shared.ui.component.IconButtonWithTooltip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncryptionDialog(
    onDismissRequest: () -> Unit,
    onEncryptRequest: (password: String, onFinish: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val passwordFieldState = rememberTextFieldState()
    val confirmationPasswordFieldState = rememberTextFieldState()
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var encrypting by rememberSaveable { mutableStateOf(false) }

    val passwordMatches by remember { derivedStateOf {
        passwordFieldState.text.toString() == confirmationPasswordFieldState.text.toString()
    } }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                onClick = {
                    encrypting = true
                    onEncryptRequest(
                        passwordFieldState.text.toString()
                    ) {
                        encrypting = false
                    }
                },
                shapes = ButtonDefaults.shapes(),
                enabled = !encrypting && passwordMatches && confirmationPasswordFieldState.text.isNotEmpty()
            ) {
                Box {
                    Text(
                        text = stringResource(R.string.api_crypto_encrypt_do),
                        modifier = Modifier.alpha(if (encrypting) 0f else 1f)
                    )
                    if (encrypting) CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.Center),
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest,
                shapes = ButtonDefaults.shapes(),
                enabled = !encrypting
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        icon = {
          Icon(
              imageVector = Icons.Default.Lock,
              contentDescription = null
          )
        },
        title = {
            Text(stringResource(R.string.api_crypto_encrypt_setPassword))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedSecureTextField(
                    state = passwordFieldState,
                    textObfuscationMode = if (showPassword) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
                    enabled = !encrypting,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(stringResource(R.string.api_crypto_encrypt_password))
                    },
                    trailingIcon = {
                        IconButtonWithTooltip(
                            icon = rememberVectorPainter(
                                if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility
                            ),
                            contentDescription = togglePasswordVisibilityText(passwordVisible = showPassword),
                            onClick = {
                                showPassword = !showPassword
                            }
                        )
                    }
                )

                OutlinedSecureTextField(
                    state = confirmationPasswordFieldState,
                    textObfuscationMode = if (showPassword) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
                    enabled = !encrypting,
                    modifier = Modifier.fillMaxWidth(),
                    isError = !passwordMatches && confirmationPasswordFieldState.text.isNotEmpty(),
                    label = {
                        Text(stringResource(R.string.api_crypto_encrypt_confirmationPassword))
                    },
                    supportingText = if (!passwordMatches && confirmationPasswordFieldState.text.isNotEmpty()) { {
                        Text(stringResource(R.string.api_crypto_encrypt_confirmationPassword_fail))
                    } } else null
                )
            }
        },
        modifier = modifier
    )
}

@Composable
fun togglePasswordVisibilityText(passwordVisible: Boolean): String = stringResource(
    if (passwordVisible) R.string.action_password_hide else R.string.action_password_show
)