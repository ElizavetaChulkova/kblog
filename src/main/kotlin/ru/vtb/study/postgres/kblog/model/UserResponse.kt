package ru.vtb.study.postgres.kblog.model

data class UserResponse(
    val id: String,
    val username: String,
    val email: String,
    val roles: Set<String>
)