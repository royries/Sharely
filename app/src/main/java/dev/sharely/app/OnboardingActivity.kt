package dev.sharely.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import dev.sharely.app.databinding.ActivityOnboardingBinding
import dev.sharely.app.model.User
import dev.sharely.app.utilities.Constants
import dev.sharely.app.utilities.ImageLoader

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private var selectedImageUri: Uri? = null
    private var existingPhotoUrl: String = ""
    private var isEditMode: Boolean = false
    private var userLatitude: Double = 0.0
    private var userLongitude: Double = 0.0

    private val pickMedia = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            binding.onboardingIMGPhoto.setImageURI(uri)
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            fetchDeviceLocation()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        checkExistingUser()
        requestLocationPermission()
    }

    private fun requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            fetchDeviceLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun fetchDeviceLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                userLatitude = location.latitude
                userLongitude = location.longitude
            }
        }.addOnFailureListener {
            Log.w("OnboardingActivity", "Failed to get device location.", it)
        }
    }

    private fun initViews() {
        binding.onboardingBTNAddPhoto.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.onboardingSLIDERRadius.addOnChangeListener { _, value, _ ->
            binding.onboardingLBLRadiusValue.text = String.format("%.0f km", value)
        }
        binding.onboardingLBLRadiusValue.text = String.format("%.0f km", binding.onboardingSLIDERRadius.value)

        binding.onboardingBTNGetStarted.setOnClickListener {
            validateAndSave()
        }

        // Pre-fill name from Firebase Auth if available
        val authUser = FirebaseAuth.getInstance().currentUser
        if (authUser?.displayName?.isNotEmpty() == true) {
            binding.onboardingETName.setText(authUser.displayName)
        }
    }

    private fun checkExistingUser() {
        val uid: String = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance()
        val userRef = database.getReference(Constants.DB.USERS_REF).child(uid)

        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user: User? = snapshot.getValue(User::class.java)
                if (user != null) {
                    isEditMode = true
                    userLatitude = user.latitude
                    userLongitude = user.longitude
                    prefillForm(user)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("OnboardingActivity", "Failed to read user.", error.toException())
            }
        })
    }

    private fun prefillForm(user: User) {
        with(binding) {
            onboardingLBLTitle.text = getString(R.string.edit_profile)
            onboardingLBLSubtitle.text = ""
            onboardingBTNGetStarted.text = getString(R.string.update_profile)
            onboardingETName.setText(user.displayName)
            onboardingSLIDERRadius.value = user.searchRadius.toFloat().coerceIn(1f, 10f)
            onboardingLBLRadiusValue.text = String.format("%.0f km", user.searchRadius)
            existingPhotoUrl = user.profilePhotoUrl

            if (user.profilePhotoUrl.isNotEmpty()) {
                ImageLoader.getInstance().loadCircularImage(user.profilePhotoUrl, onboardingIMGPhoto)
            }
        }
    }

    private fun validateAndSave() {
        val name: String = binding.onboardingETName.text?.toString()?.trim() ?: ""

        if (name.isEmpty()) {
            Toast.makeText(this, getString(R.string.name_required), Toast.LENGTH_SHORT).show()
            return
        }

        binding.onboardingBTNGetStarted.isEnabled = false
        binding.onboardingBTNGetStarted.text = getString(R.string.uploading)

        if (selectedImageUri != null) {
            uploadPhotoAndSaveUser(name)
        } else {
            saveUserToDatabase(existingPhotoUrl, name)
        }
    }

    private fun uploadPhotoAndSaveUser(name: String) {
        val uri: Uri = selectedImageUri ?: return
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return
        val storageRef = FirebaseStorage.getInstance().reference
        val photoRef = storageRef.child("profile_photos/${currentUser.uid}")

        photoRef.putFile(uri).continueWithTask { task ->
            if (!task.isSuccessful) {
                task.exception?.let { throw it }
            }
            photoRef.downloadUrl
        }.addOnSuccessListener { downloadUri ->
            saveUserToDatabase(downloadUri.toString(), name)
        }.addOnFailureListener {
            Toast.makeText(this, getString(R.string.error_generic), Toast.LENGTH_SHORT).show()
            binding.onboardingBTNGetStarted.isEnabled = true
            binding.onboardingBTNGetStarted.text = getString(R.string.get_started)
        }
    }

    private fun saveUserToDatabase(photoUrl: String, name: String) {
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return
        val database = FirebaseDatabase.getInstance()
        val userRef = database.getReference(Constants.DB.USERS_REF).child(currentUser.uid)
        val searchRadius: Double = binding.onboardingSLIDERRadius.value.toDouble()

        val user = User(
            uid = currentUser.uid,
            displayName = name,
            profilePhotoUrl = photoUrl,
            email = currentUser.email ?: "",
            searchRadius = searchRadius,
            latitude = userLatitude,
            longitude = userLongitude
        )

        userRef.setValue(user)
            .addOnSuccessListener {
                Toast.makeText(this, getString(R.string.profile_saved), Toast.LENGTH_SHORT).show()
                if (isEditMode) {
                    finish()
                } else {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, getString(R.string.error_generic), Toast.LENGTH_SHORT).show()
                binding.onboardingBTNGetStarted.isEnabled = true
                binding.onboardingBTNGetStarted.text = getString(R.string.get_started)
            }
    }
}
