package com.vinteque.vinteque.dto

import java.util.UUID

data class MoveLeadRequestDto(
    var leadId: UUID,
    var toStage: UUID
)
