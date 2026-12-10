package com.farshid78.priceintelligence

import android.content.Context
import android.os.Environment

actual fun platformName(): String = "Android"

actual fun dataDirectory(): String = "Android internal storage (app data)"