package ru.vtb.study.postgres.kblog

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.data.domain.Pageable
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.testcontainers.junit.jupiter.Testcontainers
import ru.vtb.study.postgres.kblog.config.TestcontainersConfig
import ru.vtb.study.postgres.kblog.entity.Post
import ru.vtb.study.postgres.kblog.entity.User
import ru.vtb.study.postgres.kblog.enumeration.PostStatus
import ru.vtb.study.postgres.kblog.repository.PostAuditLogRepository
import ru.vtb.study.postgres.kblog.repository.PostRepository
import ru.vtb.study.postgres.kblog.repository.TagRepository
import ru.vtb.study.postgres.kblog.repository.UserRepository
import java.util.*
import kotlin.test.*

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Import(TestcontainersConfig::class)
class PostAuditIntegrationTest {

    @Autowired
    private lateinit var postRepository: PostRepository

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var tagRepository: TagRepository

    @Autowired
    private lateinit var postAuditLogRepository: PostAuditLogRepository

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate


    private lateinit var testUser: User
    private lateinit var testPost: Post

    @BeforeEach
    fun setUp() {
        // Очищаем все данные
        postAuditLogRepository.deleteAll()
        postRepository.deleteAll()
        userRepository.deleteAll()
        tagRepository.deleteAll()

        // Создаем тестового пользователя
        testUser = userRepository.save(
            User(
                login = "testuser",
                email = "test@example.com",
                passwordHash = "hashedpassword"
            )
        )
        jdbcTemplate.execute("SET LOCAL app.current_user_id = '${testUser.id}'")
        // Создаем тестовый пост
        testPost = postRepository.save(
            Post(
                title = "Original Title",
                content = "Original content for testing",
                slug = "test-post",
                author = testUser,
                status = PostStatus.DRAFT
            )
        )
    }

    @Test
    fun `should create audit log on post creation`() {
        // Given
        val initialAuditCount = postAuditLogRepository.count()

        // When - создаем новый пост
        val newPost = postRepository.save(
            Post(
                title = "New Post",
                content = "New post content",
                slug = "new-post",
                author = testUser,
                status = PostStatus.PUBLISHED
            )
        )

        // Then - проверяем запись в аудит логе
        val auditLogs = postAuditLogRepository.findAll()
        assertEquals((initialAuditCount + 1).toInt(), auditLogs.size)

        val createAudit = auditLogs.last()
        assertEquals("CREATE", createAudit.action.name)
        assertEquals(newPost.id, createAudit.post.id)
        assertNotNull(createAudit.newValues)
        assertTrue(createAudit.newValues!!.containsKey("title"))
        assertEquals("New Post", createAudit.newValues!!["title"])
    }

    @Test
    fun `should create audit log on title update`() {
        // Given
        val originalTitle = testPost.title

        // When - обновляем заголовок
        testPost.title = "Updated Title"
        val updatedPost = postRepository.save(testPost)

        // Then - проверяем аудит запись
        val auditLogs = postAuditLogRepository.findByPostIdOrderByCreatedAtDesc(testPost.id, Pageable.ofSize(1))
        assertTrue(!auditLogs.isEmpty)

        val updateAudit = auditLogs.first()
        assertEquals("UPDATE", updateAudit.action.name)
        assertEquals(testPost.id, updateAudit.post.id)

        // Проверяем changed fields
        assertTrue(updateAudit.changedFields.containsKey("title"))
        assertTrue(updateAudit.changedFields["title"] == true)

        // Проверяем old values
        assertEquals(originalTitle, updateAudit.oldValues!!["title"])

        // Проверяем new values
        assertEquals("Updated Title", updateAudit.newValues!!["title"])
    }

    @Test
    fun `should create audit log on content update`() {
        // Given
        val originalContent = testPost.content

        // When - обновляем контент
        testPost.content = "Updated content with more details"
        postRepository.save(testPost)

        // Then - проверяем аудит запись
        val auditLogs = postAuditLogRepository.findByPostIdOrderByCreatedAtDesc(testPost.id, Pageable.ofSize(1))
        val updateAudit = auditLogs.first()

        assertEquals("UPDATE", updateAudit.action.name)
        assertTrue(updateAudit.changedFields.containsKey("content"))
        assertEquals(originalContent, updateAudit.oldValues!!["content"])
        assertEquals("Updated content with more details", updateAudit.newValues!!["content"])
    }

//    @Test
//    fun `should create audit log on status update`() {
//        // Given
//        val originalStatus = testPost.status
//
//        // When - публикуем пост
//        testPost.status = PostStatus.PUBLISHED
//        testPost.publishedAt = ZonedDateTime.now()
//        postRepository.save(testPost)
//        entityManager.flush()
//
//        // Then - проверяем аудит запись
//        val auditLogs = postAuditLogRepository.findByPostIdOrderByCreatedAtDesc(testPost.id)
//        val updateAudit = auditLogs.first()
//
//        assertEquals("UPDATE", updateAudit.action)
//        assertTrue(updateAudit.changedFields.containsKey("status"))
//        assertEquals(originalStatus.toString(), updateAudit.oldValues!!["status"])
//        assertEquals("PUBLISHED", updateAudit.newValues!!["status"])
//    }
//
//    @Test
//    fun `should create audit log on multiple field updates`() {
//        // Given
//        val originalTitle = testPost.title
//        val originalContent = testPost.content
//
//        // When - обновляем несколько полей
//        testPost.title = "Completely New Title"
//        testPost.content = "Completely new content with changes"
//        postRepository.save(testPost)
//        entityManager.flush()
//
//        // Then - проверяем аудит запись
//        val auditLogs = postAuditLogRepository.findByPostIdOrderByCreatedAtDesc(testPost.id)
//        val updateAudit = auditLogs.first()
//
//        assertEquals("UPDATE", updateAudit.action)
//        assertEquals(2, updateAudit.changedFields.size)
//        assertTrue(updateAudit.changedFields.containsKey("title"))
//        assertTrue(updateAudit.changedFields.containsKey("content"))
//
//        assertEquals(originalTitle, updateAudit.oldValues!!["title"])
//        assertEquals("Completely New Title", updateAudit.newValues!!["title"])
//
//        assertEquals(originalContent, updateAudit.oldValues!!["content"])
//        assertEquals("Completely new content with changes", updateAudit.newValues!!["content"])
//    }
//
//    @Test
//    fun `should not create audit log when no changes detected`() {
//        // Given
//        val initialAuditCount = postAuditLogRepository.count()
//
//        // When - сохраняем пост без изменений
//        postRepository.save(testPost) // Те же самые значения
//        entityManager.flush()
//
//        // Then - новая аудит запись не должна создаваться
//        assertEquals(initialAuditCount, postAuditLogRepository.count())
//    }
//
//    @Test
//    fun `should create audit log on post deletion`() {
//        // Given
//        val postId = testPost.id
//        val initialAuditCount = postAuditLogRepository.count()
//
//        // When - удаляем пост
//        postRepository.delete(testPost)
//        entityManager.flush()
//
//        // Then - проверяем аудит запись удаления
//        val auditLogs = postAuditLogRepository.findAll()
//        assertEquals(initialAuditCount + 1, auditLogs.size)
//
//        val deleteAudit = auditLogs.last()
//        assertEquals("DELETE", deleteAudit.action)
//        assertEquals(postId, deleteAudit.post.id)
//        assertNotNull(deleteAudit.oldValues)
//        assertEquals("Original Title", deleteAudit.oldValues!!["title"])
//    }
//
//    @Test
//    fun `should order audit logs by creation time descending`() {
//        // Given - делаем несколько изменений
//        testPost.title = "First Update"
//        postRepository.save(testPost)
//        entityManager.flush()
//
//        testPost.content = "Second Update"
//        postRepository.save(testPost)
//        entityManager.flush()
//
//        testPost.status = PostStatus.PUBLISHED
//        postRepository.save(testPost)
//        entityManager.flush()
//
//        // When - получаем аудит логи
//        val auditLogs = postAuditLogRepository.findByPostIdOrderByCreatedAtDesc(testPost.id)
//
//        // Then - проверяем порядок (последний первый)
//        assertEquals(3, auditLogs.size)
//        assertEquals("PUBLISHED", auditLogs[0].newValues!!["status"]) // Последнее изменение
//        assertEquals("Second Update", auditLogs[1].newValues!!["content"])
//        assertEquals("First Update", auditLogs[2].newValues!!["title"]) // Первое изменение
//    }
//
//    @Test
//    fun `should filter audit logs by action type`() {
//        // Given - создаем разные типы действий
//        testPost.title = "Updated Title" // UPDATE
//        postRepository.save(testPost)
//
//        val newPost = postRepository.save( // CREATE
//            Post(
//                title = "Another Post",
//                content = "Content",
//                slug = "another-post",
//                author = testUser,
//                status = PostStatus.PUBLISHED
//            )
//        )
//
//        postRepository.delete(newPost) // DELETE
//        entityManager.flush()
//
//        // When - фильтруем по action
//        val updateLogs = postAuditLogRepository.findByActionOrderByCreatedAtDesc(AuditAction.UPDATE)
//        val createLogs = postAuditLogRepository.findByActionOrderByCreatedAtDesc(AuditAction.CREATE)
//        val deleteLogs = postAuditLogRepository.findByActionOrderByCreatedAtDesc(AuditAction.DELETE)
//
//        // Then - проверяем фильтрацию
//        assertTrue(updateLogs.isNotEmpty())
//        assertTrue(createLogs.isNotEmpty())
//        assertTrue(deleteLogs.isNotEmpty())
//
//        updateLogs.forEach { assertEquals("UPDATE", it.action) }
//        createLogs.forEach { assertEquals("CREATE", it.action) }
//        deleteLogs.forEach { assertEquals("DELETE", it.action) }
//    }
//
//    @Test
//    fun `should capture changed fields correctly`() {
//        // When - обновляем только заголовок
//        testPost.title = "Only Title Changed"
//        postRepository.save(testPost)
//        entityManager.flush()
//
//        // Then - проверяем что changed fields содержит только title
//        val auditLog = postAuditLogRepository.findByPostIdOrderByCreatedAtDesc(testPost.id).first()
//
//        assertEquals(1, auditLog.changedFields.size)
//        assertTrue(auditLog.changedFields.containsKey("title"))
//        assertFalse(auditLog.changedFields.containsKey("content"))
//        assertFalse(auditLog.changedFields.containsKey("status"))
//    }
//
//    @Test
//    fun `should handle user context in audit logs`() {
//        // Given - устанавливаем контекст пользователя
//        entityManager.createNativeQuery("SET LOCAL app.current_user_id = '${testUser.id}'").executeUpdate()
//
//        // When - создаем изменение
//        testPost.title = "Change with user context"
//        postRepository.save(testPost)
//        entityManager.flush()
//
//        // Then - проверяем что user_id заполнен
//        val auditLog = postAuditLogRepository.findByPostIdOrderByCreatedAtDesc(testPost.id).first()
//        assertEquals(testUser.id, auditLog.user?.id)
//    }
}