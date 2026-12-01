package com.vinteque.vinteque.service

import com.vinteque.vinteque.model.Message
import org.springframework.stereotype.Service
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter

@Service
class SseService {
    private var emitter: SseEmitter? = null

    fun connect(): SseEmitter{
        emitter = SseEmitter(0L)

        emitter?.onCompletion {
            this.emitter=null
        }

        emitter?.onTimeout {
            this.emitter?.complete()
        }

        emitter?.onError {
            this.emitter=null
        }

        emitter

        return emitter!!
    }

    fun sendEvent(data: Any,eventName: String) {
        try {
            emitter?.send(
                SseEmitter.event()
                    .name(eventName)
                    .data(data)
            )
        }catch (e: Exception){
            emitter?.completeWithError(e)
            emitter=null
        }

    }
}