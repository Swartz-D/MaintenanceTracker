package com.example.maintenancetracker

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.maintenancetracker.databinding.ActivityAddVehicleBinding
import kotlinx.coroutines.launch

class AddVehicleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddVehicleBinding
    private val db by lazy { (application as MaintenanceApp).database }
    private var editId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddVehicleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        editId = intent.getLongExtra("vehicle_id", 0)
        if (editId != 0L) {
            supportActionBar?.title = "Edit Vehicle"
            loadVehicle()
        }

        binding.btnSave.setOnClickListener { save() }
    }

    private fun loadVehicle() {
        lifecycleScope.launch {
            db.vehicleDao().getById(editId)?.let { v ->
                binding.editYear.setText(v.year.toString())
                binding.editMake.setText(v.make)
                binding.editModel.setText(v.model)
                binding.editTrim.setText(v.trim)
                binding.editMiles.setText(v.miles.toString())
                binding.editVin.setText(v.vin)
                binding.editPlate.setText(v.plateNumber)
            }
        }
    }

    private fun save() {
        val year = binding.editYear.text.toString().toIntOrNull()
        val make = binding.editMake.text.toString().trim()
        val model = binding.editModel.text.toString().trim()

        if (year == null || make.isEmpty() || model.isEmpty()) {
            Toast.makeText(this, "Year, Make, and Model required", Toast.LENGTH_SHORT).show()
            return
        }

        val vehicle = Vehicle(
            id = editId,
            year = year,
            make = make,
            model = model,
            trim = binding.editTrim.text.toString().trim(),
            miles = binding.editMiles.text.toString().toIntOrNull() ?: 0,
            vin = binding.editVin.text.toString().trim(),
            plateNumber = binding.editPlate.text.toString().trim()
        )

        lifecycleScope.launch {
            if (editId == 0L) db.vehicleDao().insert(vehicle)
            else db.vehicleDao().update(vehicle)
            finish()
        }
    }
}
