package ru.vtb.study.postgres.kblog.controller

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import ru.vtb.study.postgres.kblog.entity.User
import ru.vtb.study.postgres.kblog.model.*
import ru.vtb.study.postgres.kblog.service.PostService
import ru.vtb.study.postgres.kblog.utils.toResponse
import java.util.*

@RestController
@RequestMapping("/api/posts")
class PostController(
    private val postService: PostService
) {

    @GetMapping
    fun getPublishedPosts(
        @RequestParam(required = false) tag: String?,
        @RequestParam(required = false) author: UUID?,
        @PageableDefault(size = 20) pageable: Pageable
    ): Page<PostResponse> {
        return postService.getPublishedPosts(tag, author, pageable)
            .map { it.toResponse() }
    }

//    @PostMapping
//    @PreAuthorize("isAuthenticated()")
//    fun createPost(
//        @Valid @RequestBody request: CreatePostRequest,
//        @AuthenticationPrincipal user: User
//    ): ResponseEntity<PostResponse> {
//        val post = postService.createPost(request, user)
//        return ResponseEntity.ok(post.toResponse())
//    }

//    @PutMapping("/{id}")
//    @PreAuthorize("isAuthenticated()")
//    fun updatePost(
//        @PathVariable id: UUID,
//        @Valid @RequestBody request: UpdatePostRequest,
//        @AuthenticationPrincipal user: User
//    ): ResponseEntity<PostResponse> {
//        val post = postService.updatePost(id, request, user)
//        return ResponseEntity.ok(post.toResponse())
//    }
//
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    fun deletePost(
        @PathVariable id: UUID,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<Unit> {
        postService.deletePost(id, user)
        return ResponseEntity.noContent().build()
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("isAuthenticated()")
    fun publishPost(
        @PathVariable id: UUID,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<PostResponse> {
        val post = postService.publishPost(id, user)
        return ResponseEntity.ok(post.toResponse())
    }
}