package dev.sharely.app

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.chip.Chip
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import dev.sharely.app.databinding.ActivityAddEditItemBinding
import dev.sharely.app.model.Item
import dev.sharely.app.utilities.Constants

class AddEditItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditItemBinding
    private var selectedImageUri: Uri? = null
    private var editingItemId: String? = null
    private var existingPhotoUrl: String = ""
    private var userLatitude: Double = 0.0
    private var userLongitude: Double = 0.0

    private val categories: List<String> = listOf(
        Constants.Categories.TOOLS,
        Constants.Categories.CAMPING,
        Constants.Categories.GARDEN,
        Constants.Categories.KITCHEN,
        Constants.Categories.ELECTRONICS
    )

    private val pickMedia = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            binding.addEditIMGPhoto.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditItemBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupCategoryChips()
        checkIfEditing()
        loadUserLocation()
    }

    private fun initViews() {
        binding.addEditBTNBack.setOnClickListener {
            finish()
        }

        binding.addEditBTNAddPhoto.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.addEditBTNPost.setOnClickListener {
            validateAndSave()
        }
    }

    private fun setupCategoryChips() {
        categories.forEach { category ->
            val chip = Chip(this)
            chip.text = category
            chip.isCheckable = true
            binding.addEditCGCategory.addView(chip)
        }
    }

    private fun loadUserLocation() {
        val uid: String = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance()
        val userRef = database.getReference(Constants.DB.USERS_REF).child(uid)

        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.getValue(dev.sharely.app.model.User::class.java)
                if (user != null) {
                    userLatitude = user.latitude
                    userLongitude = user.longitude
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("AddEditItemActivity", "Failed to read user location.", error.toException())
            }
        })
    }

    private fun checkIfEditing() {
        editingItemId = intent.getStringExtra(Constants.BundleKeys.ITEM_ID)
        if (editingItemId != null) {
            binding.addEditLBLTitle.text = getString(R.string.edit_item)
            binding.addEditBTNPost.text = getString(R.string.update_item)
            loadExistingItem(editingItemId!!)
        }
    }

    private fun loadExistingItem(itemId: String) {
        val database = FirebaseDatabase.getInstance()
        val itemRef = database.getReference(Constants.DB.ITEMS_REF).child(itemId)

        itemRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val item: Item? = snapshot.getValue(Item::class.java)
                if (item != null) {
                    prefillForm(item)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("AddEditItemActivity", "Failed to read item.", error.toException())
            }
        })
    }

    private fun prefillForm(item: Item) {
        with(binding) {
            addEditETTitle.setText(item.title)
            addEditETDescription.setText(item.description)
            addEditETPickupNotes.setText(item.pickupNotes)
            addEditSWAvailability.isChecked = item.availability
            existingPhotoUrl = item.photoUrl

            if (item.photoUrl.isNotEmpty()) {
                dev.sharely.app.utilities.ImageLoader.getInstance()
                    .loadImage(item.photoUrl, addEditIMGPhoto)
            }

            // Select matching category chip
            for (i in 0 until addEditCGCategory.childCount) {
                val chip: Chip = addEditCGCategory.getChildAt(i) as Chip
                if (chip.text.toString() == item.category) {
                    chip.isChecked = true
                    break
                }
            }
        }
    }

    private fun validateAndSave() {
        val title: String = binding.addEditETTitle.text?.toString()?.trim() ?: ""
        val description: String = binding.addEditETDescription.text?.toString()?.trim() ?: ""
        val pickupNotes: String = binding.addEditETPickupNotes.text?.toString()?.trim() ?: ""
        val availability: Boolean = binding.addEditSWAvailability.isChecked

        if (title.isEmpty()) {
            Toast.makeText(this, getString(R.string.title_required), Toast.LENGTH_SHORT).show()
            return
        }

        val selectedChipId: Int = binding.addEditCGCategory.checkedChipId
        if (selectedChipId == -1) {
            Toast.makeText(this, getString(R.string.category_required), Toast.LENGTH_SHORT).show()
            return
        }
        val selectedChip: Chip = binding.addEditCGCategory.findViewById(selectedChipId)
        val category: String = selectedChip.text.toString()

        if (selectedImageUri == null && existingPhotoUrl.isEmpty()) {
            Toast.makeText(this, getString(R.string.photo_required), Toast.LENGTH_SHORT).show()
            return
        }

        binding.addEditBTNPost.isEnabled = false
        binding.addEditBTNPost.text = getString(R.string.uploading)

        if (selectedImageUri != null) {
            uploadPhotoAndSaveItem(title, category, description, pickupNotes, availability)
        } else {
            saveItemToDatabase(existingPhotoUrl, title, category, description, pickupNotes, availability)
        }
    }

    private fun uploadPhotoAndSaveItem(
        title: String,
        category: String,
        description: String,
        pickupNotes: String,
        availability: Boolean
    ) {
        val uri: Uri = selectedImageUri ?: return
        val storageRef = FirebaseStorage.getInstance().reference
        val photoRef = storageRef.child(
            "${Constants.Storage.ITEM_PHOTOS}/${System.currentTimeMillis()}_${FirebaseAuth.getInstance().currentUser?.uid}"
        )

        photoRef.putFile(uri).continueWithTask { task ->
            if (!task.isSuccessful) {
                task.exception?.let { throw it }
            }
            photoRef.downloadUrl
        }.addOnSuccessListener { downloadUri ->
            saveItemToDatabase(downloadUri.toString(), title, category, description, pickupNotes, availability)
        }.addOnFailureListener {
            Toast.makeText(this, getString(R.string.error_generic), Toast.LENGTH_SHORT).show()
            binding.addEditBTNPost.isEnabled = true
            binding.addEditBTNPost.text = getString(R.string.post_to_neighborhood)
        }
    }

    private fun saveItemToDatabase(
        photoUrl: String,
        title: String,
        category: String,
        description: String,
        pickupNotes: String,
        availability: Boolean
    ) {
        val database = FirebaseDatabase.getInstance()
        val itemsRef = database.getReference(Constants.DB.ITEMS_REF)
        val currentUser = FirebaseAuth.getInstance().currentUser

        val itemId: String = editingItemId ?: itemsRef.push().key ?: return
        val ownerId: String = currentUser?.uid ?: return

        val item = Item(
            itemId = itemId,
            ownerId = ownerId,
            title = title,
            category = category,
            description = description,
            photoUrl = photoUrl,
            availability = availability,
            pickupNotes = pickupNotes,
            latitude = userLatitude,
            longitude = userLongitude
        )

        itemsRef.child(itemId).setValue(item)
            .addOnSuccessListener {
                val message: String = if (editingItemId != null) {
                    getString(R.string.item_updated)
                } else {
                    getString(R.string.item_posted)
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, getString(R.string.error_generic), Toast.LENGTH_SHORT).show()
                binding.addEditBTNPost.isEnabled = true
                binding.addEditBTNPost.text = getString(R.string.post_to_neighborhood)
            }
    }
}
