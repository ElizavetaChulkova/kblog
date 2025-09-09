package ru.vtb.study.postgres.kblog.entity

import com.vladmihalcea.hibernate.type.search.PostgreSQLTSVectorType
import jakarta.persistence.*
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.hibernate.annotations.Type
import ru.vtb.study.postgres.kblog.enumeration.PostStatus
import java.time.ZonedDateTime

@Entity
@Table(name = "posts")
data class Post(
    @NotBlank
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    var title: String,

    @NotBlank
    @Column(columnDefinition = "TEXT", nullable = false)
    var content: String,

    @NotBlank
    @Size(max = 300)
    @Column(nullable = false, unique = true, length = 300)
    val slug: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    val author: User,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var status: PostStatus = PostStatus.DRAFT,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: ZonedDateTime = ZonedDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: ZonedDateTime = ZonedDateTime.now(),

    @Column(name = "published_at")
    var publishedAt: ZonedDateTime? = null,

    @Type(PostgreSQLTSVectorType::class)
    @Column(name = "search_vector",columnDefinition = "tsvector")
    var searchVector:  String? = null,

    @OneToMany(mappedBy = "post", cascade = [CascadeType.ALL], orphanRemoval = true)
    val comments: MutableList<Comment> = mutableListOf(),

    @OneToMany(mappedBy = "post", cascade = [CascadeType.ALL], orphanRemoval = true)
    val likes: MutableList<Like> = mutableListOf(),

    @OneToMany(mappedBy = "post", cascade = [CascadeType.ALL], orphanRemoval = true)
    val auditLogs: MutableList<PostAuditLog> = mutableListOf(),

    @ManyToMany
    @JoinTable(
        name = "posts_tags",
        joinColumns = [JoinColumn(name = "post_id")],
        inverseJoinColumns = [JoinColumn(name = "tag_id")]
    )
    val tags: MutableSet<Tag> = mutableSetOf()
): AbstractBaseEntity() {

    @PreUpdate
    fun onPreUpdate() {
        updatedAt = ZonedDateTime.now()
    }

    fun addTag(tag: Tag) {
        tags.add(tag)
        tag.posts.add(this)
    }

    fun removeTag(tag: Tag) {
        tags.remove(tag)
        tag.posts.remove(this)
    }
}
