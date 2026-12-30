package dev.fckplay

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.graphics.Color
import dev.fckplay.ui.AppCatalogScreen
import java.io.File

fun main() = application {
    val downloadsDir = File(System.getProperty("user.home"), ".fckplay/downloads")
    downloadsDir.mkdirs()

    Window(
        onCloseRequest = ::exitApplication,
        title = "F_ck Play"
    ) {
        AppCatalogScreen(
            indexUrl = "file:${System.getProperty("user.dir")}\\F_ckPlay.json",
            downloadsDir = downloadsDir,
            onAppClick = { app ->
                // TODO: открыть AppDetailScreen
            }
        )
    }
}