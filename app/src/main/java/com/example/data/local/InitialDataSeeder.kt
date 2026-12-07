package com.example.data.local

import com.example.data.model.*

object InitialDataSeeder {

    fun getDefaultProfile(): StudentProfile {
        return StudentProfile(
            id = 1,
            fullName = "",
            email = "",
            collegeName = "",
            branch = "Computer Science & Engineering",
            branchCode = "CSE",
            semester = 5,
            academicSession = "2026–2027",
            rollNumber = "",
            dailyStudyHours = 4.0f,
            preferredStudyTime = "Evening (6:00 PM - 10:30 PM)",
            targetCgpa = 8.5f,
            placementGoal = "Product Software Engineer",
            currentStreak = 0,
            lastStudyDate = "2026-10-10",
            isLoggedIn = false,
            isAdmin = false
        )
    }

    // All pre-delivered content removed as requested.
    // Admin has full control to upload syllabus, notes, lectures, and PYQs in PDF and Video format.
    fun getInitialSubjects(): List<SyllabusSubject> = emptyList()

    fun getInitialUnits(): List<SyllabusUnit> = emptyList()

    fun getInitialNotes(): List<StudyNote> = emptyList()

    fun getInitialPyqs(): List<PyqItem> = emptyList()

    fun getInitialLectures(): List<LectureItem> = emptyList()

    fun getInitialTimetable(): List<TimetableSlot> = emptyList()

    fun getInitialAssignments(): List<AssignmentItem> = emptyList()

    fun getInitialPlacementProblems(): List<PlacementProblem> = emptyList()
}
