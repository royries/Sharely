package dev.sharely.app.utilities

import android.util.Log
import com.google.firebase.database.FirebaseDatabase
import dev.sharely.app.model.BorrowRequest
import dev.sharely.app.model.Item
import dev.sharely.app.model.Message
import dev.sharely.app.model.Review
import dev.sharely.app.model.User

object SeedData {

    fun seedItemsIfEmpty() {
        val database = FirebaseDatabase.getInstance()
        val itemsRef = database.getReference(Constants.DB.ITEMS_REF)

        itemsRef.get().addOnSuccessListener { snapshot ->
            if (snapshot.childrenCount > 0L) {
                Log.d("SeedData", "Items already exist (${snapshot.childrenCount}), skipping seed.")
                return@addOnSuccessListener
            }

            Log.d("SeedData", "No items found, seeding full dataset...")
            seedUsers(database)
            seedItems(database)
            seedRequests(database)
            seedMessages(database)
            seedReviews(database)
            Log.d("SeedData", "Full dataset seeded.")
        }.addOnFailureListener { e ->
            Log.e("SeedData", "Failed to read items ref: ${e.message}")
        }
    }

    private fun seedUsers(database: FirebaseDatabase) {
        val usersRef = database.getReference(Constants.DB.USERS_REF)

        val users: List<User> = listOf(
            User(
                uid = "user_alice_01",
                displayName = "Alice Cohen",
                profilePhotoUrl = "https://i.pravatar.cc/300?u=alice",
                email = "alice.cohen@example.com",
                searchRadius = 5.0,
                latitude = 32.3280,
                longitude = 34.8560,
                reliabilityRating = 4.8F,
                successfulLends = 12
            ),
            User(
                uid = "user_bob_02",
                displayName = "Bob Levi",
                profilePhotoUrl = "https://i.pravatar.cc/300?u=bob",
                email = "bob.levi@example.com",
                searchRadius = 3.0,
                latitude = 32.3150,
                longitude = 34.8490,
                reliabilityRating = 4.5F,
                successfulLends = 7
            ),
            User(
                uid = "user_carol_03",
                displayName = "Carol Mizrahi",
                profilePhotoUrl = "https://i.pravatar.cc/300?u=carol",
                email = "carol.m@example.com",
                searchRadius = 10.0,
                latitude = 32.3350,
                longitude = 34.8580,
                reliabilityRating = 5.0F,
                successfulLends = 20
            ),
            User(
                uid = "user_dan_04",
                displayName = "Dan Shapira",
                profilePhotoUrl = "https://i.pravatar.cc/300?u=dan",
                email = "dan.shapira@example.com",
                searchRadius = 7.0,
                latitude = 32.3200,
                longitude = 34.8620,
                reliabilityRating = 3.9F,
                successfulLends = 3
            ),
            User(
                uid = "user_emma_05",
                displayName = "Emma Peretz",
                profilePhotoUrl = "https://i.pravatar.cc/300?u=emma",
                email = "emma.peretz@example.com",
                searchRadius = 4.0,
                latitude = 32.3100,
                longitude = 34.8530,
                reliabilityRating = 4.2F,
                successfulLends = 5
            )
        )

        users.forEach { user ->
            usersRef.child(user.uid).setValue(user)
                .addOnFailureListener { e ->
                    Log.e("SeedData", "Failed to write user ${user.uid}: ${e.message}")
                }
        }
        Log.d("SeedData", "Seeded ${users.size} users.")
    }

    private fun seedItems(database: FirebaseDatabase) {
        val itemsRef = database.getReference(Constants.DB.ITEMS_REF)

        val items: List<Item> = listOf(
            Item(
                itemId = "item_001",
                ownerId = "user_alice_01",
                title = "Cordless Power Drill",
                category = Constants.Categories.TOOLS,
                description = "Makita 18V cordless drill with 2 batteries and charger. Great for hanging shelves or assembling furniture.",
                photoUrl = "https://images.unsplash.com/photo-1572981779307-38b8cabb2407?w=400&h=400&fit=crop",
                availability = true,
                pickupNotes = "Available evenings after 6 PM. I live on the 3rd floor, buzz apartment 12.",
                latitude = 32.3280,
                longitude = 34.8560
            ),
            Item(
                itemId = "item_002",
                ownerId = "user_alice_01",
                title = "Circular Saw",
                category = Constants.Categories.TOOLS,
                description = "Bosch 7-1/4 inch circular saw. Comes with extra blade. Perfect for cutting wood planks.",
                photoUrl = "https://images.unsplash.com/photo-1504148455328-c376907d081c?w=400&h=400&fit=crop",
                availability = true,
                pickupNotes = "Same pickup as my other tools - evenings after 6 PM.",
                latitude = 32.3280,
                longitude = 34.8560
            ),
            Item(
                itemId = "item_003",
                ownerId = "user_bob_02",
                title = "4-Person Dome Tent",
                category = Constants.Categories.CAMPING,
                description = "Coleman 4-person tent, easy setup in 10 minutes. Used only twice, excellent condition. Includes rain fly.",
                photoUrl = "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=400&h=400&fit=crop",
                availability = true,
                pickupNotes = "Can meet near Netanya mall anytime on weekends.",
                latitude = 32.3150,
                longitude = 34.8490
            ),
            Item(
                itemId = "item_004",
                ownerId = "user_bob_02",
                title = "Camping Cooler 48L",
                category = Constants.Categories.CAMPING,
                description = "Large Coleman cooler, keeps ice for 3 days. Wheels and handle for easy transport.",
                photoUrl = "https://images.unsplash.com/photo-1576610942835-9a1f7e895a3e?w=400&h=400&fit=crop",
                availability = true,
                pickupNotes = "Can meet near Netanya mall anytime on weekends.",
                latitude = 32.3150,
                longitude = 34.8490
            ),
            Item(
                itemId = "item_005",
                ownerId = "user_carol_03",
                title = "Stand Mixer",
                category = Constants.Categories.KITCHEN,
                description = "KitchenAid Artisan 5-quart stand mixer in red. Includes whisk, dough hook, and paddle attachments.",
                photoUrl = "https://images.unsplash.com/photo-1594631252845-29fc4cc8cde9?w=400&h=400&fit=crop",
                availability = true,
                pickupNotes = "I work from home so flexible with pickup times. Text me 30 min before.",
                latitude = 32.3350,
                longitude = 34.8580
            ),
            Item(
                itemId = "item_006",
                ownerId = "user_carol_03",
                title = "Bread Baking Set",
                category = Constants.Categories.KITCHEN,
                description = "Dutch oven, proofing basket, bench scraper, and bread lame. Everything you need to bake sourdough.",
                photoUrl = "https://images.unsplash.com/photo-1585478259715-876acc5be8eb?w=400&h=400&fit=crop",
                availability = true,
                pickupNotes = "Text me 30 min before pickup.",
                latitude = 32.3350,
                longitude = 34.8580
            ),
            Item(
                itemId = "item_007",
                ownerId = "user_carol_03",
                title = "Garden Hose Set",
                category = Constants.Categories.GARDEN,
                description = "30m expandable garden hose with 8-pattern spray nozzle. Lightweight and easy to store.",
                photoUrl = "https://images.unsplash.com/photo-1416879595882-3373a0480b5b?w=400&h=400&fit=crop",
                availability = false,
                pickupNotes = "Text me 30 min before pickup.",
                latitude = 32.3350,
                longitude = 34.8580
            ),
            Item(
                itemId = "item_008",
                ownerId = "user_dan_04",
                title = "Bluetooth Speaker",
                category = Constants.Categories.ELECTRONICS,
                description = "JBL Charge 5 portable speaker. Waterproof, 20-hour battery. Great for outdoor events.",
                photoUrl = "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&h=400&fit=crop",
                availability = true,
                pickupNotes = "I'm near the Netanya boardwalk. Evenings preferred.",
                latitude = 32.3200,
                longitude = 34.8620
            ),
            Item(
                itemId = "item_009",
                ownerId = "user_dan_04",
                title = "Projector",
                category = Constants.Categories.ELECTRONICS,
                description = "Epson portable projector with HDMI cable. 1080p, great for movie nights or presentations.",
                photoUrl = "https://images.unsplash.com/photo-1478720568477-152d9b164e26?w=400&h=400&fit=crop",
                availability = true,
                pickupNotes = "Near the boardwalk. Can also bring to you if close by.",
                latitude = 32.3200,
                longitude = 34.8620
            ),
            Item(
                itemId = "item_010",
                ownerId = "user_emma_05",
                title = "Extension Ladder",
                category = Constants.Categories.TOOLS,
                description = "Aluminum 3.8m telescopic ladder. Folds compact for easy transport. Max load 150kg.",
                photoUrl = "https://images.unsplash.com/photo-1585245332682-3f3bbfe054da?w=400&h=400&fit=crop",
                availability = true,
                pickupNotes = "Stored in my parking garage. Available Mon-Fri mornings.",
                latitude = 32.3100,
                longitude = 34.8530
            ),
            Item(
                itemId = "item_011",
                ownerId = "user_emma_05",
                title = "Electric Lawn Mower",
                category = Constants.Categories.GARDEN,
                description = "Bosch Rotak 32 electric lawn mower. Lightweight, quiet, and eco-friendly. 30cm cutting width.",
                photoUrl = "https://images.unsplash.com/photo-1590212151175-e58edd96185b?w=400&h=400&fit=crop",
                availability = true,
                pickupNotes = "In my parking garage. Available Mon-Fri mornings.",
                latitude = 32.3100,
                longitude = 34.8530
            ),
            Item(
                itemId = "item_012",
                ownerId = "user_emma_05",
                title = "Sleeping Bag",
                category = Constants.Categories.CAMPING,
                description = "Mummy-style sleeping bag rated to 0 degrees. Compact stuff sack included. Clean and no tears.",
                photoUrl = "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=400&h=400&fit=crop&q=80",
                availability = true,
                pickupNotes = "Available Mon-Fri mornings.",
                latitude = 32.3100,
                longitude = 34.8530
            )
        )

        items.forEach { item ->
            itemsRef.child(item.itemId).setValue(item)
                .addOnFailureListener { e ->
                    Log.e("SeedData", "Failed to write ${item.itemId}: ${e.message}")
                }
        }
        Log.d("SeedData", "Seeded ${items.size} items.")
    }

    private fun seedRequests(database: FirebaseDatabase) {
        val requestsRef = database.getReference(Constants.DB.REQUESTS_REF)

        val requests: List<BorrowRequest> = listOf(
            BorrowRequest(
                requestId = "req_001",
                borrowerId = "user_bob_02",
                ownerId = "user_alice_01",
                itemId = "item_001",
                startTime = 1739520000000L,
                dueTime = 1739779200000L,
                status = Constants.RequestStatus.ACCEPTED,
                message = "Hi Alice! I need the drill to hang some shelves this weekend. Will return it clean!"
            ),
            BorrowRequest(
                requestId = "req_002",
                borrowerId = "user_dan_04",
                ownerId = "user_carol_03",
                itemId = "item_007",
                startTime = 1739433600000L,
                dueTime = 1739606400000L,
                status = Constants.RequestStatus.ACTIVE,
                message = "Hey Carol, could I borrow the hose to wash my balcony? Should only need it for a day."
            ),
            BorrowRequest(
                requestId = "req_003",
                borrowerId = "user_emma_05",
                ownerId = "user_carol_03",
                itemId = "item_005",
                startTime = 1739952000000L,
                dueTime = 1740124800000L,
                status = Constants.RequestStatus.PENDING,
                message = "I'd love to borrow your mixer for a birthday cake I'm making next week!"
            ),
            BorrowRequest(
                requestId = "req_004",
                borrowerId = "user_alice_01",
                ownerId = "user_dan_04",
                itemId = "item_009",
                startTime = 1739347200000L,
                dueTime = 1739433600000L,
                status = Constants.RequestStatus.RETURNED,
                message = "Need the projector for a presentation at work. Just for one day!"
            ),
            BorrowRequest(
                requestId = "req_005",
                borrowerId = "user_carol_03",
                ownerId = "user_bob_02",
                itemId = "item_003",
                startTime = 1740038400000L,
                dueTime = 1740384000000L,
                status = Constants.RequestStatus.PENDING,
                message = "Planning a camping trip with friends! Can I borrow the tent for the weekend?"
            ),
            BorrowRequest(
                requestId = "req_006",
                borrowerId = "user_bob_02",
                ownerId = "user_emma_05",
                itemId = "item_010",
                startTime = 1739260800000L,
                dueTime = 1739347200000L,
                status = Constants.RequestStatus.DECLINED,
                message = "Need the ladder to clean gutters. Just for a few hours."
            )
        )

        requests.forEach { request ->
            requestsRef.child(request.requestId).setValue(request)
                .addOnFailureListener { e ->
                    Log.e("SeedData", "Failed to write ${request.requestId}: ${e.message}")
                }
        }
        Log.d("SeedData", "Seeded ${requests.size} requests.")
    }

    private fun seedMessages(database: FirebaseDatabase) {
        val messagesRef = database.getReference(Constants.DB.MESSAGES_REF)

        val messagesByRequest: Map<String, List<Message>> = mapOf(
            "req_001" to listOf(
                Message(
                    messageId = "msg_001_a",
                    senderId = "user_bob_02",
                    text = "Hi Alice! Thanks for accepting. When can I pick up the drill?",
                    messageType = Constants.MessageType.TEXT,
                    timestamp = 1739523600000L
                ),
                Message(
                    messageId = "msg_001_b",
                    senderId = "user_alice_01",
                    text = "Hey Bob! You can come by tonight after 7. I'll leave it by the door.",
                    messageType = Constants.MessageType.TEXT,
                    timestamp = 1739527200000L
                ),
                Message(
                    messageId = "msg_001_c",
                    senderId = "user_bob_02",
                    text = "Perfect, see you at 7! Thanks a lot.",
                    messageType = Constants.MessageType.TEXT,
                    timestamp = 1739530800000L
                )
            ),
            "req_002" to listOf(
                Message(
                    messageId = "msg_002_a",
                    senderId = "user_carol_03",
                    text = "Request accepted",
                    messageType = Constants.MessageType.ACTION,
                    timestamp = 1739437200000L
                ),
                Message(
                    messageId = "msg_002_b",
                    senderId = "user_dan_04",
                    text = "Great! I'll come by this afternoon. Should I bring anything?",
                    messageType = Constants.MessageType.TEXT,
                    timestamp = 1739440800000L
                ),
                Message(
                    messageId = "msg_002_c",
                    senderId = "user_carol_03",
                    text = "Nope, just come pick it up. I'll be home all day.",
                    messageType = Constants.MessageType.TEXT,
                    timestamp = 1739444400000L
                )
            ),
            "req_004" to listOf(
                Message(
                    messageId = "msg_004_a",
                    senderId = "user_dan_04",
                    text = "Request accepted",
                    messageType = Constants.MessageType.ACTION,
                    timestamp = 1739350800000L
                ),
                Message(
                    messageId = "msg_004_b",
                    senderId = "user_alice_01",
                    text = "Thanks Dan! The presentation went great. Returning it now.",
                    messageType = Constants.MessageType.TEXT,
                    timestamp = 1739426400000L
                ),
                Message(
                    messageId = "msg_004_c",
                    senderId = "user_alice_01",
                    text = "Item returned",
                    messageType = Constants.MessageType.ACTION,
                    timestamp = 1739430000000L
                )
            )
        )

        messagesByRequest.forEach { (requestId, messages) ->
            messages.forEach { message ->
                messagesRef.child(requestId).child(message.messageId).setValue(message)
                    .addOnFailureListener { e ->
                        Log.e("SeedData", "Failed to write message ${message.messageId}: ${e.message}")
                    }
            }
        }
        Log.d("SeedData", "Seeded messages for ${messagesByRequest.size} requests.")
    }

    private fun seedReviews(database: FirebaseDatabase) {
        val reviewsRef = database.getReference(Constants.DB.REVIEWS_REF)

        val reviews: List<Review> = listOf(
            Review(
                reviewId = "review_001",
                requestId = "req_004",
                reviewerId = "user_alice_01",
                revieweeId = "user_dan_04",
                rating = 5.0F,
                tags = listOf(
                    Constants.ReviewTags.FRIENDLY,
                    Constants.ReviewTags.ITEM_AS_DESCRIBED,
                    Constants.ReviewTags.GREAT_COMMUNICATOR
                )
            ),
            Review(
                reviewId = "review_002",
                requestId = "req_004",
                reviewerId = "user_dan_04",
                revieweeId = "user_alice_01",
                rating = 5.0F,
                tags = listOf(
                    Constants.ReviewTags.ON_TIME,
                    Constants.ReviewTags.FRIENDLY
                )
            )
        )

        reviews.forEach { review ->
            reviewsRef.child(review.reviewId).setValue(review)
                .addOnFailureListener { e ->
                    Log.e("SeedData", "Failed to write ${review.reviewId}: ${e.message}")
                }
        }
        Log.d("SeedData", "Seeded ${reviews.size} reviews.")
    }
}
