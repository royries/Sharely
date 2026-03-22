package dev.sharely.app.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dev.sharely.app.ItemDetailsActivity
import dev.sharely.app.R
import dev.sharely.app.databinding.FragmentMapBinding
import dev.sharely.app.model.Item
import dev.sharely.app.model.User
import dev.sharely.app.utilities.Constants
import dev.sharely.app.utilities.LocationHelper

class MapFragment : Fragment(), OnMapReadyCallback {

    private lateinit var binding: FragmentMapBinding
    private var googleMap: GoogleMap? = null
    private var items: List<Item> = listOf()
    private var userLatitude: Double = 0.0
    private var userLongitude: Double = 0.0
    private var userSearchRadius: Double = 5.0
    private var userLocationLoaded: Boolean = false
    private var itemsListener: ValueEventListener? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initMap()
        loadUserLocation()
    }

    private fun initMap() {
        val mapFragment: SupportMapFragment? =
            childFragmentManager.findFragmentById(R.id.map_MAP_google) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.isZoomControlsEnabled = true

        map.setOnInfoWindowClickListener { marker ->
            val itemId: String? = marker.tag as? String
            if (itemId != null) {
                val intent = Intent(requireContext(), ItemDetailsActivity::class.java)
                intent.putExtra(Constants.BundleKeys.ITEM_ID, itemId)
                startActivity(intent)
            }
        }

        if (userLocationLoaded) {
            displayItemsOnMap()
        }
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
                        userLocationLoaded = true
                        loadItemsFromFirebase()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("MapFragment", "Failed to read user.", error.toException())
                }
            })
    }

    private fun loadItemsFromFirebase() {
        val database = FirebaseDatabase.getInstance()
        val itemsRef = database.getReference(Constants.DB.ITEMS_REF)

        itemsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val loadedItems: MutableList<Item> = mutableListOf()
                for (child in snapshot.children) {
                    val item: Item? = child.getValue(Item::class.java)
                    if (item != null && item.availability && item.latitude != 0.0 && item.longitude != 0.0) {
                        if (userLatitude != 0.0 && userLongitude != 0.0) {
                            val distance: Double = LocationHelper.distanceKm(
                                userLatitude, userLongitude, item.latitude, item.longitude
                            )
                            if (distance > userSearchRadius) continue
                        }
                        loadedItems.add(item)
                    }
                }
                items = loadedItems
                updateEmptyState(items.isEmpty())
                if (googleMap != null) {
                    displayItemsOnMap()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("MapFragment", "Failed to read items.", error.toException())
            }
        }

        itemsRef.addValueEventListener(itemsListener!!)
    }

    private fun displayItemsOnMap() {
        val map: GoogleMap = googleMap ?: return
        map.clear()

        for (item in items) {
            val position = LatLng(item.latitude, item.longitude)
            val marker = map.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(item.title)
                    .snippet(item.category)
            )
            marker?.tag = item.itemId
        }

        if (userLatitude != 0.0 && userLongitude != 0.0) {
            val radiusDegLat: Double = userSearchRadius / 111.0
            val radiusDegLon: Double = userSearchRadius / (111.0 * Math.cos(Math.toRadians(userLatitude)))

            val southWest = LatLng(userLatitude - radiusDegLat, userLongitude - radiusDegLon)
            val northEast = LatLng(userLatitude + radiusDegLat, userLongitude + radiusDegLon)
            val bounds = LatLngBounds(southWest, northEast)

            val padding: Int = resources.getDimensionPixelSize(R.dimen.map_info_window_padding)
            map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.mapLBLEmpty.visibility = View.VISIBLE
        } else {
            binding.mapLBLEmpty.visibility = View.GONE
        }
    }
}
