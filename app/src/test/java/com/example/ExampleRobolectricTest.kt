package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.InitialDataSeeder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AKTU StudyAI", appName)
    }

    @Test
    fun `verify initial syllabus seeds for AKTU 2026-2027`() {
        val defaultProfile = InitialDataSeeder.getDefaultProfile()
        assertEquals("2026–2027", defaultProfile.academicSession)
        assertEquals("CSE", defaultProfile.branchCode)

        val subjects = InitialDataSeeder.getInitialSubjects()
        assertTrue(subjects.isNotEmpty())
        assertTrue(subjects.any { it.subjectCode == "KCS-501" })

        val units = InitialDataSeeder.getInitialUnits()
        assertTrue(units.any { it.subjectCode == "KCS-501" && it.unitNumber == 1 })

        val notes = InitialDataSeeder.getInitialNotes()
        assertTrue(notes.isNotEmpty())

        val pyqs = InitialDataSeeder.getInitialPyqs()
        assertTrue(pyqs.any { it.year >= 2024 })
    }
}
