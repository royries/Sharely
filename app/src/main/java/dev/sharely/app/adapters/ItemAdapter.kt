package dev.sharely.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.sharely.app.databinding.ItemCardBinding
import dev.sharely.app.interfaces.ItemCallback
import dev.sharely.app.model.Item
import dev.sharely.app.utilities.ImageLoader
import dev.sharely.app.utilities.LocationHelper

class ItemAdapter(
    var items: List<Item> = listOf()
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    var itemCallback: ItemCallback? = null
    var userLatitude: Double = 0.0
    var userLongitude: Double = 0.0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        with(holder) {
            with(getItem(position)) {
                binding.itemLBLTitle.text = title
                binding.itemLBLDescription.text = description

                if (photoUrl.isNotEmpty()) {
                    ImageLoader.getInstance().loadImage(photoUrl, binding.itemIMGPhoto)
                }

                val distance: Double = LocationHelper.distanceKm(
                    userLatitude, userLongitude, latitude, longitude
                )
                binding.itemLBLDistance.text = LocationHelper.formatDistance(distance)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun getItem(position: Int): Item = items[position]

    inner class ItemViewHolder(val binding: ItemCardBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                itemCallback?.itemClicked(
                    getItem(absoluteAdapterPosition),
                    absoluteAdapterPosition
                )
            }
            binding.itemBTNRequest.setOnClickListener {
                itemCallback?.requestClicked(
                    getItem(absoluteAdapterPosition),
                    absoluteAdapterPosition
                )
            }
        }
    }
}
