package com.vinteque.vinteque.controller

import com.vinteque.vinteque.model.Message
import com.vinteque.vinteque.service.MessageService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/public/messages")
class PublicMessageController(
    private val messageService: MessageService
) {

    @PostMapping
    fun createMessage(@RequestBody message: Message): ResponseEntity<Message> {
        val createdMessage = messageService.createMessage(message)
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMessage)
    }
}