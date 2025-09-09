package ru.vtb.study.postgres.kblog.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import ru.vtb.study.postgres.kblog.entity.PostAuditLog
import ru.vtb.study.postgres.kblog.enumeration.AuditAction
import java.util.*

interface PostAuditLogRepository : JpaRepository<PostAuditLog, Long> {

    fun findByPostIdOrderByCreatedAtDesc(postId: UUID, pageable: Pageable): Page<PostAuditLog>

    fun findByActionOrderByCreatedAtDesc(action: AuditAction, pageable: Pageable): Page<PostAuditLog>

//    @Query("""
//        SELECT al FROM PostAuditLog al
//        WHERE al.post.id = :postId
//        AND (:field IS NULL OR :field MEMBER OF KEY(al.changedFields))
//        ORDER BY al.createdAt DESC
//    """)
//    fun findByPostIdAndField(
//        @Param("postId") postId: Long,
//        @Param("field") field: String?,
//        pageable: Pageable
//    ): Page<PostAuditLog>
}