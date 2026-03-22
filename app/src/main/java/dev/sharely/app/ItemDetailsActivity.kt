package dev.sharely.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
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
import dev.sharely.app.databinding.ActivityItemDetailsBinding
import dev.sharely.app.model.Item
import dev.sharely.app.model.User
import dev.sharely.app.utilities.Constants
import dev.sharely.app.utilities.ImageLoader

class ItemDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityItemDetailsBinding
    private var currentItem: Item? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityItemDetailsBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        loadItemFromFirebase()
    }

    private fun initViews() {
        binding.detailsBTNBack.setOnClickListener {
            finish()
        }

        binding.detailsBTNRequest.setOnClickListener {
            val item: Item = currentItem ?: return@setOnClickListener
            val intent = Intent(this, RequestConfirmationActivity::class.java)
            intent.putExtra(Constants.BundleKeys.ITEM_ID, item.itemId)
            startActivity(intent)
        }
    }

    private fun loadItemFromFirebase() {
        val itemId: String = intent.getStringExtra(Constants.BundleKeys.ITEM_ID) ?: return

        val database = FirebaseDatabase.getInstance()
        val itemRef = database.getReference(Constants.DB.ITEMS_REF).child(itemId)

        itemRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val item: Item? = snapshot.getValue(Item::class.java)
                if (item != null) {
                    currentItem = item
                    displayItem(item)
                    loadOwnerInfo(item.ownerId)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("ItemDetailsActivity", "Failed to read item.", error.toException())
            }
        })
    }

    private fun displayItem(item: Item) {
        with(binding) {
            detailsLBLTitle.text = item.title
            detailsLBLDescription.text = item.description

            if (item.photoUrl.isNotEmpty()) {
                ImageLoader.getInstance().loadImage(item.photoUrl, detailsIMGPhoto)
            }

            if (item.availability) {
                detailsLBLAvailability.text = getString(R.string.available_now)
                detailsLBLAvailability.visibility = View.VISIBLE
            } else {
                detailsLBLAvailability.visibility = View.GONE
            }

            if (item.pickupNotes.isNotEmpty()) {
                detailsLBLPickupLabel.visibility = View.VISIBLE
                detailsLBLPickupNotes.visibility = View.VISIBLE
                detailsLBLPickupNotes.text = item.pickupNotes
            }

            // Hide request button if this is the current user's own item
            val currentUserId: String = FirebaseAuth.getInstance().currentUser?.uid ?: ""
            if (item.ownerId == currentUserId) {
                detailsBTNRequest.visibility = View.GONE
            }
        }
    }

    private fun loadOwnerInfo(ownerId: String) {
        val database = FirebaseDatabase.getInstance()
        val userRef = database.getReference(Constants.DB.USERS_REF).child(ownerId)

        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user: User? = snapshot.getValue(User::class.java)
                if (user != null) {
                    displayOwnerInfo(user)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("ItemDetailsActivity", "Failed to read owner.", error.toException())
            }
        })
    }

    private fun displayOwnerInfo(user: User) {
        with(binding) {
            detailsLBLOwnerName.text = user.displayName

            val ratingText: String = String.format(
                "%.1f - %d lends",
                user.reliabilityRating,
                user.successfulLends
            )
            detailsLBLOwnerRating.text = ratingText

            if (user.profilePhotoUrl.isNotEmpty()) {
                ImageLoader.getInstance().loadImage(user.profilePhotoUrl, detailsIMGOwnerAvatar)
            }
        }
    }
}
