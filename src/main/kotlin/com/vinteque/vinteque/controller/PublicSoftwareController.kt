package com.vinteque.vinteque.controller

import com.vinteque.vinteque.model.Software
import com.vinteque.vinteque.service.SoftwareService
import org.springframework.data.domain.Page
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/public/software")
class PublicSoftwareController(
    private val softwareService: SoftwareService,
) {

    @GetMapping("/published")
    fun getPublishedSoftware(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int
    ): ResponseEntity<Page<Software>> {
        val software = softwareService.getPublishedSoftware(page, size)
        return ResponseEntity.ok(software)
    }

    @GetMapping("/{id}")
    fun getSoftwareById(@PathVariable id: UUID): ResponseEntity<Software> {
        val software = softwareService.getSoftwareById(id)
        return ResponseEntity.ok(software)
    }
}