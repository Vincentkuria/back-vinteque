
package com.vinteque.vinteque.service

import com.vinteque.vinteque.dto.EarlyAccessRequestDto
import com.vinteque.vinteque.model.EarlyAccess
import com.vinteque.vinteque.repository.EarlyAccessRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@Service
class EarlyAccessService(
    private val earlyAccessRepository: EarlyAccessRepository,
    private val sseService: SseService
) {

    @Transactional
    fun create(request: EarlyAccessRequestDto): EarlyAccess {

        val earlyAccess = EarlyAccess(
            fullName = request.fullName.trim(),
            email = request.email.trim().lowercase(),
            phone = request.phone?.trim()?.takeIf { it.isNotBlank() },
            city = request.city.trim(),
            role = request.role.lowercase(),
            managementMethod = request.managementMethod.trim(),
            improvementAreas = request.improvementAreas
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct(),
            notes = request.notes?.trim()?.takeIf { it.isNotBlank() },
            consent = request.consent,
            researchConsent = request.researchConsent
        )

        val savedEarlyAccess = earlyAccessRepository.save(earlyAccess)

        sseService.sendEvent(savedEarlyAccess,"early-access_new_message" )

        return savedEarlyAccess
    }

    @Transactional(readOnly = true)
    fun getAll(
        page: Int,
        size: Int,
        status: String?
    ): Page<EarlyAccess> {

        val pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.DESC, "createdAt")
        )

        return if (status.isNullOrBlank()) {
            earlyAccessRepository.findAll(pageable)
        } else {
            earlyAccessRepository.findAllByStatusOrderByCreatedAtDesc(
                status.lowercase(),
                pageable
            )
        }
    }

    @Transactional(readOnly = true)
    fun getUnreadCount(): Long {
        return earlyAccessRepository.countByStatus("unread")
    }

    @Transactional
    fun markAsRead(id: UUID): EarlyAccess {

        val earlyAccess = earlyAccessRepository.findById(id)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Early access submission not found"
                )
            }

        earlyAccess.status = "read"

        return earlyAccessRepository.save(earlyAccess)
    }

    @Transactional
    fun delete(id: UUID) {

        if (!earlyAccessRepository.existsById(id)) {
            throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Early access submission not found"
            )
        }

        earlyAccessRepository.deleteById(id)
    }
}
