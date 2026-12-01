
package com.vinteque.vinteque.dto

import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class EarlyAccessRequestDto(

    @field:NotBlank
    @field:Size(max = 150)
    val fullName: String,

    @field:NotBlank
    @field:Email
    @field:Size(max = 255)
    val email: String,

    @field:Size(max = 30)
    val phone: String? = null,

    @field:NotBlank
    @field:Size(max = 100)
    val city: String,

    @field:NotBlank
    @field:Pattern(
        regexp = "^(landlord|agent|tenant)$",
        message = "Role must be landlord, agent, or tenant"
    )
    val role: String,

    @field:NotBlank
    @field:Size(max = 100)
    val managementMethod: String,

    @field:Size(max = 20)
    val improvementAreas: List<String> = emptyList(),

    val notes: String? = null,

    @field:AssertTrue(message = "Privacy consent is required")
    val consent: Boolean,

    val researchConsent: Boolean = false
)
