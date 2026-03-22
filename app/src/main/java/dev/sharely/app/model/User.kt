package dev.sharely.app.model

data class User(
    var uid: String = "",
    var displayName: String = "",
    var profilePhotoUrl: String = "",
    var email: String = "",
    var searchRadius: Double = 5.0,
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    var reliabilityRating: Float = 0.0F,
    var successfulLends: Int = 0
)
