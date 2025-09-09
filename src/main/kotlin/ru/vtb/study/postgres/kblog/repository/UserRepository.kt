package ru.vtb.study.postgres.kblog.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.vtb.study.postgres.kblog.entity.User
import java.util.*

interface UserRepository : JpaRepository<User, UUID> {
    fun findByLogin(username: String): User?
    fun findByEmail(email: String): User?
    fun existsByLogin(username: String): Boolean
    fun existsByEmail(email: String): Boolean
}