
package com.vinteque.vinteque.controller

import com.vinteque.vinteque.dto.PartnerRequestDto
import com.vinteque.vinteque.model.Partner
import com.vinteque.vinteque.service.PartnerService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/public/partners")
class PartnerController(
    private val partnerService: PartnerService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody request: PartnerRequestDto
    ): Partner {
        return partnerService.create(request)
    }
}
