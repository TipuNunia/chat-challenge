package com.auxia.chat.service

import com.auxia.chat.entity.Message
import com.auxia.chat.grpc.ChatMessage
import com.auxia.chat.grpc.ChatServiceGrpcKt
import com.auxia.chat.grpc.JoinRequest
import com.auxia.chat.grpc.SendResponse
import com.auxia.chat.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import net.devh.boot.grpc.server.service.GrpcService
import org.slf4j.LoggerFactory
import java.time.Instant

@GrpcService
class ChatServiceImpl(
    private val messageRepository: MessageRepository
) : ChatServiceGrpcKt.ChatServiceCoroutineImplBase() {

    private val logger = LoggerFactory.getLogger(javaClass)

    // A shared flow to broadcast messages to all connected clients
    private val messageSharedFlow = MutableSharedFlow<ChatMessage>(extraBufferCapacity = 100)

    override fun join(request: JoinRequest): Flow<ChatMessage> = flow {
        logger.info("User joined: {}", request.username)

        // Optionally send history
        val history = messageRepository.findTop50ByOrderByTimestampDesc().reversed()
        for (msg in history) {
            emit(
                ChatMessage.newBuilder()
                    .setId(msg.id ?: "")
                    .setSender(msg.sender)
                    .setContent(msg.content)
                    .setTimestamp(msg.timestamp.toEpochMilli())
                    .build()
            )
        }

        // Keep emitting new messages
        emitAll(messageSharedFlow.asSharedFlow())
    }

    override suspend fun send(request: ChatMessage): SendResponse {
        logger.info("Received message from {}: {}", request.sender, request.content)
        
        try {
            // Save to DB
            val savedMessage = messageRepository.save(
                Message(
                    sender = request.sender,
                    content = request.content,
                    timestamp = Instant.ofEpochMilli(request.timestamp)
                )
            )

            // Broadcast
            val messageToBroadcast = ChatMessage.newBuilder(request)
                .setId(savedMessage.id ?: "")
                .build()

            messageSharedFlow.tryEmit(messageToBroadcast)

            return SendResponse.newBuilder().setSuccess(true).build()
        } catch (e: Exception) {
            logger.error("Failed to process message", e)
            return SendResponse.newBuilder()
                .setSuccess(false)
                .setErrorMessage(e.message ?: "Unknown error")
                .build()
        }
    }
}
