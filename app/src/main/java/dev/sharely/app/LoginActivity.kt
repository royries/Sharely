package dev.sharely.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dev.sharely.app.databinding.ActivityLoginBinding
import dev.sharely.app.utilities.Constants

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private val signInLauncher = registerForActivityResult(
        FirebaseAuthUIActivityResultContract(),
    ) { res ->
        this.onSignInResult(res)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.loginBTNSignIn.setOnClickListener {
            signIn()
        }
    }

    private fun signIn() {
        val providers = arrayListOf(
            AuthUI.IdpConfig.EmailBuilder().build(),
            AuthUI.IdpConfig.GoogleBuilder().build(),
        )

        val signInIntent = AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)
            .setTheme(R.style.Theme_Sharely)
            .build()
        signInLauncher.launch(signInIntent)
    }

    private fun onSignInResult(result: FirebaseAuthUIAuthenticationResult) {
        val response = result.idpResponse
        if (result.resultCode == RESULT_OK) {
            val user = FirebaseAuth.getInstance().currentUser
            Log.d("LoginActivity", "Sign-in OK, user: ${user?.uid}")
            if (user != null) {
                checkUserExists(user.uid)
            }
        } else {
            Log.e("LoginActivity", "Sign-in failed. Code: ${result.resultCode}, Error: ${response?.error?.errorCode}, Message: ${response?.error?.message}", response?.error)
            Toast.makeText(this, getString(R.string.login_failed), Toast.LENGTH_LONG).show()
        }
    }

    private fun checkUserExists(uid: String) {
        val database = FirebaseDatabase.getInstance()
        val userRef = database.getReference(Constants.DB.USERS_REF).child(uid)

        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                } else {
                    startActivity(Intent(this@LoginActivity, OnboardingActivity::class.java))
                }
                finish()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("LoginActivity", "Failed to check user.", error.toException())
                startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                finish()
            }
        })
    }
}
