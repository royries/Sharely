package dev.sharely.app

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import dev.sharely.app.adapters.MessageAdapter
import dev.sharely.app.databinding.ActivityChatBinding
import dev.sharely.app.model.BorrowRequest
import dev.sharely.app.model.Item
import dev.sharely.app.model.Message
import dev.sharely.app.model.User
import dev.sharely.app.utilities.Constants
import dev.sharely.app.utilities.ImageLoader
import dev.sharely.app.utilities.TimeFormatter

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private var messageAdapter: MessageAdapter = MessageAdapter()
    private var currentUserId: String = ""
    private var requestId: String = ""
    private var currentRequest: BorrowRequest? = null
    private var quickActionsVisible: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        requestId = intent.getStringExtra(Constants.BundleKeys.REQUEST_ID) ?: ""

        if (requestId.isEmpty()) {
            finish()
            return
        }

        initViews()
        loadRequestData()
        loadMessages()
    }

    private fun initViews() {
        // RecyclerView
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        binding.chatRVMessages.layoutManager = layoutManager
        messageAdapter.currentUserId = currentUserId
        binding.chatRVMessages.adapter = messageAdapter

        // Back button
        binding.chatBTNBack.setOnClickListener {
            finish()
        }

        // Send button
        binding.chatBTNSend.setOnClickListener {
            sendMessage()
        }

        // Quick toggle button
        binding.chatBTNQuickToggle.setOnClickListener {
            quickActionsVisible = !quickActionsVisible
            binding.chatFRAMEQuickActions.visibility =
                if (quickActionsVisible) View.VISIBLE else View.GONE
        }

        // Quick action: I'm on my way
        binding.chatBTNOnMyWay.setOnClickListener {
            sendQuickAction(getString(R.string.im_on_my_way))
        }

        // Quick action: Item returned
        binding.chatBTNItemReturned.setOnClickListener {
            markItemReturned()
        }

        // Rate button
        binding.chatBTNRate.setOnClickListener {
            openRating()
        }
    }

    private fun loadRequestData() {
        val database = FirebaseDatabase.getInstance()

        // Load request
        database.getReference(Constants.DB.REQUESTS_REF)
            .child(requestId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val request: BorrowRequest? = snapshot.getValue(BorrowRequest::class.java)
                    if (request == null) return
                    currentRequest = request
                    loadItemInfo(request.itemId)
                    loadOtherUser(request)
                    updateStatusBadge(request.status)
                    updateQuickActionsVisibility(request.status)

                    // Show return date
                    val returnDate: String = TimeFormatter.formatTimestampWithTime(request.dueTime)
                    binding.chatLBLReturnDate.text = getString(R.string.return_by_format, returnDate)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("ChatActivity", "Failed to read request.", error.toException())
                }
            })
    }

    private fun loadItemInfo(itemId: String) {
        val database = FirebaseDatabase.getInstance()

        database.getReference(Constants.DB.ITEMS_REF)
            .child(itemId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val item: Item? = snapshot.getValue(Item::class.java)
                    if (item == null) return

                    binding.chatLBLItemTitle.text = item.title
                    if (item.photoUrl.isNotEmpty()) {
                        ImageLoader.getInstance().loadImage(item.photoUrl, binding.chatIMGItemPhoto)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("ChatActivity", "Failed to read item.", error.toException())
                }
            })
    }

    private fun loadOtherUser(request: BorrowRequest) {
        val otherUserId: String =
            if (request.borrowerId == currentUserId) request.ownerId else request.borrowerId

        val database = FirebaseDatabase.getInstance()
        database.getReference(Constants.DB.USERS_REF)
            .child(otherUserId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val user: User? = snapshot.getValue(User::class.java)
                    if (user == null) return

                    binding.chatLBLUserName.text = user.displayName
                    if (user.profilePhotoUrl.isNotEmpty()) {
                        ImageLoader.getInstance()
                            .loadCircularImage(user.profilePhotoUrl, binding.chatIMGAvatar)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("ChatActivity", "Failed to read user.", error.toException())
                }
            })
    }

    private fun updateStatusBadge(status: String) {
        binding.chatLBLStatusBadge.text = status
        when (status) {
            Constants.RequestStatus.PENDING -> {
                binding.chatLBLStatusBadge.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.badge_pending))
            }
            Constants.RequestStatus.ACCEPTED, Constants.RequestStatus.ACTIVE -> {
                binding.chatLBLStatusBadge.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.badge_available))
            }
            Constants.RequestStatus.DECLINED -> {
                binding.chatLBLStatusBadge.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.badge_declined))
            }
            Constants.RequestStatus.RETURNED -> {
                binding.chatLBLStatusBadge.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.text_secondary))
            }
        }
    }

    private fun updateQuickActionsVisibility(status: String) {
        // Only show quick action toggle when request is accepted/active (not returned/declined/pending)
        val canUseQuickActions: Boolean =
            status == Constants.RequestStatus.ACCEPTED || status == Constants.RequestStatus.ACTIVE
        binding.chatBTNQuickToggle.visibility =
            if (canUseQuickActions) View.VISIBLE else View.INVISIBLE
        if (!canUseQuickActions) {
            binding.chatFRAMEQuickActions.visibility = View.GONE
            quickActionsVisible = false
        }

        // Show rate button when request is returned
        val isReturned: Boolean = status == Constants.RequestStatus.RETURNED
        binding.chatBTNRate.visibility = if (isReturned) View.VISIBLE else View.GONE
    }

    private fun loadMessages() {
        val database = FirebaseDatabase.getInstance()

        database.getReference(Constants.DB.MESSAGES_REF)
            .child(requestId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val messageList: MutableList<Message> = mutableListOf()
                    for (child in snapshot.children) {
                        val message: Message? = child.getValue(Message::class.java)
                        if (message != null) {
                            messageList.add(message)
                        }
                    }
                    // Sort by timestamp
                    messageList.sortBy { it.timestamp }
                    messageAdapter.messages = messageList
                    messageAdapter.notifyDataSetChanged()

                    // Auto-scroll to bottom
                    if (messageList.isNotEmpty()) {
                        binding.chatRVMessages.scrollToPosition(messageAdapter.itemCount - 1)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("ChatActivity", "Failed to read messages.", error.toException())
                }
            })
    }

    private fun sendMessage() {
        val text: String = binding.chatETMessage.text?.toString()?.trim() ?: ""
        if (text.isEmpty()) return

        val database = FirebaseDatabase.getInstance()
        val messagesRef = database.getReference(Constants.DB.MESSAGES_REF).child(requestId)
        val newMessageRef = messagesRef.push()

        val message = HashMap<String, Any>()
        message["messageId"] = newMessageRef.key ?: ""
        message["senderId"] = currentUserId
        message["text"] = text
        message["messageType"] = Constants.MessageType.TEXT
        message["timestamp"] = ServerValue.TIMESTAMP

        newMessageRef.setValue(message)
        binding.chatETMessage.text?.clear()
    }

    private fun sendQuickAction(actionText: String) {
        val database = FirebaseDatabase.getInstance()
        val messagesRef = database.getReference(Constants.DB.MESSAGES_REF).child(requestId)
        val newMessageRef = messagesRef.push()

        val message = HashMap<String, Any>()
        message["messageId"] = newMessageRef.key ?: ""
        message["senderId"] = currentUserId
        message["text"] = actionText
        message["messageType"] = Constants.MessageType.ACTION
        message["timestamp"] = ServerValue.TIMESTAMP

        newMessageRef.setValue(message)

        // Hide quick actions after sending
        quickActionsVisible = false
        binding.chatFRAMEQuickActions.visibility = View.GONE
    }

    private fun markItemReturned() {
        val request: BorrowRequest = currentRequest ?: return
        val database = FirebaseDatabase.getInstance()

        // Update request status to RETURNED
        database.getReference(Constants.DB.REQUESTS_REF)
            .child(requestId)
            .child("status")
            .setValue(Constants.RequestStatus.RETURNED)
            .addOnSuccessListener {
                // Set item availability back to true
                database.getReference(Constants.DB.ITEMS_REF)
                    .child(request.itemId)
                    .child("availability")
                    .setValue(true)

                // Send action message
                sendQuickAction(getString(R.string.item_returned))

                Toast.makeText(this, getString(R.string.item_returned_success), Toast.LENGTH_SHORT)
                    .show()
            }
    }

    private fun openRating() {
        val request: BorrowRequest = currentRequest ?: return
        val otherUserId: String =
            if (request.borrowerId == currentUserId) request.ownerId else request.borrowerId

        val intent = Intent(this, RatingActivity::class.java)
        intent.putExtra(Constants.BundleKeys.REQUEST_ID, requestId)
        intent.putExtra(Constants.BundleKeys.USER_ID, otherUserId)
        startActivity(intent)
    }
}
