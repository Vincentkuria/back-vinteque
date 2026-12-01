package com.vinteque.vinteque.service

import com.vinteque.vinteque.model.Comment
import com.vinteque.vinteque.model.Lead
import com.vinteque.vinteque.model.StageComments
import com.vinteque.vinteque.repository.LeadRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import tools.jackson.module.kotlin.jacksonObjectMapper
import java.time.Instant
import java.util.UUID

@Service
class LeadService(
    private val leadRepository: LeadRepository,
    private val stageService: StageService,
) {

    fun getLeadByCurrentStage(stageName: String?,pageNumber: Int,pageSize: Int): Iterable<Lead?> {
        val pageable: Pageable = PageRequest.of(pageNumber, pageSize)
        if (stageName.isNullOrBlank()) {
            return leadRepository.findAll(pageable)
        }else{
            return leadRepository.findByCurrentStage(stageName,pageable)
        }
    }

    fun updateStage(stageId: UUID,leadID: UUID): Boolean {
        val lead=leadRepository.findById(leadID).orElse(null)
        val stage=stageService.getById(stageId)
        if (lead != null && stage != null) {
            lead.currentStage=stage.name
            leadRepository.save(lead)
            return true
        }
        return false
    }

    fun addComment(leadID: UUID,stageName: String, text: String): Lead {
        val lead: Lead=leadRepository.findById(leadID).orElseThrow()
        val comment= Comment(
            id = UUID.randomUUID().toString(),
            text = text,
            Instant.now().toString()
        )

        if (lead.comments.any { it.stageName == stageName }) {
            lead.comments = lead.comments.map { stageComment ->
                if(stageComment.stageName==stageName){
                    stageComment.copy(
                        comments = stageComment.comments + comment
                    )

                }else {
                    stageComment
                }
            } as MutableList<StageComments>
            lead.lastContacted= Instant.now()
            leadRepository.save(lead)
            return lead
        }else{
            val stageComments= StageComments(
                stageName = stageName,
                comments = listOf()
            )
            stageComments.comments += comment
            lead.comments += stageComments
            lead.lastContacted= Instant.now()
            leadRepository.save(lead)
            return lead
        }

    }
}