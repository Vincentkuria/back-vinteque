package com.vinteque.vinteque.dto

import jakarta.validation.constraints.NotBlank
import java.util.UUID

data class CommentRequestDto(
    @field:NotBlank
    var leadId: UUID,
    @field:NotBlank
    var stageName: String,
    @field:NotBlank
    var commentText: String
)
