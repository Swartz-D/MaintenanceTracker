package com.example.maintenancetracker

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.maintenancetracker.databinding.ActivityContactsBinding

class ContactsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityContactsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Contacts"
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnMechanics.setOnClickListener {
            startActivity(Intent(this, ContactListActivity::class.java).putExtra("category", "Mechanic"))
        }
        binding.btnDealers.setOnClickListener {
            startActivity(Intent(this, ContactListActivity::class.java).putExtra("category", "Dealer"))
        }
        binding.btnJunkYards.setOnClickListener {
            startActivity(Intent(this, ContactListActivity::class.java).putExtra("category", "Junk Yard"))
        }
        binding.btnAddContact.setOnClickListener {
            startActivity(Intent(this, AddContactActivity::class.java))
        }
    }
}
