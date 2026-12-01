
package com.vinteque.vinteque.model

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "partners")
class Partner(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @Column(nullable = false, length = 150)
    var name: String,

    @Column(nullable = false, length = 255)
    var email: String,

    @Column(nullable = false, length = 200)
    var organisation: String,

    @Column(nullable = false, length = 100)
    var interest: String,

    @Column(nullable = false, columnDefinition = "TEXT")
    var message: String,

    @Column(nullable = false)
    var consent: Boolean = true,

    @Column(name = "consent_at")
    var consentAt: Instant? = null,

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
    }

    @PreUpdate
    fun onUpdate() {
        updatedAt = Instant.now()
    }
}
