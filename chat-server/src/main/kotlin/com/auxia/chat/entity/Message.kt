package com.auxia.chat.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "messages")
class Message(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    @Column(nullable = false)
    var sender: String,

    @Column(nullable = false, length = 1000)
    var content: String,

    @Column(nullable = false)
    var timestamp: Instant = Instant.now()
)
