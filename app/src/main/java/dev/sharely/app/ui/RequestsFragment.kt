package dev.sharely.app.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dev.sharely.app.ChatActivity
import dev.sharely.app.R
import dev.sharely.app.RatingActivity
import dev.sharely.app.adapters.RequestAdapter
import dev.sharely.app.databinding.FragmentRequestsBinding
import dev.sharely.app.interfaces.RequestCallback
import dev.sharely.app.model.BorrowRequest
import dev.sharely.app.model.Item
import dev.sharely.app.model.Review
import dev.sharely.app.model.User
import dev.sharely.app.utilities.Constants

class RequestsFragment : Fragment() {

    private lateinit var binding: FragmentRequestsBinding
    private var requestAdapter: RequestAdapter = RequestAdapter()
    private var allRequests: List<BorrowRequest> = listOf()
    private var itemsMap: MutableMap<String, Item> = mutableMapOf()
    private var usersMap: MutableMap<String, User> = mutableMapOf()
    private var selectedTab: Int = 0
    private var ratedRequestIds: MutableSet<String> = mutableSetOf()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRequestsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        loadData()
    }

    private fun initViews() {
        binding.requestsRVItems.layoutManager = LinearLayoutManager(requireContext())

        val currentUserId: String = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        requestAdapter.currentUserId = currentUserId
        requestAdapter.requestCallback = object : RequestCallback {
            override fun requestClicked(request: BorrowRequest, position: Int) {
                val intent = Intent(requireContext(), ChatActivity::class.java)
                intent.putExtra(Constants.BundleKeys.REQUEST_ID, request.requestId)
                startActivity(intent)
            }

            override fun acceptClicked(request: BorrowRequest, position: Int) {
                acceptRequest(request)
            }

            override fun declineClicked(request: BorrowRequest, position: Int) {
                declineRequest(request)
            }

            override fun rateClicked(request: BorrowRequest, position: Int) {
                openRating(request)
            }
        }
        binding.requestsRVItems.adapter = requestAdapter

        binding.requestsSRLRefresh.setColorSchemeResources(R.color.primary)
        binding.requestsSRLRefresh.setOnRefreshListener {
            loadData()
        }

        // Setup tabs
        binding.requestsTABLayout.addTab(binding.requestsTABLayout.newTab().setText(R.string.pending))
        binding.requestsTABLayout.addTab(binding.requestsTABLayout.newTab().setText(R.string.active))
        binding.requestsTABLayout.addTab(binding.requestsTABLayout.newTab().setText(R.string.history))

        binding.requestsTABLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                selectedTab = tab?.position ?: 0
                filterAndDisplayRequests()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun loadData() {
        loadItemsAndUsers()
        loadRequests()
        loadRatedRequests()
    }

    private fun loadItemsAndUsers() {
        val database = FirebaseDatabase.getInstance()

        // Load all items
        database.getReference(Constants.DB.ITEMS_REF)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    itemsMap.clear()
                    for (child in snapshot.children) {
                        val item: Item? = child.getValue(Item::class.java)
                        if (item != null) {
                            itemsMap[item.itemId] = item
                        }
                    }
                    requestAdapter.items = itemsMap
                    requestAdapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("RequestsFragment", "Failed to read items.", error.toException())
                }
            })

        // Load all users
        database.getReference(Constants.DB.USERS_REF)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    usersMap.clear()
                    for (child in snapshot.children) {
                        val user: User? = child.getValue(User::class.java)
                        if (user != null) {
                            usersMap[user.uid] = user
                        }
                    }
                    requestAdapter.users = usersMap
                    requestAdapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("RequestsFragment", "Failed to read users.", error.toException())
                }
            })
    }

    private fun loadRequests() {
        val currentUserId: String = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance()
        val requestsRef = database.getReference(Constants.DB.REQUESTS_REF)

        requestsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val requests: MutableList<BorrowRequest> = mutableListOf()
                for (child in snapshot.children) {
                    val request: BorrowRequest? = child.getValue(BorrowRequest::class.java)
                    if (request != null) {
                        if (request.borrowerId == currentUserId || request.ownerId == currentUserId) {
                            requests.add(request)
                        }
                    }
                }
                allRequests = requests
                filterAndDisplayRequests()
                binding.requestsSRLRefresh.isRefreshing = false
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("RequestsFragment", "Failed to read requests.", error.toException())
                binding.requestsSRLRefresh.isRefreshing = false
            }
        })
    }

    private fun filterAndDisplayRequests() {
        val filtered: List<BorrowRequest> = when (selectedTab) {
            0 -> allRequests.filter { it.status == Constants.RequestStatus.PENDING }
            1 -> allRequests.filter {
                it.status == Constants.RequestStatus.ACCEPTED ||
                        it.status == Constants.RequestStatus.ACTIVE
            }
            2 -> allRequests.filter {
                it.status == Constants.RequestStatus.DECLINED ||
                        it.status == Constants.RequestStatus.RETURNED
            }
            else -> allRequests
        }

        requestAdapter.requests = filtered
        requestAdapter.notifyDataSetChanged()
        updateEmptyState(filtered.isEmpty())
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.requestsRVItems.visibility = View.GONE
            binding.requestsLBLEmpty.visibility = View.VISIBLE
        } else {
            binding.requestsRVItems.visibility = View.VISIBLE
            binding.requestsLBLEmpty.visibility = View.GONE
        }
    }

    private fun acceptRequest(request: BorrowRequest) {
        val database = FirebaseDatabase.getInstance()

        // Update request status to ACCEPTED
        database.getReference(Constants.DB.REQUESTS_REF)
            .child(request.requestId)
            .child("status")
            .setValue(Constants.RequestStatus.ACCEPTED)
            .addOnSuccessListener {
                // Also set item availability to false
                database.getReference(Constants.DB.ITEMS_REF)
                    .child(request.itemId)
                    .child("availability")
                    .setValue(false)

                Toast.makeText(requireContext(), getString(R.string.request_accepted), Toast.LENGTH_SHORT).show()
            }
    }

    private fun declineRequest(request: BorrowRequest) {
        val database = FirebaseDatabase.getInstance()

        database.getReference(Constants.DB.REQUESTS_REF)
            .child(request.requestId)
            .child("status")
            .setValue(Constants.RequestStatus.DECLINED)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), getString(R.string.request_declined), Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadRatedRequests() {
        val currentUserId: String = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance()

        database.getReference(Constants.DB.REVIEWS_REF)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    ratedRequestIds.clear()
                    for (child in snapshot.children) {
                        val review: Review? = child.getValue(Review::class.java)
                        if (review != null && review.reviewerId == currentUserId) {
                            ratedRequestIds.add(review.requestId)
                        }
                    }
                    requestAdapter.ratedRequestIds = ratedRequestIds
                    requestAdapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("RequestsFragment", "Failed to read reviews.", error.toException())
                }
            })
    }

    private fun openRating(request: BorrowRequest) {
        val currentUserId: String = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val otherUserId: String =
            if (request.borrowerId == currentUserId) request.ownerId else request.borrowerId

        val intent = Intent(requireContext(), RatingActivity::class.java)
        intent.putExtra(Constants.BundleKeys.REQUEST_ID, request.requestId)
        intent.putExtra(Constants.BundleKeys.USER_ID, otherUserId)
        startActivity(intent)
    }
}
