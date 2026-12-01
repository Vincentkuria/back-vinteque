package com.vinteque.vinteque.controller

import com.vinteque.vinteque.model.Testimonial
import com.vinteque.vinteque.service.TestimonialService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/public/testimonials")
class PublicTestimonialController(
    private val testimonialService: TestimonialService
) {

    @GetMapping
    fun getAllTestimonials(): ResponseEntity<List<Testimonial>> {
        val testimonials = testimonialService.getAllTestimonials()
        return ResponseEntity.ok(testimonials)
    }
}