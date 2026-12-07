package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfile(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "",
    val email: String = "",
    val collegeName: String = "",
    val branch: String = "Computer Science & Engineering",
    val branchCode: String = "CSE",
    val semester: Int = 5,
    val academicSession: String = "2026–2027",
    val rollNumber: String = "2300970100085",
    val dailyStudyHours: Float = 4.5f,
    val preferredStudyTime: String = "Evening (6:00 PM - 10:30 PM)",
    val targetCgpa: Float = 8.8f,
    val placementGoal: String = "Product Software Engineer (SDE / FAANG)",
    val currentStreak: Int = 7,
    val lastStudyDate: String = "2026-10-09",
    val isLoggedIn: Boolean = false,
    val isAdmin: Boolean = false
)

@Entity(tableName = "syllabus_subjects")
data class SyllabusSubject(
    @PrimaryKey val id: String, // e.g. "CSE_SEM5_KCS501"
    val branch: String,
    val branchCode: String,
    val semester: Int,
    val academicSession: String = "2026–2027",
    val subjectName: String,
    val subjectCode: String,
    val credits: Int = 4,
    val category: String = "PCC - Professional Core Course",
    val referenceBooks: String = "Official AKTU Prescribed Textbooks & References",
    val isVerified: Boolean = true,
    val readinessScore: Int = 65,
    val pdfUrl: String = "",
    val videoUrl: String = ""
)

@Entity(tableName = "syllabus_units")
data class SyllabusUnit(
    @PrimaryKey val id: String, // e.g. "CSE_SEM5_KCS501_U1"
    val subjectId: String,
    val subjectCode: String,
    val unitNumber: Int,
    val unitTitle: String,
    val topics: String, // Comma or bullet separated topics
    val status: String = "Not Started", // "Not Started", "Learning", "Needs Revision", "Completed", "Confident"
    val weightageMarks: Int = 20,
    val pdfUrl: String = "",
    val videoUrl: String = ""
)

@Entity(tableName = "study_notes")
data class StudyNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectCode: String,
    val subjectName: String,
    val unitNumber: Int,
    val title: String,
    val summary: String,
    val content: String,
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false,
    val noteType: String = "Quantum Quick Revision", // "Quantum Quick Revision", "Formula Sheet", "Exam Revision Summary", "Personal Handwritten Note"
    val author: String = "AKTU Verified Academic Faculty",
    val pdfFileName: String = "AKTU_Unit_Notes.pdf",
    val pdfUrl: String = "",
    val videoUrl: String = ""
)

@Entity(tableName = "pyq_items")
data class PyqItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectCode: String,
    val subjectName: String,
    val semester: Int,
    val year: Int,
    val examSession: String = "Regular End Sem",
    val unitNumber: Int,
    val section: String = "Section B (7 Marks)", // Section A (2 Marks), Section B (7 Marks), Section C (10 Marks)
    val questionText: String,
    val marks: Int = 7,
    val difficulty: String = "Medium", // Easy, Medium, Hard
    val solution: String,
    val frequencyNote: String = "AKTU Repeated Question",
    val isAttempted: Boolean = false,
    val userScore: Int = 0,
    val isBookmarked: Boolean = false,
    val pdfUrl: String = "",
    val solutionPdfUrl: String = ""
)

@Entity(tableName = "lecture_items")
data class LectureItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectCode: String,
    val subjectName: String,
    val unitNumber: Int,
    val topicTitle: String,
    val channelName: String,
    val videoUrl: String,
    val duration: String = "32 mins",
    val language: String = "Hindi", // "Hindi" or "English"
    val isWatched: Boolean = false,
    val isWatchLater: Boolean = false,
    val pdfNotesUrl: String = ""
)

@Entity(tableName = "timetable_slots")
data class TimetableSlot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: String, // "Monday", "Tuesday", etc.
    val timeSlot: String,  // e.g. "06:00 PM - 07:30 PM"
    val subjectCode: String,
    val subjectName: String,
    val taskType: String, // "Concept Learning", "Numerical Practice", "PYQ Solving", "Revision Session", "Lab / Viva Prep", "Coding Practice"
    val isCompleted: Boolean = false,
    val dateString: String = "Today"
)

@Entity(tableName = "assignment_items")
data class AssignmentItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectCode: String,
    val subjectName: String,
    val title: String,
    val description: String,
    val dueDate: String,
    val priority: String = "High", // "High", "Medium", "Low"
    val isLab: Boolean = false,
    val isCompleted: Boolean = false,
    val remark: String = ""
)

@Entity(tableName = "placement_problems")
data class PlacementProblem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // "DSA", "Aptitude", "Core Subject", "Interview Prep"
    val subCategory: String, // "Trees", "Dynamic Programming", "DBMS", "Operating Systems", etc.
    val title: String,
    val difficulty: String = "Medium",
    val url: String = "https://leetcode.com",
    val status: String = "To Do", // "To Do", "In Progress", "Solved"
    val notes: String = ""
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "model"
    val content: String,
    val mode: String = "Concept Explanation",
    val timestamp: Long = System.currentTimeMillis()
)
