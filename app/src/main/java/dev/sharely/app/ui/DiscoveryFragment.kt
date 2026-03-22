package dev.sharely.app.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.Intent
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dev.sharely.app.ItemDetailsActivity
import dev.sharely.app.R
import dev.sharely.app.adapters.ItemAdapter
import dev.sharely.app.databinding.FragmentDiscoveryBinding
import dev.sharely.app.interfaces.ItemCallback
import dev.sharely.app.model.Item
import dev.sharely.app.model.User
import dev.sharely.app.utilities.Constants
import dev.sharely.app.utilities.LocationHelper

class DiscoveryFragment : Fragment() {

    private lateinit var binding: FragmentDiscoveryBinding
    private var itemAdapter: ItemAdapter = ItemAdapter()
    private var allItems: List<Item> = listOf()
    private var selectedCategory: String = Constants.Categories.ALL
    private var searchQuery: String = ""
    private var userLatitude: Double = 0.0
    private var userLongitude: Double = 0.0
    private var userSearchRadius: Double = 0.0

    private val categories: List<String> = listOf(
        Constants.Categories.ALL,
        Constants.Categories.TOOLS,
        Constants.Categories.CAMPING,
        Constants.Categories.GARDEN,
        Constants.Categories.KITCHEN,
        Constants.Categories.ELECTRONICS
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDiscoveryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        setupCategoryChips()
        setupSearch()
        loadUserLocation()
        loadItemsFromFirebase()
    }

    private fun initViews() {
        val user = FirebaseAuth.getInstance().currentUser
        val displayName: String = user?.displayName ?: ""
        binding.discoveryLBLGreeting.text = getString(R.string.greeting_format, displayName)

        binding.discoveryRVItems.layoutManager = LinearLayoutManager(requireContext())
        itemAdapter.itemCallback = object : ItemCallback {
            override fun itemClicked(item: Item, position: Int) {
                val intent = Intent(requireContext(), ItemDetailsActivity::class.java)
                intent.putExtra(Constants.BundleKeys.ITEM_ID, item.itemId)
                startActivity(intent)
            }

            override fun requestClicked(item: Item, position: Int) {
                val intent = Intent(requireContext(), ItemDetailsActivity::class.java)
                intent.putExtra(Constants.BundleKeys.ITEM_ID, item.itemId)
                startActivity(intent)
            }
        }
        binding.discoveryRVItems.adapter = itemAdapter

        binding.discoverySRLRefresh.setColorSchemeResources(R.color.primary)
        binding.discoverySRLRefresh.setOnRefreshListener {
            loadItemsFromFirebase()
        }
    }

    private fun setupCategoryChips() {
        categories.forEach { category ->
            val chip = Chip(requireContext())
            chip.text = category
            chip.isCheckable = true
            chip.isChecked = category == Constants.Categories.ALL
            binding.discoveryCGCategories.addView(chip)
        }

        binding.discoveryCGCategories.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chip: Chip = group.findViewById(checkedIds[0])
                selectedCategory = chip.text.toString()
                filterAndDisplayItems()
            }
        }
    }

    private fun setupSearch() {
        binding.discoveryETSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s?.toString() ?: ""
                filterAndDisplayItems()
            }
        })
    }

    private fun loadItemsFromFirebase() {
        val database = FirebaseDatabase.getInstance()
        val itemsRef = database.getReference(Constants.DB.ITEMS_REF)

        itemsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items: MutableList<Item> = mutableListOf()
                for (child in snapshot.children) {
                    val item: Item? = child.getValue(Item::class.java)
                    if (item != null && item.availability) {
                        items.add(item)
                    }
                }
                allItems = items
                filterAndDisplayItems()
                binding.discoverySRLRefresh.isRefreshing = false
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("DiscoveryFragment", "Failed to read items.", error.toException())
                binding.discoverySRLRefresh.isRefreshing = false
            }
        })
    }

    private fun loadUserLocation() {
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return
        val database = FirebaseDatabase.getInstance()

        database.getReference(Constants.DB.USERS_REF)
            .child(currentUser.uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val user: User? = snapshot.getValue(User::class.java)
                    if (user != null) {
                        userLatitude = user.latitude
                        userLongitude = user.longitude
                        userSearchRadius = user.searchRadius
                        itemAdapter.userLatitude = user.latitude
                        itemAdapter.userLongitude = user.longitude
                        filterAndDisplayItems()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("DiscoveryFragment", "Failed to read user.", error.toException())
                }
            })
    }

    private fun filterAndDisplayItems() {
        var filtered: List<Item> = allItems

        if (userSearchRadius > 0.0 && userLatitude != 0.0 && userLongitude != 0.0) {
            filtered = filtered.filter { item ->
                if (item.latitude == 0.0 && item.longitude == 0.0) return@filter true
                val distance: Double = LocationHelper.distanceKm(
                    userLatitude, userLongitude, item.latitude, item.longitude
                )
                distance <= userSearchRadius
            }
        }

        if (selectedCategory != Constants.Categories.ALL) {
            filtered = filtered.filter { it.category == selectedCategory }
        }

        if (searchQuery.isNotEmpty()) {
            filtered = filtered.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true)
            }
        }

        itemAdapter.items = filtered
        itemAdapter.notifyDataSetChanged()
        updateEmptyState(filtered.isEmpty())
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.discoveryRVItems.visibility = View.GONE
            binding.discoveryLBLEmpty.visibility = View.VISIBLE
        } else {
            binding.discoveryRVItems.visibility = View.VISIBLE
            binding.discoveryLBLEmpty.visibility = View.GONE
        }
    }
}
