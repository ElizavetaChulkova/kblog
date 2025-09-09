package ru.vtb.study.postgres.kblog.entity

import jakarta.persistence.*
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import ru.vtb.study.postgres.kblog.enumeration.UserRole
import java.time.ZonedDateTime

@Entity
@Table(name = "users")
data class User(
    @NotBlank
    @Size(min = 3, max = 50)
    @Column(name = "username", nullable = false, unique = true, length = 50)
    val login: String,

    @NotBlank
    @Email
    @Column(nullable = false, unique = true, length = 255)
    val email: String,

    @NotBlank
    @Column(name = "password_hash", nullable = false, length = 255)
    val passwordHash: String,

    @ElementCollection(fetch = FetchType.EAGER, targetClass = UserRole::class)
    @CollectionTable(name = "user_roles", joinColumns = [JoinColumn(name = "user_id")])
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    val roles: Set<UserRole> = setOf(UserRole.USER),

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: ZonedDateTime = ZonedDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: ZonedDateTime = ZonedDateTime.now(),

    @Column(name = "is_active")
    val isActive: Boolean = true,

    @OneToMany(mappedBy = "author", cascade = [CascadeType.ALL], orphanRemoval = true)
    val posts: MutableList<Post> = mutableListOf(),

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    val comments: MutableList<Comment> = mutableListOf(),

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    val likes: MutableList<Like> = mutableListOf(),

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    val auditLogs: MutableList<PostAuditLog> = mutableListOf()

): AbstractBaseEntity(), UserDetails {

    @PreUpdate
    fun onPreUpdate() {
        updatedAt = ZonedDateTime.now()
    }

    override fun getAuthorities(): Collection<GrantedAuthority> {
        return roles.map { SimpleGrantedAuthority(it.name) }
    }

    override fun getPassword(): String = passwordHash
    override fun getUsername(): String = login
}
