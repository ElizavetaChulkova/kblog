package ru.vtb.study.postgres.kblog.entity

import jakarta.persistence.*
import jakarta.validation.constraints.NotNull
import ru.vtb.study.postgres.kblog.enumeration.LikeType
import java.time.ZonedDateTime

@Entity
@Table(name = "likes")
data class Like(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    val post: Post? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id")
    val comment: Comment? = null,

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    val type: LikeType,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: ZonedDateTime = ZonedDateTime.now()
) : AbstractBaseEntity() {
    init {
        require((post != null) xor (comment != null)) {
            "Like must be associated with post or comment"
        }
    }
}

