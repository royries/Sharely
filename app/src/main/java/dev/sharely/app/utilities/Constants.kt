package dev.sharely.app.utilities

object Constants {

    object DB {
        const val USERS_REF: String = "USERS"
        const val ITEMS_REF: String = "ITEMS"
        const val REQUESTS_REF: String = "REQUESTS"
        const val MESSAGES_REF: String = "MESSAGES"
        const val REVIEWS_REF: String = "REVIEWS"
    }

    object Activities {
        const val SPLASH: String = "SPLASH"
        const val LOGIN: String = "LOGIN"
        const val ONBOARDING: String = "ONBOARDING"
        const val HOME: String = "HOME"
        const val ITEM_DETAILS: String = "ITEM_DETAILS"
        const val ADD_EDIT_ITEM: String = "ADD_EDIT_ITEM"
        const val REQUEST_CONFIRMATION: String = "REQUEST_CONFIRMATION"
        const val CHAT: String = "CHAT"
        const val RATING: String = "RATING"
    }

    object BundleKeys {
        const val ITEM_ID: String = "ITEM_ID"
        const val REQUEST_ID: String = "REQUEST_ID"
        const val USER_ID: String = "USER_ID"
        const val ITEM_OBJECT: String = "ITEM_OBJECT"
    }

    object Categories {
        const val ALL: String = "All"
        const val TOOLS: String = "Tools"
        const val CAMPING: String = "Camping"
        const val GARDEN: String = "Garden"
        const val KITCHEN: String = "Kitchen"
        const val ELECTRONICS: String = "Electronics"
    }

    object RequestStatus {
        const val PENDING: String = "PENDING"
        const val ACCEPTED: String = "ACCEPTED"
        const val DECLINED: String = "DECLINED"
        const val ACTIVE: String = "ACTIVE"
        const val RETURNED: String = "RETURNED"
    }

    object MessageType {
        const val TEXT: String = "TEXT"
        const val ACTION: String = "ACTION"
    }

    object ReviewTags {
        const val ON_TIME: String = "On time"
        const val FRIENDLY: String = "Friendly"
        const val ITEM_AS_DESCRIBED: String = "Item as described"
        const val GREAT_COMMUNICATOR: String = "Great communicator"
    }

    object Storage {
        const val ITEM_PHOTOS: String = "item_photos"
    }
}
