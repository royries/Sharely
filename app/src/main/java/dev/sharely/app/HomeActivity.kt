package dev.sharely.app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import dev.sharely.app.databinding.ActivityHomeBinding
import dev.sharely.app.utilities.SeedData
import dev.sharely.app.ui.DiscoveryFragment
import dev.sharely.app.ui.MapFragment
import dev.sharely.app.ui.MyItemsFragment
import dev.sharely.app.ui.ProfileFragment
import dev.sharely.app.ui.RequestsFragment

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    private val discoveryFragment: Fragment = DiscoveryFragment()
    private val requestsFragment: Fragment = RequestsFragment()
    private val myItemsFragment: Fragment = MyItemsFragment()
    private val mapFragment: Fragment = MapFragment()
    private val profileFragment: Fragment = ProfileFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        SeedData.seedItemsIfEmpty()
    }

    private fun initViews() {
        // Load default fragment
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.home_FRAME_container, discoveryFragment)
            .commit()

        binding.homeNAVBottom.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_discovery -> discoveryFragment
                R.id.nav_requests -> requestsFragment
                R.id.nav_my_items -> myItemsFragment
                R.id.nav_map -> mapFragment
                R.id.nav_profile -> profileFragment
                else -> discoveryFragment
            }
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.home_FRAME_container, fragment)
                .commit()
            true
        }
    }
}
