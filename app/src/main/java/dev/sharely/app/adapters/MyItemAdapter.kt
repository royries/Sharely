package dev.sharely.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.sharely.app.R
import dev.sharely.app.databinding.MyItemCardBinding
import dev.sharely.app.interfaces.MyItemCallback
import dev.sharely.app.model.Item
import dev.sharely.app.utilities.ImageLoader

class MyItemAdapter(
    var items: List<Item> = listOf()
) : RecyclerView.Adapter<MyItemAdapter.MyItemViewHolder>() {

    var myItemCallback: MyItemCallback? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyItemViewHolder {
        val binding = MyItemCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MyItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyItemViewHolder, position: Int) {
        with(holder) {
            with(getItem(position)) {
                binding.myItemLBLTitle.text = title
                binding.myItemLBLCategory.text = category

                val context = binding.root.context
                if (availability) {
                    binding.myItemLBLAvailability.text = context.getString(R.string.available)
                } else {
                    binding.myItemLBLAvailability.text = context.getString(R.string.unavailable)
                }

                if (photoUrl.isNotEmpty()) {
                    ImageLoader.getInstance().loadImage(photoUrl, binding.myItemIMGPhoto)
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun getItem(position: Int): Item = items[position]

    inner class MyItemViewHolder(val binding: MyItemCardBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            binding.myItemBTNEdit.setOnClickListener {
                myItemCallback?.editClicked(
                    getItem(absoluteAdapterPosition),
                    absoluteAdapterPosition
                )
            }
            binding.myItemBTNDelete.setOnClickListener {
                myItemCallback?.deleteClicked(
                    getItem(absoluteAdapterPosition),
                    absoluteAdapterPosition
                )
            }
        }
    }
}
