package com.auxia.chat.repository

import com.auxia.chat.entity.Message
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface MessageRepository : JpaRepository<Message, String> {
    fun findTop50ByOrderByTimestampDesc(): List<Message>
}
