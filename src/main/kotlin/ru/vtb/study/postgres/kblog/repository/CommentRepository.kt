package ru.vtb.study.postgres.kblog.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import ru.vtb.study.postgres.kblog.entity.Comment

interface CommentRepository : JpaRepository<Comment, Long> {
    fun findByPostId(postId: Long, pageable: Pageable): Page<Comment>
    fun findByUserId(userId: Long, pageable: Pageable): Page<Comment>
}