package ru.vtb.study.postgres.kblog.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.ManyToMany
import jakarta.persistence.Table
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.ZonedDateTime

@Entity
@Table(name = "tags")
data class Tag(
    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, unique = true, length = 50)
    val name: String,

    @NotBlank
    @Size(max = 60)
    @Column(nullable = false, unique = true, length = 60)
    val slug: String,

    @Column(columnDefinition = "TEXT")
    val description: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: ZonedDateTime = ZonedDateTime.now(),

    @ManyToMany(mappedBy = "tags")
    val posts: MutableSet<Post> = mutableSetOf()
) : AbstractBaseEntity() {
}