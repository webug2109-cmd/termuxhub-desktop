package app.slab

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import app.slab.di.AppContainer
import app.slab.ui.screens.AboutScreen
import app.slab.ui.screens.HallScreen
import app.slab.ui.screens.HubScreen
import app.slab.ui.screens.SplashScreen
import app.slab.ui.theme.SlabTheme
import app.slab.ui.theme.SlabTokens
import app.slab.ui.vm.HallViewModel
import app.slab.ui.vm.HomeViewModel
import kotlinx.coroutines.launch

private enum class Overlay { NONE, ABOUT, HALL }

@Composable
fun SlabApp(container: AppContainer) {
    SlabTheme {
        val scope = rememberCoroutineScope()
        val snackbar = remember { SnackbarHostState() }
        val homeVm = remember { HomeViewModel(container.catalog, scope) }
        val hallVm = remember { HallViewModel(container.hall, scope) }
        var ready by remember { mutableStateOf(false) }
        var overlay by remember { mutableStateOf(Overlay.NONE) }

        LaunchedEffect(Unit) {
            container.catalog.bootstrap()
            container.hall.bootstrap()
            ready = true
            if (container.launch.overlay == "about") overlay = Overlay.ABOUT
            if (container.launch.overlay == "hall") overlay = Overlay.HALL
        }

        fun toast(message: String) {
            scope.launch { snackbar.showSnackbar(message) }
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(SlabTokens.Bg)
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when {
                        event.key == Key.F5 || (event.isCtrlPressed && event.key == Key.R) -> {
                            homeVm.refresh()
                            true
                        }
                        else -> false
                    }
                },
        ) {
            if (!ready) {
                SplashScreen()
            } else {
                Scaffold(
                    containerColor = SlabTokens.Bg,
                    snackbarHost = { SnackbarHost(snackbar) },
                ) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding)) {
                        when (overlay) {
                            Overlay.NONE -> HubScreen(
                                viewModel = homeVm,
                                container = container,
                                onAbout = { overlay = Overlay.ABOUT },
                                onHall = { overlay = Overlay.HALL },
                                onCopied = ::toast,
                            )
                            Overlay.ABOUT -> Column(Modifier.fillMaxSize()) {
                                Text("Back", color = SlabTokens.Muted, modifier = Modifier.padding(16.dp).clickable { overlay = Overlay.NONE })
                                AboutScreen()
                            }
                            Overlay.HALL -> Column(Modifier.fillMaxSize()) {
                                Text("Back", color = SlabTokens.Muted, modifier = Modifier.padding(16.dp).clickable { overlay = Overlay.NONE })
                                HallScreen(hallVm)
                            }
                        }
                    }
                }
            }
        }
    }
}
