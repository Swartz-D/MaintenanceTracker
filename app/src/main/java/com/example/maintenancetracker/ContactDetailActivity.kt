package com.example.maintenancetracker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.maintenancetracker.databinding.ActivityContactDetailBinding
import kotlinx.coroutines.launch

class ContactDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityContactDetailBinding
    private val db by lazy { (application as MaintenanceApp).database }
    private var contactId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        contactId = intent.getLongExtra("contact_id", 0)

        binding.btnEdit.setOnClickListener {
            startActivity(Intent(this, AddContactActivity::class.java)
                .putExtra("contact_id", contactId))
        }

        binding.btnCall.setOnClickListener {
            val phone = binding.textPhone.text.toString()
            if (phone.isNotEmpty()) {
                startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadContact()
    }

    private fun loadContact() {
        lifecycleScope.launch {
            db.contactDao().getById(contactId)?.let { c ->
                supportActionBar?.title = c.name
                binding.textName.text = c.name
                binding.textCompany.text = c.company.ifEmpty { "-" }
                binding.textPhone.text = c.phone.ifEmpty { "-" }
                binding.textAddress.text = listOf(c.address, c.city, c.state, c.zip)
                    .filter { it.isNotEmpty() }.joinToString(", ").ifEmpty { "-" }
                binding.textNotes.text = c.notes.ifEmpty { "-" }
            }
        }
    }
}
