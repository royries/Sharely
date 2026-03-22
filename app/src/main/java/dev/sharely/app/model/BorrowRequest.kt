package dev.sharely.app.model

data class BorrowRequest(
    var requestId: String = "",
    var borrowerId: String = "",
    var ownerId: String = "",
    var itemId: String = "",
    var startTime: Long = 0L,
    var dueTime: Long = 0L,
    var status: String = "",
    var message: String = ""
)
