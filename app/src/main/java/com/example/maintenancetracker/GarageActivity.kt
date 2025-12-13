package com.example.maintenancetracker

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.maintenancetracker.databinding.ActivityGarageBinding
import com.example.maintenancetracker.databinding.ItemVehicleBinding
import kotlinx.coroutines.launch
import java.io.File

class GarageActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGarageBinding
    private lateinit var adapter: VehicleAdapter
    private val db by lazy { (application as MaintenanceApp).database }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGarageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = VehicleAdapter(
            onClick = { vehicle ->
                startActivity(Intent(this, VehicleDetailActivity::class.java)
                    .putExtra("vehicle_id", vehicle.id))
            },
            onLongClick = { vehicle -> showDeleteDialog(vehicle) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.btnAdd.setOnClickListener {
            startActivity(Intent(this, AddVehicleActivity::class.java))
        }

        binding.btnExport.setOnClickListener { exportCsv() }
    }

    override fun onResume() {
        super.onResume()
        loadVehicles()
    }

    private fun loadVehicles() {
        lifecycleScope.launch {
            val vehicles = db.vehicleDao().getAll()
            adapter.vehicles = vehicles
        }
    }

    private fun showDeleteDialog(vehicle: Vehicle) {
        AlertDialog.Builder(this)
            .setTitle("Delete Vehicle")
            .setMessage("Delete ${vehicle.displayName()}?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    db.vehicleDao().deleteById(vehicle.id)
                    loadVehicles()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun exportCsv() {
        lifecycleScope.launch {
            val vehicles = db.vehicleDao().getAll()
            val sb = StringBuilder("Vehicle,Date,Issue,Price,Notes\n")
            for (v in vehicles) {
                val records = db.maintenanceDao().getForVehicle(v.id)
                for (r in records) {
                    sb.append("${v.displayName()},${r.date},${r.issue},${r.totalPrice},${r.notes}\n")
                }
            }
            val file = File(cacheDir, "maintenance_export.csv")
            file.writeText(sb.toString())
            val uri = FileProvider.getUriForFile(this@GarageActivity, "$packageName.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Export CSV"))
        }
    }
}

class VehicleAdapter(
    private val onClick: (Vehicle) -> Unit,
    private val onLongClick: (Vehicle) -> Unit
) : RecyclerView.Adapter<VehicleAdapter.VH>() {

    var vehicles: List<Vehicle> = emptyList()
        set(value) { field = value; notifyDataSetChanged() }

    inner class VH(val binding: ItemVehicleBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemVehicleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) {
        val v = vehicles[position]
        holder.binding.textName.text = v.displayName()
        holder.binding.textMiles.text = "${v.miles} miles"
        holder.binding.root.setOnClickListener { onClick(v) }
        holder.binding.root.setOnLongClickListener { onLongClick(v); true }
    }

    override fun getItemCount() = vehicles.size
}
