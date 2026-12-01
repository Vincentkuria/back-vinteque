
package com.vinteque.vinteque.controller

import com.vinteque.vinteque.model.EarlyAccess
import com.vinteque.vinteque.service.EarlyAccessService
import com.vinteque.vinteque.service.SseService
import org.springframework.data.domain.Page
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.UUID

@RestController
@RequestMapping("/admin/early-access")
class AdminEarlyAccessController(
    private val earlyAccessService: EarlyAccessService,
    private val sseService: SseService
) {

    @GetMapping
    fun getAll(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(required = false) status: String?
    ): Page<EarlyAccess> {

        require(page >= 0) {
            "Page must not be negative"
        }

        require(size in 1..100) {
            "Page size must be between 1 and 100"
        }

        if (!status.isNullOrBlank()) {
            require(status.lowercase() in listOf("read", "unread")) {
                "Status must be read or unread"
            }
        }

        return earlyAccessService.getAll(page, size, status)
    }

    @GetMapping(
        "/sse",
        produces = [MediaType.TEXT_EVENT_STREAM_VALUE]
    )
    fun connect(): SseEmitter {
        return sseService.connect()
    }

    @GetMapping("/unread-count")
    fun getUnreadCount(): Map<String, Long> {
        return mapOf(
            "count" to earlyAccessService.getUnreadCount()
        )
    }

    @PatchMapping("/{id}/read")
    fun markAsRead(
        @PathVariable id: UUID
    ): EarlyAccess {
        return earlyAccessService.markAsRead(id)
    }

    @DeleteMapping("/{id}")
    fun delete(
        @PathVariable id: UUID
    ): Map<String, String> {

        earlyAccessService.delete(id)

        return mapOf(
            "message" to "Early access submission deleted successfully"
        )
    }
}
