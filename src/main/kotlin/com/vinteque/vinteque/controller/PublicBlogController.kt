package com.vinteque.vinteque.controller

import com.vinteque.vinteque.model.Blog
import com.vinteque.vinteque.service.BlogService
import org.springframework.data.domain.Page
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/public/blogs")
class PublicBlogController(
    private val blogService: BlogService
) {
    @GetMapping("/published")
    fun getPublishedBlogs(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int
    ): ResponseEntity<Page<Blog>> {
        val blogs = blogService.getPublishedBlogs(page, size)
        return ResponseEntity.ok(blogs)
    }

    @GetMapping("/{id}")
    fun getBlogById(@PathVariable id: UUID): ResponseEntity<Blog> {
        val blog = blogService.getBlogById(id)
        return ResponseEntity.ok(blog)
    }
}