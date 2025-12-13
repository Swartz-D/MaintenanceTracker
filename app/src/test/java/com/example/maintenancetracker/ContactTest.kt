package com.example.maintenancetracker

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for Contact entity
 */
class ContactTest {

    @Test
    fun contact_defaultValues() {
        val contact = Contact(
            category = "Mechanic",
            name = "John Smith"
        )
        assertEquals(0L, contact.id)
        assertEquals("", contact.company)
        assertEquals("", contact.phone)
        assertEquals("", contact.address)
        assertEquals("", contact.city)
        assertEquals("", contact.state)
        assertEquals("", contact.zip)
        assertEquals("", contact.notes)
    }

    @Test
    fun contact_withAllFields() {
        val contact = Contact(
            id = 1,
            category = "Dealer",
            name = "Jane Doe",
            company = "ABC Motors",
            phone = "555-1234",
            address = "123 Main St",
            city = "Orlando",
            state = "FL",
            zip = "32801",
            notes = "Great service"
        )
        assertEquals(1L, contact.id)
        assertEquals("Dealer", contact.category)
        assertEquals("Jane Doe", contact.name)
        assertEquals("ABC Motors", contact.company)
        assertEquals("555-1234", contact.phone)
        assertEquals("123 Main St", contact.address)
        assertEquals("Orlando", contact.city)
        assertEquals("FL", contact.state)
        assertEquals("32801", contact.zip)
        assertEquals("Great service", contact.notes)
    }

    @Test
    fun contact_mechanicCategory() {
        val contact = Contact(category = "Mechanic", name = "Test")
        assertEquals("Mechanic", contact.category)
    }

    @Test
    fun contact_dealerCategory() {
        val contact = Contact(category = "Dealer", name = "Test")
        assertEquals("Dealer", contact.category)
    }

    @Test
    fun contact_junkYardCategory() {
        val contact = Contact(category = "Junk Yard", name = "Test")
        assertEquals("Junk Yard", contact.category)
    }
}
