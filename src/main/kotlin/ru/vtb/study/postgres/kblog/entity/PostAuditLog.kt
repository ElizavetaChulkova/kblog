package ru.vtb.study.postgres.kblog.entity

import com.vladmihalcea.hibernate.type.json.JsonType
import jakarta.persistence.*
import org.hibernate.annotations.Type
import ru.vtb.study.postgres.kblog.enumeration.AuditAction
import java.time.ZonedDateTime

@Entity
@Table(name = "post_audit_log")
data class PostAuditLog(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY, cascade = [CascadeType.ALL])
    @JoinColumn(name = "post_id", nullable = false)
    val post: Post,

    @ManyToOne(fetch = FetchType.LAZY, cascade = [CascadeType.ALL])
    @JoinColumn(name = "user_id", nullable = true)
    val user: User? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    val action: AuditAction,

    @Type(JsonType::class)
    @Column(columnDefinition = "jsonb")
    val changedFields: Map<String, Any> = emptyMap(),

    @Type(JsonType::class)
    @Column(columnDefinition = "jsonb", name = "old_values")
    val oldValues: Map<String, Any>? = null,

    @Type(JsonType::class)
    @Column(columnDefinition = "jsonb", name = "new_values")
    val newValues: Map<String, Any>? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: ZonedDateTime = ZonedDateTime.now()
) {
    fun addChangedField(field: String, oldValue: Any?, newValue: Any?) {
        changedFields.toMutableMap().apply {
            put("field_$field", mapOf("old" to oldValue, "new" to newValue))
        }
    }
}
