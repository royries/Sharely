package dev.sharely.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.sharely.app.databinding.MessageReceivedBinding
import dev.sharely.app.databinding.MessageSentBinding
import dev.sharely.app.model.Message
import dev.sharely.app.utilities.TimeFormatter

class MessageAdapter(
    var messages: List<Message> = listOf()
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var currentUserId: String = ""

    companion object {
        private const val VIEW_TYPE_SENT: Int = 0
        private const val VIEW_TYPE_RECEIVED: Int = 1
    }

    override fun getItemViewType(position: Int): Int {
        val message: Message = getItem(position)
        return if (message.senderId == currentUserId) VIEW_TYPE_SENT else VIEW_TYPE_RECEIVED
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_SENT) {
            val binding = MessageSentBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            SentViewHolder(binding)
        } else {
            val binding = MessageReceivedBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            ReceivedViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message: Message = getItem(position)
        when (holder) {
            is SentViewHolder -> {
                with(holder) {
                    with(message) {
                        binding.msgSentLBLText.text = text
                        binding.msgSentLBLTime.text = TimeFormatter.formatChatTime(timestamp)
                    }
                }
            }
            is ReceivedViewHolder -> {
                with(holder) {
                    with(message) {
                        binding.msgReceivedLBLText.text = text
                        binding.msgReceivedLBLTime.text = TimeFormatter.formatChatTime(timestamp)
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int = messages.size

    fun getItem(position: Int): Message = messages[position]

    inner class SentViewHolder(val binding: MessageSentBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ReceivedViewHolder(val binding: MessageReceivedBinding) :
        RecyclerView.ViewHolder(binding.root)
}
