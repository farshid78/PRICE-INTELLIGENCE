package com.farshid78.priceintelligence.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.get
import io.ktor.client.statement.readBytes
import android.graphics.BitmapFactory

@Composable
actual fun RemoteImage(url: String, contentDescription: String?, modifier: Modifier) {
    var bitmap by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        try {
            val client = HttpClient(OkHttp)
            val bytes = client.get(url).readBytes()
            val androidBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            if (androidBitmap != null) bitmap = androidBitmap.asImageBitmap()
            client.close()
        } catch (_: Exception) {
        }
    }
    bitmap?.let { androidx.compose.foundation.Image(it, contentDescription, modifier) }
}