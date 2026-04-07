package com.asbcorp.breathpromax.ui

import android.content.Intent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat.startActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.asbcorp.breathpromax.ui.screens.ConnectionScreen
import com.asbcorp.breathpromax.ui.screens.HistoryScreen
import com.asbcorp.breathpromax.ui.screens.SessionScreen
import com.asbcorp.breathpromax.ui.viewmodel.MainViewModel

@Composable
fun BreathAppRoot(vm: MainViewModel) {
    val navController = rememberNavController()
    val items = listOf(
        Triple("connection", "Связь", Icons.Rounded.Wifi),
        Triple("session", "Сессия", Icons.Rounded.MonitorHeart),
        Triple("history", "История", Icons.Rounded.History)
    )
    val ui by vm.ui.collectAsStateWithLifecycle()
    val patients by vm.patients.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(ui.toast) {
        if (ui.toast.isNotEmpty()) {
            snackbarHostState.showSnackbar(ui.toast)
            vm.consumeToast()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            val backStack by navController.currentBackStackEntryAsState()
            NavigationBar {
                items.forEach { (route, label, icon) ->
                    NavigationBarItem(
                        selected = backStack?.destination?.route == route,
                        onClick = { navController.navigate(route) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "connection",
            modifier = Modifier.padding(padding)
        ) {
            composable("connection") {
                ConnectionScreen(
                    ui = ui,
                    patients = patients,
                    onUrlChange = vm::setBaseUrl,
                    onAutoFind = vm::autoFindDevice,
                    onTest = vm::testConnection,
                    onChoosePatient = vm::choosePatient,
                    onAddPatient = vm::addPatient,
                    onStart = {
                        vm.startSession()
                        navController.navigate("session")
                    }
                )
            }
            composable("session") {
                SessionScreen(
                    ui = ui,
                    onStart = vm::startSession,
                    onStop = vm::stopSession
                )
            }
            composable("history") {
                HistoryScreen(
                    ui = ui,
                    patients = patients,
                    sessions = sessions,
                    onFilter = vm::setHistoryFilter,
                    onSelectSession = vm::selectSession,
                    onExportCsv = {
                        vm.exportCsv { uri ->
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            startActivity(context, Intent.createChooser(intent, "Export CSV"), null)
                        }
                    },
                    onExportPdf = {
                        vm.exportPdf { uri ->
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            startActivity(context, Intent.createChooser(intent, "Export PDF"), null)
                        }
                    }
                )
            }
        }
    }
}
