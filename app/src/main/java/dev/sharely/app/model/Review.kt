package dev.sharely.app.model

data class Review(
    var reviewId: String = "",
    var requestId: String = "",
    var reviewerId: String = "",
    var revieweeId: String = "",
    var rating: Float = 0.0F,
    var tags: List<String> = emptyList()
)
