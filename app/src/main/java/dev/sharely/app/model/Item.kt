package dev.sharely.app.model

data class Item(
    var itemId: String = "",
    var ownerId: String = "",
    var title: String = "",
    var category: String = "",
    var description: String = "",
    var photoUrl: String = "",
    var availability: Boolean = true,
    var pickupNotes: String = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0
) {

    class Builder(
        var itemId: String = "",
        var ownerId: String = "",
        var title: String = "",
        var category: String = "",
        var description: String = "",
        var photoUrl: String = "",
        var availability: Boolean = true,
        var pickupNotes: String = "",
        var latitude: Double = 0.0,
        var longitude: Double = 0.0
    ) {
        fun itemId(itemId: String) = apply { this.itemId = itemId }
        fun ownerId(ownerId: String) = apply { this.ownerId = ownerId }
        fun title(title: String) = apply { this.title = title }
        fun category(category: String) = apply { this.category = category }
        fun description(description: String) = apply { this.description = description }
        fun photoUrl(photoUrl: String) = apply { this.photoUrl = photoUrl }
        fun availability(availability: Boolean) = apply { this.availability = availability }
        fun pickupNotes(pickupNotes: String) = apply { this.pickupNotes = pickupNotes }
        fun latitude(latitude: Double) = apply { this.latitude = latitude }
        fun longitude(longitude: Double) = apply { this.longitude = longitude }

        fun build() = Item(
            itemId, ownerId, title, category, description,
            photoUrl, availability, pickupNotes, latitude, longitude
        )
    }
}
