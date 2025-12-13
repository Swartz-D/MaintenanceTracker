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
import com.example.maintenancetracker.databinding.ActivityVehicleDetailBinding
import com.example.maintenancetracker.databinding.ItemMaintenanceBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat

class VehicleDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityVehicleDetailBinding
    private lateinit var adapter: MaintenanceAdapter
    private val db by lazy { (application as MaintenanceApp).database }
    private var vehicleId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVehicleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        vehicleId = intent.getLongExtra("vehicle_id", 0)

        adapter = MaintenanceAdapter { record -> showDeleteDialog(record) }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.btnAddMaintenance.setOnClickListener {
            startActivity(Intent(this, AddMaintenanceActivity::class.java)
                .putExtra("vehicle_id", vehicleId))
        }

        binding.btnEditVehicle.setOnClickListener {
            startActivity(Intent(this, AddVehicleActivity::class.java)
                .putExtra("vehicle_id", vehicleId))
        }

        binding.btnUpdateMiles.setOnClickListener { showMilesDialog() }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            db.vehicleDao().getById(vehicleId)?.let { v ->
                supportActionBar?.title = v.displayName()
                binding.textInfo.text = "Year: ${v.year}\nMake: ${v.make}\nModel: ${v.model}\n" +
                    "Trim: ${v.trim}\nMiles: ${v.miles}\nVIN: ${v.vin}\nPlate: ${v.plateNumber}"
            }
            adapter.records = db.maintenanceDao().getForVehicle(vehicleId)
        }
    }

    private fun showMilesDialog() {
        val input = android.widget.EditText(this).apply { inputType = android.text.InputType.TYPE_CLASS_NUMBER }
        AlertDialog.Builder(this)
            .setTitle("Update Miles")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val miles = input.text.toString().toIntOrNull() ?: return@setPositiveButton
                lifecycleScope.launch {
                    db.vehicleDao().getById(vehicleId)?.let {
                        db.vehicleDao().update(it.copy(miles = miles))
                        loadData()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteDialog(record: MaintenanceRecord) {
        AlertDialog.Builder(this)
            .setTitle("Delete Record")
            .setMessage("Delete this maintenance record?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    db.maintenanceDao().deleteById(record.id)
                    loadData()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

class MaintenanceAdapter(
    private val onLongClick: (MaintenanceRecord) -> Unit
) : RecyclerView.Adapter<MaintenanceAdapter.VH>() {

    var records: List<MaintenanceRecord> = emptyList()
        set(value) { field = value; notifyDataSetChanged() }

    inner class VH(val binding: ItemMaintenanceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemMaintenanceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = records[position]
        holder.binding.textDate.text = r.date
        holder.binding.textIssue.text = r.issue
        holder.binding.textPrice.text = NumberFormat.getCurrencyInstance().format(r.totalPrice)
        holder.binding.root.setOnLongClickListener { onLongClick(r); true }
    }

    override fun getItemCount() = records.size
}
