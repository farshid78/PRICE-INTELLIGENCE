package com.farshid78.priceintelligence

import android.content.Context
import android.os.Environment

actual fun platformName(): String = "Android"

actual fun dataDirectory(): String = "Android internal storage (app data)"

actual fun openUrl(url: String) {
    val ctx = com.farshid78.priceintelligence.MainActivity.instance ?: return
    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
    ctx.startActivity(intent)
}