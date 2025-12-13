package com.example.maintenancetracker

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.maintenancetracker.databinding.ActivityAddMaintenanceBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AddMaintenanceActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddMaintenanceBinding
    private val db by lazy { (application as MaintenanceApp).database }
    private var vehicleId: Long = 0
    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.US)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddMaintenanceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "New Maintenance"
        binding.toolbar.setNavigationOnClickListener { finish() }

        vehicleId = intent.getLongExtra("vehicle_id", 0)
        binding.editDate.setText(dateFormat.format(calendar.time))

        binding.editDate.setOnClickListener {
            DatePickerDialog(this, { _, y, m, d ->
                calendar.set(y, m, d)
                binding.editDate.setText(dateFormat.format(calendar.time))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnSave.setOnClickListener { save() }
    }

    private fun save() {
        val date = binding.editDate.text.toString()
        val issue = binding.editIssue.text.toString().trim()

        if (issue.isEmpty()) {
            Toast.makeText(this, "Issue/work required", Toast.LENGTH_SHORT).show()
            return
        }

        val record = MaintenanceRecord(
            vehicleId = vehicleId,
            date = date,
            issue = issue,
            totalPrice = binding.editPrice.text.toString().toDoubleOrNull() ?: 0.0,
            notes = binding.editNotes.text.toString().trim()
        )

        lifecycleScope.launch {
            db.maintenanceDao().insert(record)
            finish()
        }
    }
}
