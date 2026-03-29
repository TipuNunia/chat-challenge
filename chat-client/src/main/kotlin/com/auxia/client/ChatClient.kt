package com.auxia.client

import com.auxia.chat.grpc.ChatMessage
import com.auxia.chat.grpc.ChatServiceGrpcKt
import com.auxia.chat.grpc.JoinRequest
import io.grpc.ManagedChannelBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.Scanner

fun main() {
    val scanner = Scanner(System.`in`)
    println("Enter your username:")
    val username = scanner.nextLine()

    val channel = ManagedChannelBuilder.forAddress("localhost", 9090)
        .usePlaintext()
        .build()

    val stub = ChatServiceGrpcKt.ChatServiceCoroutineStub(channel)

    runBlocking {
        // Start a coroutine to receive messages
        launch(Dispatchers.IO) {
            try {
                stub.join(JoinRequest.newBuilder().setUsername(username).build())
                    .collect { message ->
                        if (message.sender != username) {
                            println("\n[${message.sender}] ${message.content}")
                        }
                    }
            } catch (e: Exception) {
                println("Connection lost: ${e.message}")
            }
        }

        println("Connected to chat server! Type your messages below:")
        while (true) {
            val input = readlnOrNull() ?: break
            if (input.equals("exit", ignoreCase = true)) {
                break
            }
            try {
                stub.send(
                    ChatMessage.newBuilder()
                        .setSender(username)
                        .setContent(input)
                        .setTimestamp(System.currentTimeMillis())
                        .build()
                )
            } catch (e: Exception) {
                println("Failed to send message: ${e.message}")
            }
        }
    }
    
    channel.shutdown()
}
