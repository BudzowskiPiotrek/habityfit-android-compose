package com.piodev.habityfit.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.piodev.habityfit.R
import com.piodev.habityfit.core.theme.SetpointTheme
import com.piodev.habityfit.features.auth.presentation.ui.LoginScreen
import com.piodev.habityfit.features.app.ExpiredScreen
import com.piodev.habityfit.features.app.AppScreen
import com.piodev.habityfit.features.app.TermsAcceptanceScreen
import com.piodev.habityfit.features.auth.presentation.ui.RegisterScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val inviteToken = intent?.data?.getQueryParameter("token")
        mainViewModel.setInviteToken(inviteToken)
        enableEdgeToEdge()
        setContent {
            SetpointTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (val screen = mainViewModel.currentScreen) {
                        is MainViewModel.Screen.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        is MainViewModel.Screen.Register -> {
                                RegisterScreen(
                                    onAlreadyHaveAccount = {
                                        mainViewModel.navigateTo(MainViewModel.Screen.Login)
                                    }
                                )
                        }

                        is MainViewModel.Screen.Login -> {
                            LoginScreen(
                                inviteToken = inviteToken,
                                onLoginSuccess = {
                                    mainViewModel.checkSession()
                                },
                                onRegisterClick = {
                                    mainViewModel.navigateTo(MainViewModel.Screen.Register)
                                }
                            )
                        }

                        is MainViewModel.Screen.Home -> {
                            AppScreen(
                                onLogout = {
                                    mainViewModel.logout()
                                }
                            )
                        }

                        is MainViewModel.Screen.Terms -> {
                            TermsAcceptanceScreen(
                                onAccept = {
                                    mainViewModel.checkSession()
                                }
                            )
                        }

                        is MainViewModel.Screen.Expired -> {
                            ExpiredScreen()
                        }
                    }

                    if (mainViewModel.isLoggingOut) {
                        AlertDialog(
                            onDismissRequest = {},
                            confirmButton = {},
                            title = {
                                Text(
                                    text = stringResource(R.string.logout_syncing),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            text = {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        )
                    }

                    if (mainViewModel.showLogoutConfirm) {
                        AlertDialog(
                            onDismissRequest = { mainViewModel.cancelLogout() },
                            title = {
                                Text(
                                    text = stringResource(R.string.logout_pending_title),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = { mainViewModel.confirmLogout() }) {
                                    Text(stringResource(R.string.logout_pending_confirm))
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { mainViewModel.cancelLogout() }) {
                                    Text(stringResource(R.string.logout_pending_cancel))
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}