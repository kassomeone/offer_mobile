package presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import hyper_pay.finishHyperPayActivity
import layoutDirection
import navigator
import presentation.components.InActivityDetector.inactivityTimeoutMillis
import presentation.components.InActivityDetector.lastInteractionTime
import utils.AppConstants
import utils.GlobalDeviceInfo.isMobile
import kotlin.time.Clock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomScaffold(
    title: String,
    showLogo: Boolean = true,
    showInActivityTimer: Boolean = true,
    appBarBackgroundColor : Color = Color.Unspecified,
    contentBackgroundColor : Color = MaterialTheme.colorScheme.background,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
    onBackPressed: (() -> Unit)? = null,
    snackBarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable (PaddingValues) -> Unit
) {

    var showWarning by remember { mutableStateOf(false) }

    /*val currentScreen = navigator.lastItem
    LaunchedEffect(currentScreen){
        setTimerAccToScreen(currentScreen)
    }*/

    CompositionLocalProvider(
        value = LocalLayoutDirection provides layoutDirection
    ) {
        Scaffold(
            modifier = modifier,    // Optional → ensures full background
            containerColor = contentBackgroundColor,
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = appBarBackgroundColor,
                    ),
                    title = {

                        Box(Modifier.fillMaxWidth().padding(end = 20.dp)) {

                            Row(
                                modifier = Modifier.align(Alignment.Center).padding(end = 30.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                if (showLogo){
                                    val iconSize = if (isMobile) 80.dp else 150.dp
                                    LogoIcon(
                                        modifier = Modifier.width(iconSize),
                                    )
                                }

                                Text(
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier,
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (showInActivityTimer){
                                InactivityProgressBar(
                                    lastInteractionTime = lastInteractionTime,
                                    inactivityTimeoutMillis = inactivityTimeoutMillis,
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .size(70.dp),
                                    onTimeout = {
                                        finishHyperPayActivity() // if opened
                                        showWarning = true
                                    }
                                )
                            }

                        }
                    },
                    navigationIcon = {
                        navigationIcon?.let {
                            IconButton(onClick = {
                                if (onBackPressed == null)
                                    navigator?.pop()
                                else
                                    onBackPressed()
                            }) {
                                Icon(
                                    imageVector = navigationIcon,
                                    contentDescription = "Menu"
                                )
                            }
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackBarHostState) },
            content = {

                Column {
                    /*TopBar(
                        title = title,
                        showLogo = showLogo,
                        showInActivityTimer = showInActivityTimer,
                        navigationIcon = navigationIcon,
                        onBackPressed = onBackPressed,
                        modifier = modifier.fillMaxWidth()
                            .padding(top = it.calculateTopPadding() + 20.dp)
                    )*/
                    content(it)
                }


                if (showWarning) {
                    SessionEndingDialog(
                        onContinue = {
                            showWarning = false
                            lastInteractionTime = Clock.System.now().toEpochMilliseconds()
                        },
                        onDismiss = {
                            showWarning = false
                            AppConstants.logoutAndNavigateToLoginScreen()
                        }
                    )
                }
            }
        )
    }
}


/*
fun setTimerAccToScreen(currentScreen : Screen){
    val timer = when(currentScreen){
        KioskLanguageScreen() -> AppConstants.OtpDialogTimeOut
        else ->  AppConstants.NormalTimeOut
    }
}*/
