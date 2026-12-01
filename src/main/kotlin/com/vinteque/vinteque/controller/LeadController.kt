package com.vinteque.vinteque.controller

import com.vinteque.vinteque.dto.CommentRequestDto
import com.vinteque.vinteque.dto.MoveLeadRequestDto
import com.vinteque.vinteque.model.Lead
import com.vinteque.vinteque.model.StageComments
import com.vinteque.vinteque.service.LeadImportResult
import com.vinteque.vinteque.service.LeadImportService
import com.vinteque.vinteque.service.LeadService
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import kotlin.to

@RestController
@RequestMapping(value = ["/leads"])
class LeadController(
    private val leadService: LeadService,
    private val leadImportService: LeadImportService,
    ) {

    @GetMapping
    fun getLeadsByCurrentStage(@RequestParam stageName: String?, @RequestParam(defaultValue = "0") pageNumber:Int, @RequestParam(defaultValue = "20") pageSize:Int): ResponseEntity<Iterable<Lead?>> {
        return ResponseEntity.ok(leadService.getLeadByCurrentStage(stageName, pageNumber, pageSize))
    }

    @PostMapping(
        "/import",
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE]
    )
    fun importExcel(
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<LeadImportResult> {
        val result = leadImportService.importExcel(file)
        return ResponseEntity.ok(result)
    }

    @PostMapping("/move")
    fun moveLead(
        @RequestBody(required = true) moveLeadRequestDto: MoveLeadRequestDto
    ): ResponseEntity.BodyBuilder {
        if(leadService.updateStage(stageId = moveLeadRequestDto.toStage, leadID = moveLeadRequestDto.leadId)){
            return ResponseEntity.ok()
        }
        return ResponseEntity.badRequest()
    }

    @PostMapping("/comment")
    fun commentLead(@RequestBody(required = true) commentRequestDto: CommentRequestDto): ResponseEntity<Map<String, Lead>> {
        return ResponseEntity.ok( mapOf<String, Lead>("lead" to leadService.addComment(commentRequestDto.leadId,commentRequestDto.stageName,commentRequestDto.commentText)))

    }

}