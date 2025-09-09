package ru.vtb.study.postgres.kblog.model

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)