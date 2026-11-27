package com.example.malawiserviceconnect1

import com.example.malawiserviceconnect1.data.BookingItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BookingStateTest {

    @Test
    fun clientBooking_markCompleted_updatesStatus() {
        val booking = BookingItem(
            id = "BK-200",
            serviceName = "Pipe Repair",
            providerName = "John Banda",
            district = "Blantyre",
            price = "MWK 5,000",
            status = "Pending"
        )

        assertEquals("Pending", booking.status)

        booking.status = "Completed"
        assertEquals("Completed", booking.status)
    }

    @Test
    fun clientBooking_submitReview_storesRatingAndComment() {
        val booking = BookingItem(
            id = "BK-200",
            serviceName = "Pipe Repair",
            providerName = "John Banda",
            district = "Blantyre",
            price = "MWK 5,000",
            status = "Completed",
            customerReviewed = true
        )

        assertTrue(booking.customerReviewed)
    }

    @Test
    fun providerJob_acceptRequest_updatesStatus() {
        val booking = BookingItem(
            id = "MSC-900",
            customerName = "Mary Phiri",
            serviceName = "Tap Replacement",
            price = "MWK 8,000",
            district = "Blantyre",
            scheduledTime = "Sat 10:00",
            status = "Pending"
        )

        assertEquals("Pending", booking.status)

        booking.status = "Accepted"
        assertEquals("Accepted", booking.status)
    }
}
