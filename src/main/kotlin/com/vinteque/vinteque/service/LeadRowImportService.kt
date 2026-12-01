package com.vinteque.vinteque.service

import com.vinteque.vinteque.model.Lead
import com.vinteque.vinteque.repository.LeadRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional

@Service
class LeadRowImportService(
    private val leadRepository: LeadRepository
) {

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun insert(lead: Lead): Lead {
        return leadRepository.saveAndFlush(lead)
    }
}