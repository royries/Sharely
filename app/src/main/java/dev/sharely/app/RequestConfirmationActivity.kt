package dev.sharely.app

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dev.sharely.app.databinding.ActivityRequestConfirmationBinding
import dev.sharely.app.model.BorrowRequest
import dev.sharely.app.model.Item
import dev.sharely.app.utilities.Constants
import dev.sharely.app.utilities.ImageLoader
import dev.sharely.app.utilities.TimeFormatter

class RequestConfirmationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRequestConfirmationBinding
    private var currentItem: Item? = null
    private var pickupDate: Long = 0L
    private var returnDate: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRequestConfirmationBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        loadItem()
    }

    private fun initViews() {
        binding.confirmBTNBack.setOnClickListener {
            finish()
        }

        binding.confirmBTNPickupDate.setOnClickListener {
            showDatePicker(getString(R.string.select_pickup_date)) { selectedDate ->
                pickupDate = selectedDate
                binding.confirmBTNPickupDate.text = TimeFormatter.formatTimestamp(selectedDate)
            }
        }

        binding.confirmBTNReturnDate.setOnClickListener {
            showDatePicker(getString(R.string.select_return_date)) { selectedDate ->
                returnDate = selectedDate
                binding.confirmBTNReturnDate.text = TimeFormatter.formatTimestamp(selectedDate)
            }
        }

        binding.confirmBTNSend.setOnClickListener {
            validateAndSendRequest()
        }
    }

    private fun showDatePicker(title: String, onDateSelected: (Long) -> Unit) {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(title)
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            onDateSelected(selection)
        }

        datePicker.show(supportFragmentManager, "DATE_PICKER")
    }

    private fun loadItem() {
        val itemId: String = intent.getStringExtra(Constants.BundleKeys.ITEM_ID) ?: return

        val database = FirebaseDatabase.getInstance()
        val itemRef = database.getReference(Constants.DB.ITEMS_REF).child(itemId)

        itemRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val item: Item? = snapshot.getValue(Item::class.java)
                if (item != null) {
                    currentItem = item
                    displayItemSummary(item)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("RequestConfirmation", "Failed to read item.", error.toException())
            }
        })
    }

    private fun displayItemSummary(item: Item) {
        binding.confirmLBLItemTitle.text = item.title
        if (item.photoUrl.isNotEmpty()) {
            ImageLoader.getInstance().loadImage(item.photoUrl, binding.confirmIMGPhoto)
        }
    }

    private fun validateAndSendRequest() {
        if (pickupDate == 0L || returnDate == 0L) {
            Toast.makeText(this, getString(R.string.please_select_dates), Toast.LENGTH_SHORT).show()
            return
        }

        val item: Item = currentItem ?: return
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return
        val message: String = binding.confirmETMessage.text?.toString()?.trim() ?: ""

        binding.confirmBTNSend.isEnabled = false
        binding.confirmBTNSend.text = getString(R.string.uploading)

        val database = FirebaseDatabase.getInstance()
        val requestsRef = database.getReference(Constants.DB.REQUESTS_REF)
        val requestId: String = requestsRef.push().key ?: return

        val borrowRequest = BorrowRequest(
            requestId = requestId,
            borrowerId = currentUser.uid,
            ownerId = item.ownerId,
            itemId = item.itemId,
            startTime = pickupDate,
            dueTime = returnDate,
            status = Constants.RequestStatus.PENDING,
            message = message
        )

        requestsRef.child(requestId).setValue(borrowRequest)
            .addOnSuccessListener {
                Toast.makeText(this, getString(R.string.request_sent), Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, getString(R.string.error_generic), Toast.LENGTH_SHORT).show()
                binding.confirmBTNSend.isEnabled = true
                binding.confirmBTNSend.text = getString(R.string.send_request)
            }
    }
}
