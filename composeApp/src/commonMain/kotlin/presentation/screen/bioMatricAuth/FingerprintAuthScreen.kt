package presentation.screen.bioMatricAuth

import SharedHelper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import globalCoroutineScope
import kotlinx.coroutines.launch
import navigator
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.ic_touch_id
import org.jetbrains.compose.resources.painterResource
import presentation.BioMatricAuth.AuthResult
import presentation.BioMatricAuth.FingerprintAuth
import presentation.components.CustomButton
import presentation.components.CustomScaffold
import showSuccessMessage
import utils.AppColors
import utils.AppConstants
import utils.Utils
import utils.language.language_manager.LanguageManager

class BioMatricAuth(val isFromSetting: Boolean = false) : Screen {

    @Composable
    override fun Content() {
        val fingerprintAuth = remember { FingerprintAuth() }
        val isAvailable by remember { derivedStateOf { fingerprintAuth.isFingerprintAvailable() } }

        CustomScaffold(
            title = "",
            navigationIcon = if (isFromSetting) Icons.AutoMirrored.Filled.KeyboardArrowLeft else null,
            content = {
                Column(
                    modifier = Modifier
                        .padding(
                            top = it.calculateTopPadding(),
                            bottom = WindowInsets.navigationBars.asPaddingValues()
                                .calculateBottomPadding()
                        )
                ) {
                    FaceScanScreen(
                        onEnableClick = {
                            globalCoroutineScope.launch {
                                when (fingerprintAuth.authenticate()) {
                                    is AuthResult.Success -> {
                                        showSuccessMessage(LanguageManager.currentStrings.enabled)
                                        SharedHelper.put(
                                            AppConstants.SharedPreferenceKeys.BIOMETRIC_LOGIN_ENABLED,
                                            true
                                        )

                                        Utils.finishAndGoBackBehindAuth()


                                        /*if (isFromSetting) {
                                            navigator?.pop()
                                        } else{
                                            HomeScreen().launch(replaceAll = true)
                                        }*/

                                    }

                                    is AuthResult.Error -> {}
                                    is AuthResult.Help -> {}
                                    AuthResult.Failed -> {}
                                    AuthResult.Cancelled -> {}
                                }
                            }
                        }, onLaterClick = {

                            Utils.finishAndGoBackBehindAuth()

                            //navigator?.pop()


                           /* if (isFromSetting) {
                                navigator?.pop()
                            } else
                                HomeScreen().launch(replaceAll = true)*/

                        }
                    )
                }

            }
        )
    }
}



@Composable
fun FaceScanScreen(
    onEnableClick: () -> Unit,
    onLaterClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Circular face icon area
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .aspectRatio(1f)
                            .background(Color(0xFFF2F2F7), shape = CircleShape)
                            .border(1.dp, Color(0xFFE5E5EA), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_touch_id),
                            contentDescription = "Face ID Icon",
                            tint = AppColors.AppColor,
                            modifier = Modifier.size(100.dp)
                        )
                    }

                    Spacer(Modifier.height(40.dp))

                    // Title
                    Text(
                        text = LanguageManager.currentStrings.enableFingerPrintForQuickAndSecureAccess,
                        color = AppColors.myTextColor,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )


                    // subtitle
                    Text(
                        text = LanguageManager.currentStrings.loginInstantlyWithoutTypingYourPassword,
                        color = AppColors.myTextColor,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

            }


            CustomButton(
                onClick = onEnableClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shapeRadius = 25.dp,
                text = LanguageManager.currentStrings.enable
            )

            Spacer(Modifier.height(10.dp))

            CustomButton(
                onClick = onLaterClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shapeRadius = 25.dp,
                text = LanguageManager.currentStrings.cancel
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}


@Composable
fun FingerprintAuthScreen(
    onAuthSuccess: () -> Unit,
    onAuthFailed: (String) -> Unit = {}
) {
    var authState by remember { mutableStateOf<AuthState>(AuthState.Idle) }
    val fingerprintAuth = remember { FingerprintAuth() }

    val isAvailable = remember { fingerprintAuth.isFingerprintAvailable() }

    LaunchedEffect(Unit) {
        if (isAvailable) {
            authState = AuthState.Authenticating
        }
    }

    when (authState) {
        AuthState.Idle -> {
            IdleState(isAvailable, onAuthenticate = {
                authState = AuthState.Authenticating
            })
        }

        AuthState.Authenticating -> {
            AuthenticatingState(
                fingerprintAuth = fingerprintAuth,
                onAuthSuccess = {
                    authState = AuthState.Success
                    onAuthSuccess()
                },
                onAuthError = { error ->
                    authState = AuthState.Error(error)
                    onAuthFailed(error)
                }
            )
        }

        is AuthState.Error -> {
            ErrorState(
                errorMessage = (authState as AuthState.Error).message,
                onRetry = {
                    authState = AuthState.Authenticating
                }
            )
        }

        AuthState.Success -> {
            SuccessState()
        }
    }
}

@Composable
fun IdleState(
    isAvailable: Boolean,
    onAuthenticate: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isAvailable) {
                    "Fingerprint Authentication Available"
                } else {
                    "Fingerprint Not Available"
                },
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isAvailable) {
                Button(onClick = onAuthenticate) {
                    Text("Authenticate with Fingerprint")
                }
            }
        }
    }
}

@Composable
fun AuthenticatingState(
    fingerprintAuth: FingerprintAuth,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    LaunchedEffect(fingerprintAuth) {
        when (val result = fingerprintAuth.authenticate()) {
            is AuthResult.Success -> onAuthSuccess()
            is AuthResult.Error -> onAuthError(result.message)
            AuthResult.Cancelled -> onAuthError("Authentication cancelled")
            AuthResult.Failed -> onAuthError("Authentication failed")
            is AuthResult.Help -> onAuthError(result.helpMessage)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text("Waiting for fingerprint...")
        }
    }
}

@Composable
private fun ErrorState(
    errorMessage: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Authentication Failed: $errorMessage",
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Text("Try Again")
            }
        }
    }
}

@Composable
private fun SuccessState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Authentication Successful!")
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Authenticating : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}