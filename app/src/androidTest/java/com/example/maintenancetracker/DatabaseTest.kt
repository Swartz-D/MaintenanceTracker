package com.example.maintenancetracker

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests for Room Database
 * These tests run on an Android device/emulator
 */
@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    private lateinit var db: AppDatabase
    private lateinit var vehicleDao: VehicleDao
    private lateinit var maintenanceDao: MaintenanceDao
    private lateinit var contactDao: ContactDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        vehicleDao = db.vehicleDao()
        maintenanceDao = db.maintenanceDao()
        contactDao = db.contactDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    // ==================== Vehicle Tests ====================

    @Test
    fun insertAndGetVehicle() = runBlocking {
        val vehicle = Vehicle(year = 2021, make = "Toyota", model = "Camry")
        val id = vehicleDao.insert(vehicle)
        
        val retrieved = vehicleDao.getById(id)
        assertNotNull(retrieved)
        assertEquals("Toyota", retrieved?.make)
        assertEquals("Camry", retrieved?.model)
    }

    @Test
    fun getAllVehicles() = runBlocking {
        vehicleDao.insert(Vehicle(year = 2021, make = "Toyota", model = "Camry"))
        vehicleDao.insert(Vehicle(year = 2020, make = "Honda", model = "Civic"))
        
        val vehicles = vehicleDao.getAll()
        assertEquals(2, vehicles.size)
    }

    @Test
    fun updateVehicle() = runBlocking {
        val id = vehicleDao.insert(Vehicle(year = 2021, make = "Toyota", model = "Camry", miles = 1000))
        
        val vehicle = vehicleDao.getById(id)!!
        vehicleDao.update(vehicle.copy(miles = 5000))
        
        val updated = vehicleDao.getById(id)
        assertEquals(5000, updated?.miles)
    }

    @Test
    fun deleteVehicle() = runBlocking {
        val id = vehicleDao.insert(Vehicle(year = 2021, make = "Toyota", model = "Camry"))
        
        vehicleDao.deleteById(id)
        
        val retrieved = vehicleDao.getById(id)
        assertNull(retrieved)
    }

    // ==================== Maintenance Tests ====================

    @Test
    fun insertAndGetMaintenance() = runBlocking {
        val vehicleId = vehicleDao.insert(Vehicle(year = 2021, make = "Toyota", model = "Camry"))
        
        val record = MaintenanceRecord(
            vehicleId = vehicleId,
            date = "01/15/2024",
            issue = "Oil Change",
            totalPrice = 49.99
        )
        maintenanceDao.insert(record)
        
        val records = maintenanceDao.getForVehicle(vehicleId)
        assertEquals(1, records.size)
        assertEquals("Oil Change", records[0].issue)
    }

    @Test
    fun getMaintenanceForSpecificVehicle() = runBlocking {
        val vehicle1Id = vehicleDao.insert(Vehicle(year = 2021, make = "Toyota", model = "Camry"))
        val vehicle2Id = vehicleDao.insert(Vehicle(year = 2020, make = "Honda", model = "Civic"))
        
        maintenanceDao.insert(MaintenanceRecord(vehicleId = vehicle1Id, date = "01/01/2024", issue = "Oil Change"))
        maintenanceDao.insert(MaintenanceRecord(vehicleId = vehicle1Id, date = "02/01/2024", issue = "Tire Rotation"))
        maintenanceDao.insert(MaintenanceRecord(vehicleId = vehicle2Id, date = "01/15/2024", issue = "Brakes"))
        
        val vehicle1Records = maintenanceDao.getForVehicle(vehicle1Id)
        val vehicle2Records = maintenanceDao.getForVehicle(vehicle2Id)
        
        assertEquals(2, vehicle1Records.size)
        assertEquals(1, vehicle2Records.size)
    }

    @Test
    fun deleteMaintenance() = runBlocking {
        val vehicleId = vehicleDao.insert(Vehicle(year = 2021, make = "Toyota", model = "Camry"))
        val recordId = maintenanceDao.insert(
            MaintenanceRecord(vehicleId = vehicleId, date = "01/01/2024", issue = "Test")
        )
        
        maintenanceDao.deleteById(recordId)
        
        val records = maintenanceDao.getForVehicle(vehicleId)
        assertEquals(0, records.size)
    }

    @Test
    fun cascadeDeleteMaintenanceWhenVehicleDeleted() = runBlocking {
        val vehicleId = vehicleDao.insert(Vehicle(year = 2021, make = "Toyota", model = "Camry"))
        maintenanceDao.insert(MaintenanceRecord(vehicleId = vehicleId, date = "01/01/2024", issue = "Test1"))
        maintenanceDao.insert(MaintenanceRecord(vehicleId = vehicleId, date = "02/01/2024", issue = "Test2"))
        
        vehicleDao.deleteById(vehicleId)
        
        val records = maintenanceDao.getForVehicle(vehicleId)
        assertEquals(0, records.size)
    }

    // ==================== Contact Tests ====================

    @Test
    fun insertAndGetContact() = runBlocking {
        val contact = Contact(category = "Mechanic", name = "John Smith", phone = "555-1234")
        val id = contactDao.insert(contact)
        
        val retrieved = contactDao.getById(id)
        assertNotNull(retrieved)
        assertEquals("John Smith", retrieved?.name)
    }

    @Test
    fun getContactsByCategory() = runBlocking {
        contactDao.insert(Contact(category = "Mechanic", name = "Mechanic 1"))
        contactDao.insert(Contact(category = "Mechanic", name = "Mechanic 2"))
        contactDao.insert(Contact(category = "Dealer", name = "Dealer 1"))
        
        val mechanics = contactDao.getByCategory("Mechanic")
        val dealers = contactDao.getByCategory("Dealer")
        
        assertEquals(2, mechanics.size)
        assertEquals(1, dealers.size)
    }

    @Test
    fun updateContact() = runBlocking {
        val id = contactDao.insert(Contact(category = "Mechanic", name = "John", phone = "555-0000"))
        
        val contact = contactDao.getById(id)!!
        contactDao.update(contact.copy(phone = "555-9999"))
        
        val updated = contactDao.getById(id)
        assertEquals("555-9999", updated?.phone)
    }

    @Test
    fun deleteContact() = runBlocking {
        val id = contactDao.insert(Contact(category = "Mechanic", name = "Test"))
        
        contactDao.deleteById(id)
        
        val retrieved = contactDao.getById(id)
        assertNull(retrieved)
    }
}
