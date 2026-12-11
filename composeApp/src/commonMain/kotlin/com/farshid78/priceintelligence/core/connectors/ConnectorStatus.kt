package com.farshid78.priceintelligence.core.connectors

enum class ConnectorStatus {
    ACTIVE,
    DEGRADED,
    TEMPORARILY_UNAVAILABLE,
    AUTH_REQUIRED,
    BLOCKED,
    STRUCTURE_CHANGED,
    DISABLED,
}