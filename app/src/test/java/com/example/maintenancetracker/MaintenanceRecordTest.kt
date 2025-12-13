package com.example.maintenancetracker

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for MaintenanceRecord entity
 */
class MaintenanceRecordTest {

    @Test
    fun maintenanceRecord_defaultValues() {
        val record = MaintenanceRecord(
            vehicleId = 1,
            date = "01/15/2024",
            issue = "Oil Change"
        )
        assertEquals(0L, record.id)
        assertEquals(0.0, record.totalPrice, 0.001)
        assertEquals("", record.notes)
    }

    @Test
    fun maintenanceRecord_withAllFields() {
        val record = MaintenanceRecord(
            id = 10,
            vehicleId = 5,
            date = "03/20/2024",
            issue = "Brake Replacement",
            totalPrice = 450.99,
            notes = "Front brakes only"
        )
        assertEquals(10L, record.id)
        assertEquals(5L, record.vehicleId)
        assertEquals("03/20/2024", record.date)
        assertEquals("Brake Replacement", record.issue)
        assertEquals(450.99, record.totalPrice, 0.001)
        assertEquals("Front brakes only", record.notes)
    }

    @Test
    fun maintenanceRecord_zeroPrice() {
        val record = MaintenanceRecord(
            vehicleId = 1,
            date = "01/01/2024",
            issue = "Warranty Service",
            totalPrice = 0.0
        )
        assertEquals(0.0, record.totalPrice, 0.001)
    }

    @Test
    fun maintenanceRecord_highPrice() {
        val record = MaintenanceRecord(
            vehicleId = 1,
            date = "01/01/2024",
            issue = "Engine Replacement",
            totalPrice = 5000.00
        )
        assertEquals(5000.00, record.totalPrice, 0.001)
    }

    @Test
    fun maintenanceRecord_vehicleIdAssociation() {
        val record1 = MaintenanceRecord(vehicleId = 1, date = "01/01/2024", issue = "Test1")
        val record2 = MaintenanceRecord(vehicleId = 2, date = "01/01/2024", issue = "Test2")
        
        assertNotEquals(record1.vehicleId, record2.vehicleId)
    }
}
