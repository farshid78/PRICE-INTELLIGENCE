package com.farshid78.priceintelligence.core

interface Logger {
    fun d(tag: String, message: String)
    fun i(tag: String, message: String)
    fun w(tag: String, message: String)
    fun e(tag: String, message: String, throwable: Throwable? = null)
}

object NoOpLogger : Logger {
    override fun d(tag: String, message: String) {}
    override fun i(tag: String, message: String) {}
    override fun w(tag: String, message: String) {}
    override fun e(tag: String, message: String, throwable: Throwable?) {}
}

object ConsoleLogger : Logger {
    override fun d(tag: String, message: String) { println("D/$tag: ${sanitize(message)}") }
    override fun i(tag: String, message: String) { println("I/$tag: ${sanitize(message)}") }
    override fun w(tag: String, message: String) { println("W/$tag: ${sanitize(message)}") }
    override fun e(tag: String, message: String, throwable: Throwable?) {
        println("E/$tag: ${sanitize(message)}")
        throwable?.printStackTrace()
    }

    private fun sanitize(message: String): String =
        message.replace(Regex("(?i)(token|cookie|password|secret|api[_-]?key)\\s*[:=]\\s*\\S+"), "$1=***")
}