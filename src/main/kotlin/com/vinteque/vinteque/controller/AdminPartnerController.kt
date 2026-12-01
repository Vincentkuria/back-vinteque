
package com.vinteque.vinteque.controller

import com.vinteque.vinteque.model.Partner
import com.vinteque.vinteque.service.PartnerService
import com.vinteque.vinteque.service.SseService
import org.springframework.data.domain.Page
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.UUID

@RestController
@RequestMapping("/admin/partners")
class AdminPartnerController(
    private val partnerService: PartnerService,
    private val sseService: SseService
) {

    @GetMapping
    fun getAll(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(required = false) status: String?
    ): Page<Partner> {

        require(page >= 0) { "Page must not be negative" }
        require(size in 1..100) { "Page size must be between 1 and 100" }

        return partnerService.getAll(page, size, status)
    }

    @GetMapping("/sse", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun connect(): SseEmitter {
        return sseService.connect()
    }

    @GetMapping("/unread-count")
    fun getUnreadCount(): Map<String, Long> {
        return mapOf(
            "count" to partnerService.getUnreadCount()
        )
    }

    @PatchMapping("/{id}/read")
    fun markAsRead(
        @PathVariable id: UUID
    ): Partner {
        return partnerService.markAsRead(id)
    }

    @DeleteMapping("/{id}")
    fun delete(
        @PathVariable id: UUID
    ): Map<String, String> {
        partnerService.delete(id)

        return mapOf(
            "message" to "Partner submission deleted successfully"
        )
    }
}
