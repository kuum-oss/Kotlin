package com.example.taskplatform.shared.security

data class Principal(
    val subject: String,
    val roles: Set<String>,
)

class AccessDeniedException(message: String) : RuntimeException(message)

fun Principal.requireRole(role: String) {
    if (role !in roles) {
        throw AccessDeniedException("Required role '$role' is missing")
    }
}
