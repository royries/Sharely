package dev.sharely.app.model

data class Message(
    var messageId: String = "",
    var senderId: String = "",
    var text: String = "",
    var messageType: String = "",
    var timestamp: Long = 0L
)
