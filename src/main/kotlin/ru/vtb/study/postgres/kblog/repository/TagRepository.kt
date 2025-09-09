package ru.vtb.study.postgres.kblog.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.vtb.study.postgres.kblog.entity.Tag
import java.util.UUID

interface TagRepository : JpaRepository<Tag, UUID> {
    fun findByName(name: String): Tag?
    fun findBySlug(slug: String): Tag?
}