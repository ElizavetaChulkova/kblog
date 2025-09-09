package ru.vtb.study.postgres.kblog.repository

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.test.context.ActiveProfiles
import org.testcontainers.junit.jupiter.Testcontainers
import ru.vtb.study.postgres.kblog.config.TestcontainersConfig
import ru.vtb.study.postgres.kblog.entity.Post
import ru.vtb.study.postgres.kblog.entity.Tag
import ru.vtb.study.postgres.kblog.entity.User
import ru.vtb.study.postgres.kblog.enumeration.PostStatus
import java.time.ZonedDateTime
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Import(TestcontainersConfig::class)
class PostRepositoryIntegrationTest {

    @Autowired
    private lateinit var postRepository: PostRepository

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var tagRepository: TagRepository

    @Autowired
    private lateinit var postAuditLogRepository: PostAuditLogRepository

    private lateinit var testUser: User
    private lateinit var kotlinTag: Tag
    private lateinit var javaTag: Tag

    @BeforeEach
    fun setUp() {
        postAuditLogRepository.deleteAll()
        tagRepository.deleteAll()
        postRepository.deleteAll()
        userRepository.deleteAll()
        // Создаем тестового пользователя
        testUser = userRepository.save(
            User(
                login = UUID.randomUUID().toString(),
                email = UUID.randomUUID().toString(),
                passwordHash = "hashedpassword"
            )
        )

        // Создаем теговые
        kotlinTag = tagRepository.save(
            Tag(
                name = "Kotlin",
                slug = "kotlin"
            )
        )

        javaTag = tagRepository.save(
            Tag(
                name = "Java",
                slug = "java"
            )
        )

        // Создаем тестовые посты
        val posts = listOf(
            Post(
                title = "Introduction to Kotlin Programming",
                content = "Kotlin is a modern programming language that runs on the JVM. It's concise and safe.",
                slug = "intro-kotlin",
                author = testUser,
                status = PostStatus.PUBLISHED,
                publishedAt = ZonedDateTime.now(),
                tags = mutableSetOf(kotlinTag)
            ),
            Post(
                title = "Advanced Java Development",
                content = "Java is a powerful object-oriented programming language with strong typing.",
                slug = "advanced-java",
                author = testUser,
                status = PostStatus.PUBLISHED,
                publishedAt = ZonedDateTime.now(),
                tags = mutableSetOf(javaTag)
            ),
            Post(
                title = "Kotlin vs Java Comparison",
                content = "Comparing Kotlin and Java programming languages. Kotlin has null safety and extension functions.",
                slug = "kotlin-vs-java",
                author = testUser,
                status = PostStatus.PUBLISHED,
                publishedAt = ZonedDateTime.now(),
                tags = mutableSetOf(kotlinTag, javaTag)
            ),
            Post(
                title = "Draft Post About Programming",
                content = "This is a draft post about programming languages.",
                slug = "draft-programming",
                author = testUser,
                status = PostStatus.DRAFT,
                tags = mutableSetOf(kotlinTag)
            )
        )

        postRepository.saveAll(posts)
    }

    @Test
    fun `searchPosts should return posts containing search term`() {
        // Given
        val pageable = PageRequest.of(0, 10)
        val searchQuery = "Kotlin"

        // When
        val result = postRepository.searchPosts(searchQuery, pageable)

        // Then
        assertEquals(2, result.totalElements)
        assertTrue(result.content.any { it.title.contains("Kotlin", ignoreCase = true) })
        assertTrue(result.content.all { it.status == PostStatus.PUBLISHED })
    }

    @Test
    fun `searchPosts should return empty result for non-existing term`() {
        // Given
        val pageable = PageRequest.of(0, 10)
        val searchQuery = "nonexistentterm"

        // When
        val result = postRepository.searchPosts(searchQuery, pageable)

        // Then
        assertEquals(0, result.totalElements)
        assertTrue(result.content.isEmpty())
    }

    @Test
    fun `searchPosts should search in both title and content`() {
        // Given
        val pageable = PageRequest.of(0, 10)

        // When - ищем по слову из контента
        val result = postRepository.searchPosts("concise", pageable)

        // Then
        assertEquals(1, result.totalElements)
        assertEquals("Introduction to Kotlin Programming", result.content.first().title)
    }

    @Test
    fun `searchPosts should support multiple search terms`() {
        // Given
        val pageable = PageRequest.of(0, 10)

        // When - ищем по нескольким словам
        val result = postRepository.searchPosts("Kotlin & programming", pageable)

        // Then
        assertEquals(2, result.totalElements) // Оба поста про Kotlin
        assertTrue(result.content.all { it.title.contains("Kotlin", ignoreCase = true) })
    }

    @Test
    fun `searchPosts should return results ordered by relevance`() {
        // Given
        val pageable = PageRequest.of(0, 10)

        // When
        val result = postRepository.searchPosts("Kotlin", pageable)

        // Then - пост с обоими словами должен быть первым
        val posts = result.content
        assertTrue(posts.size >= 2)

        // Пост "Kotlin vs Java" должен иметь высший рейтинг релевантности
        val kotlinVsJavaPost = posts.find { it.slug == "kotlin-vs-java" }
        assertNotNull(kotlinVsJavaPost)

        // Проверяем что он среди первых результатов
        assertTrue(posts.indexOf(kotlinVsJavaPost) < 2)
    }

    @Test
    fun `searchPosts should not return draft posts`() {
        // Given
        val pageable = PageRequest.of(0, 10)

        // When - ищем слово которое есть в draft посте
        val result = postRepository.searchPosts("programming", pageable)

        // Then - только опубликованные посты
        assertEquals(3, result.totalElements) // Все опубликованные посты содержат "programming"
        assertTrue(result.content.all { it.status == PostStatus.PUBLISHED })
        assertTrue(result.content.none { it.slug == "draft-programming" })
    }

    @Test
    fun `searchPosts should handle special characters`() {
        // Given
        val pageable = PageRequest.of(0, 10)

        // When - ищем с специальными символами
        val result = postRepository.searchPosts("Kotlin & safe", pageable)

        // Then
        assertEquals(1, result.totalElements)
        assertEquals("Introduction to Kotlin Programming", result.content.first().title)
    }

    @Test
    fun `searchPosts should return paginated results`() {
        // Given
        val firstPage = PageRequest.of(0, 1)
        val secondPage = PageRequest.of(1, 1)

        // When
        val firstPageResult = postRepository.searchPosts("programming", firstPage)
        val secondPageResult = postRepository.searchPosts("programming", secondPage)

        // Then
        assertEquals(3, firstPageResult.totalElements)
        assertEquals(1, firstPageResult.content.size)
        assertEquals(1, secondPageResult.content.size)
        assertTrue(firstPageResult.content.first().slug != secondPageResult.content.first().slug)
    }

    @Test
    fun `findPublishedPosts should work with search combination`() {
        // Given
        val pageable = PageRequest.of(0, 10)

        // When - сначала фильтруем по тегу, потом ищем
        val filteredByTag = postRepository.findPublishedPosts(kotlinTag.id, null, pageable)
        val searchInFiltered = postRepository.searchPosts("programming", pageable)

        // Then
        assertEquals(2, filteredByTag.totalElements) // 2 поста с тегом Kotlin
        assertEquals(3, searchInFiltered.totalElements) // 3 опубликованных поста с "programming"
    }

    @Test
    fun `searchPosts should support partial word matching`() {
        // Given
        val pageable = PageRequest.of(0, 10)

        // When - ищем по части слова
        val result = postRepository.searchPosts("progr:*", pageable)

        // Then
        assertEquals(3, result.totalElements) // Все посты с "programming"
    }

    @Test
    fun `searchPosts should be case insensitive`() {
        // Given
        val pageable = PageRequest.of(0, 10)

        // When - ищем в нижнем регистре
        val lowerCaseResult = postRepository.searchPosts("kotlin", pageable)

        // When - ищем в верхнем регистре
        val upperCaseResult = postRepository.searchPosts("KOTLIN", pageable)

        // Then - результаты должны быть одинаковыми
        assertEquals(lowerCaseResult.totalElements, upperCaseResult.totalElements)
        assertEquals(2, lowerCaseResult.totalElements)
    }

    @Test
    fun `should capture user id in audit log`() {
        // Given - устанавливаем пользовательский контекст
//        jdbcTemplate.execute("SET LOCAL app.current_user_id = '${testUser.id}'")

        // When - создаем изменение
//        testPost.title = "Change with user context"
        var testPost = postRepository.findByStatus(PostStatus.DRAFT, Pageable.ofSize(1))

        // Then - проверяем что user_id заполнен в аудит логе
        val auditLogs = postAuditLogRepository.findByPostIdOrderByCreatedAtDesc(testPost.content[0].id, Pageable.ofSize(1))
        val auditLog = auditLogs.first()

        assertEquals(testUser.id, auditLog.user?.id)
        assertEquals("UPDATE", auditLog.action.name)
        assertTrue(auditLog.changedFields.containsKey("title"))
    }
}