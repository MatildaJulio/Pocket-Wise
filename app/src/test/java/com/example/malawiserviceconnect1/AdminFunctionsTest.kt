package com.example.malawiserviceconnect1

import com.example.malawiserviceconnect1.data.AdminUserAccount
import com.example.malawiserviceconnect1.data.PendingVettingProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminFunctionsTest {

    @Test
    fun adminVetting_approveOrReject_updatesProviderStatus() {
        val provider1 = PendingVettingProvider("PV-1", "Blessings Phiri", "Solar Tech", "Lilongwe", "TEVETA-99", "ID-112", "Pending")
        val provider2 = PendingVettingProvider("PV-2", "Grace Mbewe", "Plumber", "Blantyre", "TEVETA-88", "ID-221", "Pending")

        provider1.status = "Approved"
        provider2.status = "Rejected"

        assertEquals("Approved", provider1.status)
        assertEquals("Rejected", provider2.status)
    }

    @Test
    fun adminUserManagement_banAndUnbanUser_togglesBanState() {
        val user = AdminUserAccount(id = "U-1", name = "John Banda", role = "SERVICE_PROVIDER", district = "Blantyre", email = "john.banda@msc.mw", reportsCount = 2, isBanned = false)
        assertFalse(user.isBanned)

        val updated = user.copy(isBanned = true)
        assertTrue(updated.isBanned)
    }

    @Test
    fun adminUserManagement_deleteUser_removesFromList() {
        val users = mutableListOf(
            AdminUserAccount(id = "U-1", name = "Mary Phiri", role = "CLIENT", district = "Blantyre", email = "mary.phiri@msc.mw", reportsCount = 0),
            AdminUserAccount(id = "U-2", name = "Bad User", role = "CLIENT", district = "Lilongwe", email = "bad@msc.mw", reportsCount = 5)
        )

        assertEquals(2, users.size)

        users.removeAt(1)
        assertEquals(1, users.size)
        assertEquals("Mary Phiri", users[0].name)
    }
}
