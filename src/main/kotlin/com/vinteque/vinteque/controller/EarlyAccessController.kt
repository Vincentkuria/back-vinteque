
package com.vinteque.vinteque.controller

import com.vinteque.vinteque.dto.EarlyAccessRequestDto
import com.vinteque.vinteque.model.EarlyAccess
import com.vinteque.vinteque.service.EarlyAccessService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/public/early-access")
class EarlyAccessController(
    private val earlyAccessService: EarlyAccessService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody request: EarlyAccessRequestDto
    ): EarlyAccess {
        return earlyAccessService.create(request)
    }
}
