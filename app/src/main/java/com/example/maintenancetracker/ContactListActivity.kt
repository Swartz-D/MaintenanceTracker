package com.example.maintenancetracker

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.maintenancetracker.databinding.ActivityContactListBinding
import com.example.maintenancetracker.databinding.ItemContactBinding
import kotlinx.coroutines.launch

class ContactListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityContactListBinding
    private lateinit var adapter: ContactAdapter
    private val db by lazy { (application as MaintenanceApp).database }
    private lateinit var category: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        category = intent.getStringExtra("category") ?: "Mechanic"

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "${category}s"
        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = ContactAdapter(
            onClick = { contact ->
                startActivity(Intent(this, ContactDetailActivity::class.java)
                    .putExtra("contact_id", contact.id))
            },
            onLongClick = { contact -> showDeleteDialog(contact) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadContacts()
    }

    private fun loadContacts() {
        lifecycleScope.launch {
            adapter.contacts = db.contactDao().getByCategory(category)
        }
    }

    private fun showDeleteDialog(contact: Contact) {
        AlertDialog.Builder(this)
            .setTitle("Delete Contact")
            .setMessage("Delete ${contact.name}?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    db.contactDao().deleteById(contact.id)
                    loadContacts()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

class ContactAdapter(
    private val onClick: (Contact) -> Unit,
    private val onLongClick: (Contact) -> Unit
) : RecyclerView.Adapter<ContactAdapter.VH>() {

    var contacts: List<Contact> = emptyList()
        set(value) { field = value; notifyDataSetChanged() }

    inner class VH(val binding: ItemContactBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = contacts[position]
        holder.binding.textName.text = c.name
        holder.binding.textCompany.text = c.company.ifEmpty { c.phone }
        holder.binding.root.setOnClickListener { onClick(c) }
        holder.binding.root.setOnLongClickListener { onLongClick(c); true }
    }

    override fun getItemCount() = contacts.size
}
