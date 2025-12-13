package com.example.maintenancetracker

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.maintenancetracker.databinding.ActivityAddContactBinding
import kotlinx.coroutines.launch

class AddContactActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddContactBinding
    private val db by lazy { (application as MaintenanceApp).database }
    private var editId: Long = 0
    private val categories = arrayOf("Mechanic", "Dealer", "Junk Yard")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddContactBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.spinnerCategory.adapter = ArrayAdapter(this, 
            android.R.layout.simple_spinner_dropdown_item, categories)

        editId = intent.getLongExtra("contact_id", 0)
        if (editId != 0L) {
            supportActionBar?.title = "Edit Contact"
            loadContact()
        }

        binding.btnSave.setOnClickListener { save() }
    }

    private fun loadContact() {
        lifecycleScope.launch {
            db.contactDao().getById(editId)?.let { c ->
                binding.spinnerCategory.setSelection(categories.indexOf(c.category))
                binding.editName.setText(c.name)
                binding.editCompany.setText(c.company)
                binding.editPhone.setText(c.phone)
                binding.editAddress.setText(c.address)
                binding.editCity.setText(c.city)
                binding.editState.setText(c.state)
                binding.editZip.setText(c.zip)
                binding.editNotes.setText(c.notes)
            }
        }
    }

    private fun save() {
        val name = binding.editName.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(this, "Name required", Toast.LENGTH_SHORT).show()
            return
        }

        val contact = Contact(
            id = editId,
            category = categories[binding.spinnerCategory.selectedItemPosition],
            name = name,
            company = binding.editCompany.text.toString().trim(),
            phone = binding.editPhone.text.toString().trim(),
            address = binding.editAddress.text.toString().trim(),
            city = binding.editCity.text.toString().trim(),
            state = binding.editState.text.toString().trim(),
            zip = binding.editZip.text.toString().trim(),
            notes = binding.editNotes.text.toString().trim()
        )

        lifecycleScope.launch {
            if (editId == 0L) db.contactDao().insert(contact)
            else db.contactDao().update(contact)
            finish()
        }
    }
}
