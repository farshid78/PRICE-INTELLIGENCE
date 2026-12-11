package com.farshid78.priceintelligence

import java.io.File

actual fun platformName(): String = "Desktop (JVM)"

actual fun openUrl(url: String) {
    try { java.awt.Desktop.getDesktop().browse(java.net.URI(url)) } catch (_: Exception) { }
}

actual fun dataDirectory(): String {
    val base = System.getProperty("user.home")
    val dir = File(base, "PriceIntelligence")
    if (!dir.exists()) dir.mkdirs()
    return dir.absolutePath
}