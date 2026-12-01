package com.vinteque.vinteque.service

import com.vinteque.vinteque.dto.PartnerRequestDto
import com.vinteque.vinteque.model.Partner
import com.vinteque.vinteque.repository.PartnerRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@Service
class PartnerService(
    private val partnerRepository: PartnerRepository,
    private val sseService: SseService
) {

    @Transactional
    fun create(request: PartnerRequestDto): Partner {
        val partner = Partner(
            name = request.name.trim(),
            email = request.email.trim().lowercase(),
            organisation = request.organisation.trim(),
            interest = request.interest.trim(),
            message = request.message.trim(),
            consent = request.consent
        )

        val savedPartner = partnerRepository.save(partner)

        sseService.sendEvent(savedPartner,"partners_new_message")

        return savedPartner
    }

    @Transactional(readOnly = true)
    fun getAll(
        page: Int,
        size: Int,
        status: String?
    ): Page<Partner> {

        val pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.DESC, "createdAt")
        )

        return if (status.isNullOrBlank()) {
            partnerRepository.findAll(pageable)
        } else {
            partnerRepository.findAllByStatusOrderByCreatedAtDesc(
                status.lowercase(),
                pageable
            )
        }
    }

    @Transactional(readOnly = true)
    fun getUnreadCount(): Long {
        return partnerRepository.countByStatus("unread")
    }

    @Transactional
    fun markAsRead(id: UUID): Partner {
        val partner = partnerRepository.findById(id)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Partner submission not found"
                )
            }

        partner.status = "read"

        return partnerRepository.save(partner)
    }

    @Transactional
    fun delete(id: UUID) {
        if (!partnerRepository.existsById(id)) {
            throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Partner submission not found"
            )
        }

        partnerRepository.deleteById(id)
    }
}
