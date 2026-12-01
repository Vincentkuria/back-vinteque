
package com.vinteque.vinteque.model

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "early_access_submissions")
class EarlyAccess(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @Column(name = "full_name", nullable = false, length = 150)
    var fullName: String,

    @Column(nullable = false, length = 255)
    var email: String,

    @Column(length = 30)
    var phone: String? = null,

    @Column(nullable = false, length = 100)
    var city: String,

    @Column(nullable = false, length = 30)
    var role: String,

    @Column(name = "management_method", nullable = false, length = 100)
    var managementMethod: String,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "improvement_areas", nullable = false, columnDefinition = "jsonb")
    var improvementAreas: List<String> = emptyList(),

    @Column(columnDefinition = "TEXT")
    var notes: String? = null,

    @Column(nullable = false)
    var consent: Boolean = true,

    @Column(name = "consent_at")
    var consentAt: Instant? = null,

    @Column(name = "research_consent", nullable = false)
    var researchConsent: Boolean = false,

    @Column(name = "research_consent_at")
    var researchConsentAt: Instant? = null,

    @Column(nullable = false, length = 20)
    var status: String = "unread",

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant? = null,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant? = null
) {

    @PrePersist
    fun onCreate() {
        val now = Instant.now()

        createdAt = now
        updatedAt = now

        if (consent) {
            consentAt = now
        }

        if (researchConsent) {
            researchConsentAt = now
        }
    }

    @PreUpdate
    fun onUpdate() {
        updatedAt = Instant.now()
    }
}
