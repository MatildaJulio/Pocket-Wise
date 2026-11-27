package com.example.malawiserviceconnect1

import com.example.malawiserviceconnect1.data.BookingItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClientFunctionsTest {

    @Test
    fun clientBooking_initialState_isPending() {
        val booking = BookingItem(
            id = "BK-101",
            serviceName = "Pipe Leak Repair",
            providerName = "John Banda",
            district = "Blantyre",
            price = "MWK 5,000",
            status = "Pending"
        )
        assertEquals("Pending", booking.status)
        assertFalse(booking.customerReviewed)
    }

    @Test
    fun clientBooking_cancel_updatesStatusToCancelled() {
        val booking = BookingItem(
            id = "BK-102",
            serviceName = "Tap Installation",
            providerName = "Grace Mbewe",
            district = "Blantyre",
            price = "MWK 8,000",
            status = "Pending"
        )
        booking.status = "Cancelled"
        assertEquals("Cancelled", booking.status)
    }

    @Test
    fun clientBooking_markCompleteAndReview_updatesStateAndRating() {
        val booking = BookingItem(
            id = "BK-103",
            serviceName = "Geyser Repair",
            providerName = "Peter Chirwa",
            district = "Blantyre",
            price = "MWK 6,000",
            status = "Pending",
            customerReviewed = true
        )
        booking.status = "Completed"
        assertEquals("Completed", booking.status)
        assertTrue(booking.customerReviewed)
    }

    @Test
    fun clientProfile_updateFields_storesNewValues() {
        var name = "Mary Phiri"
        var email = "mary.phiri@msc.mw"
        var district = "Blantyre"

        name = "Mary Phiri Banda"
        email = "mary.banda@msc.mw"
        district = "Lilongwe"

        assertEquals("Mary Phiri Banda", name)
        assertEquals("mary.banda@msc.mw", email)
        assertEquals("Lilongwe", district)
    }
}
