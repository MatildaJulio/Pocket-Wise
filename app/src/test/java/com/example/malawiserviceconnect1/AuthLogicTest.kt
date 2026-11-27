package com.example.malawiserviceconnect1

import com.example.malawiserviceconnect1.data.AppRole
import com.example.malawiserviceconnect1.data.malawiDistricts
import com.example.malawiserviceconnect1.data.malawiLanguages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthLogicTest {

    fun validateLoginCredentials(username: String, password: String): Pair<Boolean, AppRole?> {
        val u = username.trim().lowercase()
        val p = password.trim()
        if (u.isEmpty() || p.isEmpty()) {
            return Pair(false, null)
        }
        return when {
            u == "admin" && p == "admin" -> Pair(true, AppRole.ADMIN)
            u == "service" && p == "service" -> Pair(true, AppRole.SERVICE_PROVIDER)
            u == "customer" && p == "customer" -> Pair(true, AppRole.CLIENT)
            else -> Pair(false, null)
        }
    }

    @Test
    fun login_withAdminCredentials_returnsAdminRole() {
        val (isValid, role) = validateLoginCredentials("admin", "admin")
        assertTrue(isValid)
        assertEquals(AppRole.ADMIN, role)
    }

    @Test
    fun login_withServiceCredentials_returnsServiceProviderRole() {
        val (isValid, role) = validateLoginCredentials("service", "service")
        assertTrue(isValid)
        assertEquals(AppRole.SERVICE_PROVIDER, role)
    }

    @Test
    fun login_withCustomerCredentials_returnsClientRole() {
        val (isValid, role) = validateLoginCredentials("customer", "customer")
        assertTrue(isValid)
        assertEquals(AppRole.CLIENT, role)
    }

    @Test
    fun login_withEmptyFields_failsValidation() {
        val (isValid, role) = validateLoginCredentials("", "")
        assertFalse(isValid)
        assertEquals(null, role)
    }

    @Test
    fun districts_containsMalawiCoreDistricts() {
        assertTrue(malawiDistricts.contains("Blantyre"))
        assertTrue(malawiDistricts.contains("Lilongwe"))
        assertTrue(malawiDistricts.contains("Mzuzu"))
        assertTrue(malawiDistricts.contains("Zomba"))
    }

    @Test
    fun languages_containsMalawiLanguages() {
        assertTrue(malawiLanguages.contains("English"))
        assertTrue(malawiLanguages.contains("Chichewa"))
        assertTrue(malawiLanguages.contains("Tumbuka"))
        assertTrue(malawiLanguages.contains("Yao"))
        assertTrue(malawiLanguages.contains("Lomwe"))
    }
}
