package com.example.maintenancetracker

import android.content.Context
import androidx.room.*

// ==================== ENTITIES ====================

@Entity(tableName = "vehicles")
data class Vehicle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val year: Int,
    val make: String,
    val model: String,
    val trim: String = "",
    val miles: Int = 0,
    val vin: String = "",
    val plateNumber: String = ""
) {
    fun displayName(): String = "$year $make $model"
}

@Entity(
    tableName = "maintenance_records",
    foreignKeys = [ForeignKey(
        entity = Vehicle::class,
        parentColumns = ["id"],
        childColumns = ["vehicleId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["vehicleId"])]
)
data class MaintenanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val date: String,
    val issue: String,
    val totalPrice: Double = 0.0,
    val notes: String = ""
)

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // "Mechanic", "Dealer", "Junk Yard"
    val name: String,
    val company: String = "",
    val phone: String = "",
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val zip: String = "",
    val notes: String = ""
)

// ==================== DAOs ====================

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles ORDER BY year DESC")
    suspend fun getAll(): List<Vehicle>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    suspend fun getById(id: Long): Vehicle?

    @Insert
    suspend fun insert(vehicle: Vehicle): Long

    @Update
    suspend fun update(vehicle: Vehicle)

    @Query("DELETE FROM vehicles WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM maintenance_records WHERE vehicleId = :vehicleId ORDER BY date DESC")
    suspend fun getForVehicle(vehicleId: Long): List<MaintenanceRecord>

    @Insert
    suspend fun insert(record: MaintenanceRecord): Long

    @Query("DELETE FROM maintenance_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts WHERE category = :category ORDER BY name")
    suspend fun getByCategory(category: String): List<Contact>

    @Query("SELECT * FROM contacts WHERE id = :id")
    suspend fun getById(id: Long): Contact?

    @Insert
    suspend fun insert(contact: Contact): Long

    @Update
    suspend fun update(contact: Contact)

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

// ==================== DATABASE ====================

@Database(entities = [Vehicle::class, MaintenanceRecord::class, Contact::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun contactDao(): ContactDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context, AppDatabase::class.java, "maintenance_db")
                    .build().also { INSTANCE = it }
            }
        }
    }
}
