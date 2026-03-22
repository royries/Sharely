package dev.sharely.app.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.firebase.ui.auth.AuthUI
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dev.sharely.app.LoginActivity
import dev.sharely.app.OnboardingActivity
import dev.sharely.app.databinding.FragmentProfileBinding
import dev.sharely.app.model.User
import dev.sharely.app.utilities.Constants
import dev.sharely.app.utilities.ImageLoader

class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        loadUserProfile()
    }

    override fun onResume() {
        super.onResume()
        loadUserProfile()
    }

    private fun initViews() {
        binding.profileBTNEdit.setOnClickListener {
            val intent = Intent(requireContext(), OnboardingActivity::class.java)
            startActivity(intent)
        }

        binding.profileBTNSignOut.setOnClickListener {
            AuthUI.getInstance()
                .signOut(requireContext())
                .addOnCompleteListener {
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()
                }
        }
    }

    private fun loadUserProfile() {
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return
        val database = FirebaseDatabase.getInstance()
        val userRef = database.getReference(Constants.DB.USERS_REF).child(currentUser.uid)

        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user: User? = snapshot.getValue(User::class.java)
                if (user != null) {
                    displayUserProfile(user)
                } else {
                    displayAuthInfo(currentUser)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("ProfileFragment", "Failed to read user.", error.toException())
            }
        })
    }

    private fun displayUserProfile(user: User) {
        with(binding) {
            profileLBLName.text = user.displayName
            profileLBLEmail.text = user.email

            val ratingText: String = String.format("%.1f", user.reliabilityRating)
            profileLBLRatingValue.text = ratingText
            profileLBLLendsValue.text = user.successfulLends.toString()

            if (user.profilePhotoUrl.isNotEmpty()) {
                ImageLoader.getInstance().loadCircularImage(user.profilePhotoUrl, profileIMGPhoto)
            }
        }
    }

    private fun displayAuthInfo(currentUser: com.google.firebase.auth.FirebaseUser) {
        with(binding) {
            profileLBLName.text = currentUser.displayName ?: ""
            profileLBLEmail.text = currentUser.email ?: ""
            profileLBLRatingValue.text = "0.0"
            profileLBLLendsValue.text = "0"
        }
    }
}
