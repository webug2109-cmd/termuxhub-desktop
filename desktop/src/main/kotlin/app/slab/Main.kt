package app.slab

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import app.slab.di.AppContainer
import app.slab.platform.AppPaths
import app.slab.platform.LaunchArgs
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade

fun main(args: Array<String>) {
    AppPaths.ensureReady()
    val launch = LaunchArgs.parse(args)
    val container = AppContainer(launch)
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = Brand.WINDOW_TITLE,
            icon = painterResource("icons/slab.png"),
            state = rememberWindowState(width = 1440.dp, height = 960.dp),
        ) {
            setSingletonImageLoaderFactory { context ->
                ImageLoader.Builder(context)
                    .components { add(OkHttpNetworkFetcherFactory()) }
                    .crossfade(true)
                    .build()
            }
            SlabApp(container)
        }
    }
}
