package com.vinteque.vinteque.repository

import com.vinteque.vinteque.model.Testimonial
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TestimonialRepository: JpaRepository<Testimonial, Long> {
}