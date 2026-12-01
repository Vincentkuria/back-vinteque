
package com.vinteque.vinteque.repository

import com.vinteque.vinteque.model.Partner
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface PartnerRepository : JpaRepository<Partner, UUID> {

    fun findAllByOrderByCreatedAtDesc(pageable: Pageable): Page<Partner>

    fun findAllByStatusOrderByCreatedAtDesc(
        status: String,
        pageable: Pageable
    ): Page<Partner>

    fun countByStatus(status: String): Long
}
