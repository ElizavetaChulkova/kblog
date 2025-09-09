package ru.vtb.study.postgres.kblog.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import ru.vtb.study.postgres.kblog.entity.Post
import ru.vtb.study.postgres.kblog.enumeration.PostStatus
import java.util.*

interface PostRepository : JpaRepository<Post, UUID> {
    fun findBySlug(slug: String): Post?
    fun findByAuthorId(authorId: Long, pageable: Pageable): Page<Post>
    fun findByStatus(status: PostStatus, pageable: Pageable): Page<Post>

    @Query(
        """
    SELECT p FROM Post p 
    WHERE p.status = 'PUBLISHED' 
    AND (:tagId IS NULL OR EXISTS (
        SELECT 1 FROM p.tags t WHERE t.id = :tagId
    )) 
    AND (:authorId IS NULL OR p.author.id = :authorId)
    """
    )
    fun findPublishedPosts(
        @Param("tagId") tagId: UUID?,
        @Param("authorId") authorId: UUID?,
        pageable: Pageable
    ): Page<Post>

    @Query(
        """
    SELECT * FROM posts p 
    WHERE p.status = 'PUBLISHED' 
    AND p.search_vector @@ to_tsquery('english', :query)
    ORDER BY ts_rank(p.search_vector, to_tsquery('english', :query)) DESC
    """, nativeQuery = true
    )
    fun searchPosts(@Param("query") query: String, pageable: Pageable): Page<Post>
}