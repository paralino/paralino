package app.paralino.android.ui.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.ScaffoldState
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import app.paralino.android.app_rating.AppRatingPresenter
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import app.paralino.android.ui.navigation.AppScreen
import app.paralino.android.ui.navigation.MainNavHost
import app.paralino.android.ui.navigation.loggedOutEntries
import app.paralino.android.ui.navigation.rememberAppEntryDecorators
import app.paralino.core.resources.moko.*
import app.paralino.core.app_update.AppUpdateStatus
import app.paralino.core.domain.user.AppAccountState
import app.paralino.core.logg
import app.paralino.core.models.Resource
import app.paralino.core.presentation.main.MainActivityUiEvent
import app.paralino.core.presentation.main.MainViewModel
import app.paralino.core.ui.CoreUiState
import app.paralino.core.ui.components.AppSnackbar
import app.paralino.core.ui.components.EncryptedImageLoader
import app.paralino.core.ui.components.LocalEncryptedImageLoader
import app.paralino.core.ui.components.MessageDispatcherEffect
import app.paralino.core.presentation.common.AlertDialogAction
import app.paralino.core.ui.components.dialogs.LoadingDialog
import app.paralino.core.ui.components.dialogs.Show
import app.paralino.core.utils.DeeplinkType
import app.paralino.core.presentation.billing.BillingScreenSourceType
import app.paralino.core.ui.theme.AppTheme
import dev.icerock.moko.resources.compose.stringResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : AppCompatActivity() {

    private val vm: MainViewModel by viewModel()
    private val appRatingPresenter: AppRatingPresenter by inject()
    private val encryptedImageLoader: EncryptedImageLoader by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalEncryptedImageLoader provides encryptedImageLoader) {
                RootApp(
                    vm = vm,
                    onAppClose = { finishAffinity() }
                )
            }
        }
        handleExtraDeeplink(intent?.data)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                appRatingPresenter.ratingEvent.collectLatest {
                    if (it != null) {
                        appRatingPresenter.triggerAppRatingDialog(this@MainActivity)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleExtraDeeplink(intent.data)
    }

    private fun handleExtraDeeplink(deeplinkUri: Uri?) {
        vm.setDeeplink(DeeplinkType.parse(deeplinkUri?.toString()))
    }
}

@Composable
fun RootApp(
    vm: MainViewModel,
    onAppClose: () -> Unit
) {
    AppTheme {
        val scaffoldState = rememberScaffoldState()
        val uiScope = rememberCoroutineScope()

        MessageDispatcherEffect(vm, remember(scaffoldState, uiScope) { CoreUiState(scaffoldState, uiScope) })

        val uiState by vm.uiState.collectAsState()

        when (val state = uiState.userState) {
            Resource.NotInitialized -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colors.secondary)
                }
            }

            is Resource.Ready -> {
                when (val finalState = state.data) {
                    is AppAccountState.ACCOUNT_RESET -> {
                        AppStartScreen(
                            scaffoldState = scaffoldState,
                            start = AppScreen.LoggedOut.AccountRecovery,
                            pendingDeeplink = null,
                            onDeeplinkComplete = { vm.setDeeplink(null) }
                        )
                    }

                    is AppAccountState.NO_PROFILE -> {
                        AppStartScreen(
                            scaffoldState = scaffoldState,
                            start = AppScreen.LoggedOut.ProfileSetup,
                            pendingDeeplink = null,
                            onDeeplinkComplete = { vm.setDeeplink(null) }
                        )
                    }

                    is AppAccountState.EMAIL_VERIFICATION -> {
                        AppStartScreen(
                            scaffoldState = scaffoldState,
                            start = AppScreen.LoggedOut.EmailVerification,
                            pendingDeeplink = null,
                            onDeeplinkComplete = { vm.setDeeplink(null) }
                        )
                    }

                    is AppAccountState.KEY_EXPIRED -> {
                        AppStartScreen(
                            scaffoldState = scaffoldState,
                            start = AppScreen.LoggedOut.PasswordConfirmation,
                            pendingDeeplink = null,
                            onDeeplinkComplete = { vm.setDeeplink(null) }
                        )
                    }

                    is AppAccountState.NO_USER -> {
                        AppStartScreen(
                            scaffoldState = scaffoldState,
                            start = if (finalState.canRecoverGuest) {
                                AppScreen.LoggedOut.Login()
                            } else {
                                AppScreen.LoggedOut.Welcome
                            },
                            pendingDeeplink = uiState.pendingDeeplinkType.takeIf { !finalState.canRecoverGuest },
                            onDeeplinkComplete = { vm.setDeeplink(null) }
                        )
                    }

                    is AppAccountState.NO_USER_DATA, AppAccountState.DATA_REFRESH -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colors.primary)
                        }
                    }

                    is AppAccountState.USER_READY -> {
                        MainAppScreen(
                            scaffoldState = scaffoldState,
                            pendingDeeplink = uiState.pendingDeeplinkType,
                            onAppClose = onAppClose,
                            onDeeplinkComplete = { vm.setDeeplink(null) }
                        )
                    }
                }

                uiState.sessionExpiredDialog?.let { dialog ->
                    dialog.Show {
                        vm.onEvent(MainActivityUiEvent.DialogAction(AlertDialogAction(dialog, it)))
                    }
                }

                uiState.appUpdateDialog?.let { dialog ->
                    dialog.Show {
                        vm.onEvent(MainActivityUiEvent.DialogAction(AlertDialogAction(dialog, it)))
                    }
                }
            }
        }

        when (val finalState = uiState.appUpdateStatus) {
            AppUpdateStatus.Idle -> {}
            is AppUpdateStatus.Downloading -> {
                LoadingDialog(
                    text = listOfNotNull("Downloading...", finalState.mb).joinToString(separator = "\n"),
                    progress = finalState.progress,
                    isCircular = false
                )
            }

            AppUpdateStatus.Installing -> {
                LoadingDialog(text = "Installing...")
            }
        }

        if (uiState.dataRefreshBlockingLoadingShown) {
            LoadingDialog(
                text = stringResource(MR.strings.login_step_generic_loading),
                progress = null
            )
        }
    }
}

@Composable
fun AppStartScreen(
    scaffoldState: ScaffoldState,
    start: AppScreen,
    pendingDeeplink: DeeplinkType?,
    onDeeplinkComplete: () -> Unit,
) {
    // new back stack when start screen changes
    val appState = key(start) { rememberAppState(startScreen = start, scaffoldState = scaffoldState) }
    LaunchedEffect(pendingDeeplink) {
        delay(500)
        when (pendingDeeplink) {
            is DeeplinkType.PasswordReset -> {
                appState.navController.navigate(
                    AppScreen.LoggedOut.PasswordReset(deeplink = pendingDeeplink)
                )
                onDeeplinkComplete()
            }

            else -> {}
        }
    }
    RootAppScreen(appState) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            scaffoldState = appState.scaffoldState,
            snackbarHost = {
                AppSnackbar(
                    drawingPaddingValues = WindowInsets.navigationBars.asPaddingValues(),
                    snackbarHostState = it
                )
            }
        ) { innerPadding ->
            NavDisplay(
                modifier = Modifier.padding(innerPadding),
                backStack = appState.navController.backStack,
                onBack = { appState.navController.popBackStack() },
                entryDecorators = rememberAppEntryDecorators(),
                entryProvider = entryProvider { loggedOutEntries(appState) }
            )
        }
    }
}

@Composable
fun MainAppScreen(
    scaffoldState: ScaffoldState,
    pendingDeeplink: DeeplinkType?,
    onDeeplinkComplete: () -> Unit,
    onAppClose: () -> Unit
) {
    val appState = rememberAppState(startScreen = AppScreen.MainHome.MainMap(), scaffoldState = scaffoldState)
    LaunchedEffect(pendingDeeplink) {
        delay(500)
        when (pendingDeeplink) {
            is DeeplinkType.ParalinoID -> {
                appState.navController.navigate(
                    AppScreen.MainHome.GroupMemberAdd(
                        groupId = null,
                        code = pendingDeeplink.paralinoID,
                        isOnboarding = false
                    )
                )
                onDeeplinkComplete()
            }

            is DeeplinkType.PaywallScreen -> {
                logg.w("billing", "Open billing deeplink -> type: ${pendingDeeplink.type} - action: ${pendingDeeplink.action}")
                appState.navController.navigate(
                    AppScreen.Common.BillingPaywall(
                        groupId = null,
                        type = BillingScreenSourceType.NORMAL
                    )
                )
                onDeeplinkComplete()
            }

            is DeeplinkType.PushNotificationServiceScreen -> {
                appState.navController.navigate(
                    AppScreen.Settings.NotificationSocket
                )
                onDeeplinkComplete()
            }

            else -> {}
        }
    }
    RootAppScreen(appState) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            scaffoldState = appState.scaffoldState,
            snackbarHost = {
                AppSnackbar(
                    drawingPaddingValues = WindowInsets.navigationBars.asPaddingValues(),
                    snackbarHostState = it
                )
            }
        ) { innerPadding ->
            MainNavHost(
                modifier = Modifier.padding(innerPadding),
                appState = appState,
                onAppClose = onAppClose
            )
        }
    }
}

@Composable
fun RootAppScreen(
    appState: MainAppState,
    content: @Composable () -> Unit,
) {
    content()
}