
package com.vinteque.vinteque.repository

import com.vinteque.vinteque.model.EarlyAccess
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface EarlyAccessRepository : JpaRepository<EarlyAccess, UUID> {

    fun findAllByStatusOrderByCreatedAtDesc(
        status: String,
        pageable: Pageable
    ): Page<EarlyAccess>

    fun countByStatus(status: String): Long
}
