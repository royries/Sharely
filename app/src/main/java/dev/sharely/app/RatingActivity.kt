package dev.sharely.app

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dev.sharely.app.databinding.ActivityRatingBinding
import dev.sharely.app.model.User
import dev.sharely.app.utilities.Constants
import dev.sharely.app.utilities.ImageLoader

class RatingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRatingBinding
    private var requestId: String = ""
    private var revieweeId: String = ""
    private var currentUserId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRatingBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        requestId = intent.getStringExtra(Constants.BundleKeys.REQUEST_ID) ?: ""
        revieweeId = intent.getStringExtra(Constants.BundleKeys.USER_ID) ?: ""

        if (requestId.isEmpty() || revieweeId.isEmpty()) {
            finish()
            return
        }

        initViews()
        loadRevieweeInfo()
    }

    private fun initViews() {
        binding.ratingBTNBack.setOnClickListener {
            finish()
        }

        binding.ratingBTNSubmit.setOnClickListener {
            submitReview()
        }
    }

    private fun loadRevieweeInfo() {
        val database = FirebaseDatabase.getInstance()

        database.getReference(Constants.DB.USERS_REF)
            .child(revieweeId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val user: User? = snapshot.getValue(User::class.java)
                    if (user == null) return

                    binding.ratingLBLUserName.text = user.displayName
                    if (user.profilePhotoUrl.isNotEmpty()) {
                        ImageLoader.getInstance()
                            .loadCircularImage(user.profilePhotoUrl, binding.ratingIMGAvatar)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("RatingActivity", "Failed to read user.", error.toException())
                }
            })
    }

    private fun submitReview() {
        val rating: Float = binding.ratingRBStars.rating
        if (rating == 0.0F) {
            Toast.makeText(this, getString(R.string.please_select_rating), Toast.LENGTH_SHORT)
                .show()
            return
        }

        // Collect selected tags
        val tags: MutableList<String> = mutableListOf()
        if (binding.ratingCHIPOnTime.isChecked) {
            tags.add(Constants.ReviewTags.ON_TIME)
        }
        if (binding.ratingCHIPFriendly.isChecked) {
            tags.add(Constants.ReviewTags.FRIENDLY)
        }
        if (binding.ratingCHIPItemAsDescribed.isChecked) {
            tags.add(Constants.ReviewTags.ITEM_AS_DESCRIBED)
        }
        if (binding.ratingCHIPGreatCommunicator.isChecked) {
            tags.add(Constants.ReviewTags.GREAT_COMMUNICATOR)
        }

        val database = FirebaseDatabase.getInstance()
        val reviewsRef = database.getReference(Constants.DB.REVIEWS_REF)
        val newReviewRef = reviewsRef.push()

        val review = HashMap<String, Any>()
        review["reviewId"] = newReviewRef.key ?: ""
        review["requestId"] = requestId
        review["reviewerId"] = currentUserId
        review["revieweeId"] = revieweeId
        review["rating"] = rating
        review["tags"] = tags

        newReviewRef.setValue(review)
            .addOnSuccessListener {
                updateUserRating(rating)
            }
            .addOnFailureListener {
                Toast.makeText(this, getString(R.string.error_generic), Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateUserRating(newRating: Float) {
        val database = FirebaseDatabase.getInstance()
        val userRef = database.getReference(Constants.DB.USERS_REF).child(revieweeId)

        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user: User? = snapshot.getValue(User::class.java)
                if (user == null) return

                val currentRating: Float = user.reliabilityRating
                val currentLends: Int = user.successfulLends

                // Calculate new average rating
                val newAverage: Float = if (currentLends == 0) {
                    newRating
                } else {
                    ((currentRating * currentLends) + newRating) / (currentLends + 1)
                }
                val newLends: Int = currentLends + 1

                val updates = HashMap<String, Any>()
                updates["reliabilityRating"] = newAverage
                updates["successfulLends"] = newLends

                userRef.updateChildren(updates)
                    .addOnSuccessListener {
                        Toast.makeText(
                            this@RatingActivity,
                            getString(R.string.review_submitted),
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("RatingActivity", "Failed to read user for rating update.", error.toException())
            }
        })
    }
}
