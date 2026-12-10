package com.farshid78.priceintelligence.core.connectors

sealed class ConnectorError(val message: String) {
    class NetworkError(message: String, val cause: Throwable? = null) : ConnectorError(message)
    class TimeoutError(message: String) : ConnectorError(message)
    class ParseError(message: String) : ConnectorError(message)
    class AuthError(message: String) : ConnectorError(message)
    class BlockedError(message: String) : ConnectorError(message)
    class RateLimitError(message: String) : ConnectorError(message)
    class NotFoundError(message: String) : ConnectorError(message)
    class UnknownError(message: String, val cause: Throwable? = null) : ConnectorError(message)
}