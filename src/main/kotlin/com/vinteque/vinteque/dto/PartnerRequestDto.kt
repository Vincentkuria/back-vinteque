
package com.vinteque.vinteque.dto

import jakarta.validation.constraints.*

data class PartnerRequestDto(

    @field:NotBlank
    @field:Size(max = 150)
    val name: String,

    @field:NotBlank
    @field:Email
    @field:Size(max = 255)
    val email: String,

    @field:NotBlank
    @field:Size(max = 200)
    val organisation: String,

    @field:NotBlank
    @field:Size(max = 100)
    val interest: String,

    @field:NotBlank
    val message: String,

    @field:AssertTrue(message = "Consent is required")
    val consent: Boolean
)
