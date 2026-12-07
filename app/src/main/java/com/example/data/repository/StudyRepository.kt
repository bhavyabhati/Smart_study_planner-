package com.example.data.repository

import com.example.data.api.GeminiApiService
import com.example.data.local.InitialDataSeeder
import com.example.data.local.StudyDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class StudyRepository(
    private val studyDao: StudyDao,
    private val geminiApiService: GeminiApiService = GeminiApiService()
) {

    suspend fun checkAndSeedInitialData() {
        val existingProfile = studyDao.getStudentProfileDirect()
        if (existingProfile == null) {
            studyDao.insertOrUpdateProfile(InitialDataSeeder.getDefaultProfile())
        }
    }

    // Profile
    fun getProfile(): Flow<StudentProfile?> = studyDao.getStudentProfile()
    suspend fun updateProfile(profile: StudentProfile) = studyDao.insertOrUpdateProfile(profile)

    // Subjects & Units
    fun getSubjects(branchCode: String, semester: Int): Flow<List<SyllabusSubject>> =
        studyDao.getSubjectsByBranchAndSemester(branchCode, semester)

    fun getAllSubjects(): Flow<List<SyllabusSubject>> = studyDao.getAllSubjects()
    fun getUnitsForSubject(subjectId: String): Flow<List<SyllabusUnit>> =
        studyDao.getUnitsForSubject(subjectId)
    fun getAllUnits(): Flow<List<SyllabusUnit>> = studyDao.getAllUnits()

    suspend fun updateUnitStatus(unitId: String, status: String) =
        studyDao.updateUnitStatus(unitId, status)

    suspend fun addSubject(subject: SyllabusSubject) =
        studyDao.insertSubject(subject)

    suspend fun deleteSubject(subjectId: String) {
        studyDao.deleteSubjectById(subjectId)
        studyDao.deleteUnitsBySubjectId(subjectId)
    }

    suspend fun addUnits(units: List<SyllabusUnit>) =
        studyDao.insertUnits(units)

    // Notes
    fun getNotesBySubject(subjectCode: String): Flow<List<StudyNote>> =
        studyDao.getNotesBySubject(subjectCode)
    fun getAllNotes(): Flow<List<StudyNote>> = studyDao.getAllNotes()
    suspend fun addNote(note: StudyNote): Long = studyDao.insertNote(note)
    suspend fun updateNote(note: StudyNote) = studyDao.updateNote(note)
    suspend fun deleteNote(noteId: Long) = studyDao.deleteNoteById(noteId)
    suspend fun toggleBookmarkNote(noteId: Long, isBookmarked: Boolean) =
        studyDao.toggleBookmarkNote(noteId, isBookmarked)
    suspend fun toggleCompleteNote(noteId: Long, isCompleted: Boolean) =
        studyDao.toggleCompleteNote(noteId, isCompleted)

    // PYQs
    fun getPyqsBySubject(subjectCode: String): Flow<List<PyqItem>> =
        studyDao.getPyqsBySubject(subjectCode)
    fun getAllPyqs(): Flow<List<PyqItem>> = studyDao.getAllPyqs()
    suspend fun addPyq(pyq: PyqItem): Long = studyDao.insertPyq(pyq)
    suspend fun updatePyq(pyq: PyqItem) = studyDao.updatePyq(pyq)
    suspend fun deletePyq(pyqId: Long) = studyDao.deletePyqById(pyqId)
    suspend fun recordPyqAttempt(pyqId: Long, score: Int) =
        studyDao.updatePyqAttempt(pyqId, true, score)

    // Lectures
    fun getLecturesBySubject(subjectCode: String): Flow<List<LectureItem>> =
        studyDao.getLecturesBySubject(subjectCode)
    fun getAllLectures(): Flow<List<LectureItem>> = studyDao.getAllLectures()
    suspend fun addLecture(lecture: LectureItem): Long = studyDao.insertLecture(lecture)
    suspend fun updateLecture(lecture: LectureItem) = studyDao.updateLecture(lecture)
    suspend fun deleteLecture(lectureId: Long) = studyDao.deleteLectureById(lectureId)
    suspend fun toggleWatchedLecture(lectureId: Long, isWatched: Boolean) =
        studyDao.toggleWatchedLecture(lectureId, isWatched)
    suspend fun toggleWatchLater(lectureId: Long, isWatchLater: Boolean) =
        studyDao.toggleWatchLater(lectureId, isWatchLater)

    suspend fun clearAllCurriculumData() {
        studyDao.clearAllSubjects()
        studyDao.clearAllUnits()
        studyDao.clearAllNotes()
        studyDao.clearAllLectures()
        studyDao.clearAllPyqs()
    }

    // Timetable
    fun getTimetable(): Flow<List<TimetableSlot>> = studyDao.getAllTimetableSlots()
    suspend fun updateTimetableSlotStatus(slotId: Long, isCompleted: Boolean) =
        studyDao.updateTimetableSlotStatus(slotId, isCompleted)
    suspend fun addTimetableSlot(slot: TimetableSlot): Long =
        studyDao.insertTimetableSlot(slot)
    suspend fun regenerateTimetable(hours: Float, subjects: List<SyllabusSubject>) {
        studyDao.clearTimetable()
        val slots = mutableListOf<TimetableSlot>()
        val count = if (hours >= 4f) 4 else 2
        val subjectPool = if (subjects.isNotEmpty()) subjects else InitialDataSeeder.getInitialSubjects()
        val times = listOf("05:30 PM - 06:45 PM", "07:00 PM - 08:15 PM", "08:30 PM - 09:30 PM", "09:45 PM - 10:30 PM")
        val taskTypes = listOf("Concept Learning", "Numerical Practice", "PYQ Solving (Past Papers)", "Revision & Viva Prep")

        for (i in 0 until count.coerceAtMost(times.size)) {
            val subj = subjectPool[i % subjectPool.size]
            slots.add(
                TimetableSlot(
                    dayOfWeek = "Today",
                    timeSlot = times[i],
                    subjectCode = subj.subjectCode,
                    subjectName = subj.subjectName,
                    taskType = "${taskTypes[i]} (${subj.subjectName})",
                    isCompleted = false,
                    dateString = "2026-10-09"
                )
            )
        }
        studyDao.insertTimetableSlots(slots)
    }

    // Assignments
    fun getAssignments(): Flow<List<AssignmentItem>> = studyDao.getAllAssignments()
    suspend fun addAssignment(item: AssignmentItem): Long = studyDao.insertAssignment(item)
    suspend fun updateAssignment(item: AssignmentItem) = studyDao.updateAssignment(item)
    suspend fun deleteAssignment(item: AssignmentItem) = studyDao.deleteAssignment(item)

    // Placement
    fun getPlacementProblems(): Flow<List<PlacementProblem>> =
        studyDao.getAllPlacementProblems()
    suspend fun updatePlacementProblem(problem: PlacementProblem) =
        studyDao.updatePlacementProblem(problem)

    // Chat
    fun getChatMessages(): Flow<List<ChatMessage>> = studyDao.getChatMessages()
    suspend fun sendMessageToTutor(
        userPrompt: String,
        mode: String,
        branch: String,
        semester: Int,
        subjectContext: String?
    ): String {
        // Save user message
        studyDao.insertChatMessage(ChatMessage(role = "user", content = userPrompt, mode = mode))
        // Query tutor
        val response = geminiApiService.askTutor(userPrompt, mode, branch, semester, subjectContext)
        // Save model reply
        studyDao.insertChatMessage(ChatMessage(role = "model", content = response, mode = mode))
        return response
    }
    suspend fun clearChat() = studyDao.clearChatMessages()
}
