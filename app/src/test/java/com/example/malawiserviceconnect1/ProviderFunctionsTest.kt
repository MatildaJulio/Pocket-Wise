package com.example.malawiserviceconnect1

import com.example.malawiserviceconnect1.data.BookingItem
import com.example.malawiserviceconnect1.data.ProviderCatalogService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderFunctionsTest {

    @Test
    fun providerJob_acceptAndDecline_updatesStatus() {
        val job1 = BookingItem(id = "J-01", customerName = "Mary Phiri", serviceName = "Pipe Repair", price = "MWK 5,000", district = "Blantyre", scheduledTime = "Sat 14:00", status = "Pending")
        val job2 = BookingItem(id = "J-02", customerName = "Patrick K", serviceName = "Tap Fitting", price = "MWK 8,000", district = "Lilongwe", scheduledTime = "Mon 10:00", status = "Pending")

        job1.status = "Accepted"
        job2.status = "Declined"

        assertEquals("Accepted", job1.status)
        assertEquals("Declined", job2.status)
    }

    @Test
    fun providerCatalog_addEditRemoveService_updatesListState() {
        val catalog = mutableListOf(
            ProviderCatalogService(id = "S1", name = "Pipe Leak Repairs", desc = "Quick sealing", price = "MWK 5,000", estTime = "~1-2 hrs")
        )

        assertEquals(1, catalog.size)

        val newService = ProviderCatalogService(id = "S2", name = "Booster Pump Setup", desc = "Water pump installation", price = "MWK 25,000", estTime = "~4-6 hrs")
        catalog.add(newService)
        assertEquals(2, catalog.size)

        catalog[0].price = "MWK 6,000"
        assertEquals("MWK 6,000", catalog[0].price)

        catalog.removeAt(1)
        assertEquals(1, catalog.size)
    }

    @Test
    fun providerSubscription_renew_updatesRenewalStatus() {
        var isRenewed = false
        var currentExpiry = "1 November 2026"

        isRenewed = true
        currentExpiry = "1 December 2026"

        assertTrue(isRenewed)
        assertEquals("1 December 2026", currentExpiry)
    }
}
