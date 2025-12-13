package com.example.maintenancetracker

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for Vehicle entity
 */
class VehicleTest {

    @Test
    fun displayName_returnsCorrectFormat() {
        val vehicle = Vehicle(
            id = 1,
            year = 2021,
            make = "Toyota",
            model = "Camry"
        )
        assertEquals("2021 Toyota Camry", vehicle.displayName())
    }

    @Test
    fun displayName_withDifferentVehicle() {
        val vehicle = Vehicle(
            id = 2,
            year = 2019,
            make = "Honda",
            model = "Civic"
        )
        assertEquals("2019 Honda Civic", vehicle.displayName())
    }

    @Test
    fun vehicle_defaultValues() {
        val vehicle = Vehicle(
            year = 2020,
            make = "Ford",
            model = "F-150"
        )
        assertEquals(0L, vehicle.id)
        assertEquals("", vehicle.trim)
        assertEquals(0, vehicle.miles)
        assertEquals("", vehicle.vin)
        assertEquals("", vehicle.plateNumber)
    }

    @Test
    fun vehicle_withAllFields() {
        val vehicle = Vehicle(
            id = 5,
            year = 2022,
            make = "Tesla",
            model = "Model 3",
            trim = "Long Range",
            miles = 15000,
            vin = "5YJ3E1EA1NF123456",
            plateNumber = "ABC1234"
        )
        assertEquals(5L, vehicle.id)
        assertEquals(2022, vehicle.year)
        assertEquals("Tesla", vehicle.make)
        assertEquals("Model 3", vehicle.model)
        assertEquals("Long Range", vehicle.trim)
        assertEquals(15000, vehicle.miles)
        assertEquals("5YJ3E1EA1NF123456", vehicle.vin)
        assertEquals("ABC1234", vehicle.plateNumber)
    }
}
