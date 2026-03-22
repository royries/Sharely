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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dev.sharely.app.AddEditItemActivity
import dev.sharely.app.R
import dev.sharely.app.adapters.MyItemAdapter
import dev.sharely.app.databinding.FragmentMyItemsBinding
import dev.sharely.app.interfaces.MyItemCallback
import dev.sharely.app.model.Item
import dev.sharely.app.utilities.Constants

class MyItemsFragment : Fragment() {

    private lateinit var binding: FragmentMyItemsBinding
    private var myItemAdapter: MyItemAdapter = MyItemAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMyItemsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        loadMyItems()
    }

    private fun initViews() {
        binding.myItemsRVItems.layoutManager = LinearLayoutManager(requireContext())
        myItemAdapter.myItemCallback = object : MyItemCallback {
            override fun editClicked(item: Item, position: Int) {
                val intent = Intent(requireContext(), AddEditItemActivity::class.java)
                intent.putExtra(Constants.BundleKeys.ITEM_ID, item.itemId)
                startActivity(intent)
            }

            override fun deleteClicked(item: Item, position: Int) {
                showDeleteConfirmation(item)
            }
        }
        binding.myItemsRVItems.adapter = myItemAdapter

        binding.myItemsSRLRefresh.setColorSchemeResources(R.color.primary)
        binding.myItemsSRLRefresh.setOnRefreshListener {
            loadMyItems()
        }

        binding.myItemsFABAdd.setOnClickListener {
            val intent = Intent(requireContext(), AddEditItemActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadMyItems() {
        val currentUserId: String = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance()
        val itemsRef = database.getReference(Constants.DB.ITEMS_REF)

        itemsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items: MutableList<Item> = mutableListOf()
                for (child in snapshot.children) {
                    val item: Item? = child.getValue(Item::class.java)
                    if (item != null && item.ownerId == currentUserId) {
                        items.add(item)
                    }
                }
                myItemAdapter.items = items
                myItemAdapter.notifyDataSetChanged()
                updateEmptyState(items.isEmpty())
                binding.myItemsSRLRefresh.isRefreshing = false
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("MyItemsFragment", "Failed to read items.", error.toException())
                binding.myItemsSRLRefresh.isRefreshing = false
            }
        })
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.myItemsRVItems.visibility = View.GONE
            binding.myItemsLBLEmpty.visibility = View.VISIBLE
        } else {
            binding.myItemsRVItems.visibility = View.VISIBLE
            binding.myItemsLBLEmpty.visibility = View.GONE
        }
    }

    private fun showDeleteConfirmation(item: Item) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.delete_confirm_title))
            .setMessage(getString(R.string.delete_confirm_message))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                deleteItem(item)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun deleteItem(item: Item) {
        val database = FirebaseDatabase.getInstance()
        val itemRef = database.getReference(Constants.DB.ITEMS_REF).child(item.itemId)

        itemRef.removeValue()
            .addOnSuccessListener {
                Toast.makeText(requireContext(), getString(R.string.item_deleted), Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), getString(R.string.error_generic), Toast.LENGTH_SHORT).show()
            }
    }
}
