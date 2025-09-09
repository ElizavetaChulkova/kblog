package ru.vtb.study.postgres.kblog.controller

import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*
import ru.vtb.study.postgres.kblog.entity.User
import ru.vtb.study.postgres.kblog.model.RegisterRequest
import ru.vtb.study.postgres.kblog.model.UserResponse
import ru.vtb.study.postgres.kblog.repository.UserRepository

@RestController
@RequestMapping("/api/users")
class UserController(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<Any> {
        if (userRepository.existsByLogin(request.username)) {
            return ResponseEntity.badRequest()
                .body(mapOf("message" to "Username is already exists!"))
        }

        if (userRepository.existsByEmail(request.email)) {
            return ResponseEntity.badRequest()
                .body(mapOf("message" to "Email is already in use!"))
        }

        val user = User(
            login = request.username,
            email = request.email,
            passwordHash = passwordEncoder.encode(request.password)
        )

        val savedUser = userRepository.save(user)

        return ResponseEntity.ok(
            UserResponse(
                id = savedUser.id.toString(),
                username = savedUser.username,
                email = savedUser.email,
                roles = savedUser.roles
            )
        )
    }

    @GetMapping("/me")
    fun getCurrentUser(@AuthenticationPrincipal user: User): UserResponse {
        return UserResponse(
            id = user.id.toString(),
            username = user.username,
            email = user.email,
            roles = user.roles
        )
    }
}