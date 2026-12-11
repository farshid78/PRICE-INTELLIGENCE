package com.farshid78.priceintelligence.core

import android.util.Log

object LogcatLogger : Logger {
    override fun d(tag: String, message: String) { Log.d(tag, sanitize(message)) }
    override fun i(tag: String, message: String) { Log.i(tag, sanitize(message)) }
    override fun w(tag: String, message: String) { Log.w(tag, sanitize(message)) }
    override fun e(tag: String, message: String, throwable: Throwable?) {
        Log.e(tag, sanitize(message), throwable)
    }

    private fun sanitize(message: String): String =
        message.replace(Regex("(?i)(token|cookie|password|secret|api[_-]?key)\\s*[:=]\\s*\\S+"), "$1=***")
}