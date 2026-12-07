package com.example

import com.example.ui.screens.OFFICIAL_ADMIN_EMAIL
import com.example.ui.screens.OFFICIAL_ADMIN_PASSWORD
import org.junit.Assert.*
import org.junit.Test

class LoginAuthTest {

    @Test
    fun testOfficialAdminCredentials() {
        assertEquals("bhavyabhati0001@gmail.com", OFFICIAL_ADMIN_EMAIL)
        assertEquals("Bhavya2001", OFFICIAL_ADMIN_PASSWORD)
    }

    @Test
    fun testOnlyOfficialAdminCanLoginWithAdminOption() {
        val testEmail = "bhavyabhati0001@gmail.com"
        val testPass = "Bhavya2001"
        val isAuthorized = testEmail.trim().equals(OFFICIAL_ADMIN_EMAIL, ignoreCase = true) &&
                testPass == OFFICIAL_ADMIN_PASSWORD
        assertTrue(isAuthorized)
    }

    @Test
    fun testOtherEmailDeniedAdminAccess() {
        val otherEmail = "student@aktu.ac.in"
        val pass = "Bhavya2001"
        val isAuthorized = otherEmail.trim().equals(OFFICIAL_ADMIN_EMAIL, ignoreCase = true) &&
                pass == OFFICIAL_ADMIN_PASSWORD
        assertFalse(isAuthorized)
    }

    @Test
    fun testIncorrectPasswordDeniedAdminAccess() {
        val testEmail = "bhavyabhati0001@gmail.com"
        val wrongPass = "WrongPassword123"
        val isAuthorized = testEmail.trim().equals(OFFICIAL_ADMIN_EMAIL, ignoreCase = true) &&
                wrongPass == OFFICIAL_ADMIN_PASSWORD
        assertFalse(isAuthorized)
    }

    @Test
    fun testStudentAccountCreationAndProfileMapping() {
        val account = com.example.data.account.StudentAccount(
            fullName = "Rahul Sharma",
            email = "rahul@aktu.ac.in",
            collegeName = "AKGEC Ghaziabad",
            branch = "Computer Science & Engineering",
            branchCode = "CSE",
            semester = 5,
            rollNumber = "2300970100123",
            passwordHash = "securePass123"
        )
        val profile = account.toStudentProfile(isLoggedIn = true)
        assertEquals("Rahul Sharma", profile.fullName)
        assertEquals("rahul@aktu.ac.in", profile.email)
        assertEquals("AKGEC Ghaziabad", profile.collegeName)
        assertEquals(5, profile.semester)
        assertTrue(profile.isLoggedIn)
        assertFalse(profile.isAdmin)
    }
}
