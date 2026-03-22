package dev.sharely.app.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import dev.sharely.app.R
import dev.sharely.app.databinding.RequestItemBinding
import dev.sharely.app.interfaces.RequestCallback
import dev.sharely.app.model.BorrowRequest
import dev.sharely.app.model.Item
import dev.sharely.app.model.User
import dev.sharely.app.utilities.Constants
import dev.sharely.app.utilities.ImageLoader
import dev.sharely.app.utilities.TimeFormatter

class RequestAdapter(
    var requests: List<BorrowRequest> = listOf()
) : RecyclerView.Adapter<RequestAdapter.RequestViewHolder>() {

    var requestCallback: RequestCallback? = null
    var currentUserId: String = ""
    var items: Map<String, Item> = mapOf()
    var users: Map<String, User> = mapOf()
    var ratedRequestIds: Set<String> = setOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val binding = RequestItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RequestViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        with(holder) {
            with(getItem(position)) {
                val item: Item? = items[itemId]
                binding.requestLBLTitle.text = item?.title ?: ""

                if (item != null && item.photoUrl.isNotEmpty()) {
                    ImageLoader.getInstance().loadImage(item.photoUrl, binding.requestIMGPhoto)
                }

                // Show the other user's name
                val otherUserId: String = if (borrowerId == currentUserId) ownerId else borrowerId
                val otherUser: User? = users[otherUserId]
                val prefix: String = if (borrowerId == currentUserId) "To: " else "From: "
                binding.requestLBLUserName.text = prefix + (otherUser?.displayName ?: "")

                // Date range
                val startDate: String = TimeFormatter.formatTimestamp(startTime)
                val dueDate: String = TimeFormatter.formatTimestamp(dueTime)
                binding.requestLBLDates.text = "$startDate — $dueDate"

                // Status badge
                val context = binding.root.context
                binding.requestLBLStatus.text = status
                when (status) {
                    Constants.RequestStatus.PENDING -> {
                        binding.requestLBLStatus.backgroundTintList =
                            ColorStateList.valueOf(ContextCompat.getColor(context, R.color.badge_pending))
                        binding.requestLBLStatus.setTextColor(
                            ContextCompat.getColor(context, R.color.text_on_primary)
                        )
                    }
                    Constants.RequestStatus.ACCEPTED, Constants.RequestStatus.ACTIVE -> {
                        binding.requestLBLStatus.backgroundTintList =
                            ColorStateList.valueOf(ContextCompat.getColor(context, R.color.badge_available))
                        binding.requestLBLStatus.setTextColor(
                            ContextCompat.getColor(context, R.color.text_on_primary)
                        )
                    }
                    Constants.RequestStatus.DECLINED -> {
                        binding.requestLBLStatus.backgroundTintList =
                            ColorStateList.valueOf(ContextCompat.getColor(context, R.color.badge_declined))
                        binding.requestLBLStatus.setTextColor(
                            ContextCompat.getColor(context, R.color.text_on_primary)
                        )
                    }
                    Constants.RequestStatus.RETURNED -> {
                        binding.requestLBLStatus.backgroundTintList =
                            ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_secondary))
                        binding.requestLBLStatus.setTextColor(
                            ContextCompat.getColor(context, R.color.text_on_primary)
                        )
                    }
                }

                // Show accept/decline only for owner on pending requests
                val isOwner: Boolean = ownerId == currentUserId
                val isPending: Boolean = status == Constants.RequestStatus.PENDING
                if (isOwner && isPending) {
                    binding.requestBTNAccept.visibility = View.VISIBLE
                    binding.requestBTNDecline.visibility = View.VISIBLE
                } else {
                    binding.requestBTNAccept.visibility = View.GONE
                    binding.requestBTNDecline.visibility = View.GONE
                }

                // Show rate button on RETURNED requests (if not already rated)
                val isReturned: Boolean = status == Constants.RequestStatus.RETURNED
                val alreadyRated: Boolean = ratedRequestIds.contains(requestId)
                if (isReturned && !alreadyRated) {
                    binding.requestBTNRate.visibility = View.VISIBLE
                } else {
                    binding.requestBTNRate.visibility = View.GONE
                }
            }
        }
    }

    override fun getItemCount(): Int = requests.size

    fun getItem(position: Int): BorrowRequest = requests[position]

    inner class RequestViewHolder(val binding: RequestItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                requestCallback?.requestClicked(
                    getItem(absoluteAdapterPosition),
                    absoluteAdapterPosition
                )
            }
            binding.requestBTNAccept.setOnClickListener {
                requestCallback?.acceptClicked(
                    getItem(absoluteAdapterPosition),
                    absoluteAdapterPosition
                )
            }
            binding.requestBTNDecline.setOnClickListener {
                requestCallback?.declineClicked(
                    getItem(absoluteAdapterPosition),
                    absoluteAdapterPosition
                )
            }
            binding.requestBTNRate.setOnClickListener {
                requestCallback?.rateClicked(
                    getItem(absoluteAdapterPosition),
                    absoluteAdapterPosition
                )
            }
        }
    }
}
