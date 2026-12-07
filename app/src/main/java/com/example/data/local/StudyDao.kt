package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {
    // Profile
    @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
    fun getStudentProfile(): Flow<StudentProfile?>

    @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
    suspend fun getStudentProfileDirect(): StudentProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: StudentProfile)

    // Subjects
    @Query("SELECT * FROM syllabus_subjects WHERE branchCode = :branchCode AND semester = :semester")
    fun getSubjectsByBranchAndSemester(branchCode: String, semester: Int): Flow<List<SyllabusSubject>>

    @Query("SELECT * FROM syllabus_subjects WHERE id = :subjectId LIMIT 1")
    suspend fun getSubjectById(subjectId: String): SyllabusSubject?

    @Query("SELECT * FROM syllabus_subjects")
    fun getAllSubjects(): Flow<List<SyllabusSubject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SyllabusSubject)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SyllabusSubject>)

    @Update
    suspend fun updateSubject(subject: SyllabusSubject)

    @Query("DELETE FROM syllabus_subjects WHERE id = :subjectId")
    suspend fun deleteSubjectById(subjectId: String)

    @Query("DELETE FROM syllabus_subjects")
    suspend fun clearAllSubjects()

    // Units
    @Query("SELECT * FROM syllabus_units WHERE subjectId = :subjectId ORDER BY unitNumber ASC")
    fun getUnitsForSubject(subjectId: String): Flow<List<SyllabusUnit>>

    @Query("SELECT * FROM syllabus_units WHERE subjectCode = :subjectCode ORDER BY unitNumber ASC")
    fun getUnitsForSubjectCode(subjectCode: String): Flow<List<SyllabusUnit>>

    @Query("SELECT * FROM syllabus_units")
    fun getAllUnits(): Flow<List<SyllabusUnit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnit(unit: SyllabusUnit)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnits(units: List<SyllabusUnit>)

    @Update
    suspend fun updateUnit(unit: SyllabusUnit)

    @Query("DELETE FROM syllabus_units WHERE id = :unitId")
    suspend fun deleteUnitById(unitId: String)

    @Query("DELETE FROM syllabus_units WHERE subjectId = :subjectId")
    suspend fun deleteUnitsBySubjectId(subjectId: String)

    @Query("DELETE FROM syllabus_units")
    suspend fun clearAllUnits()

    @Query("UPDATE syllabus_units SET status = :status WHERE id = :unitId")
    suspend fun updateUnitStatus(unitId: String, status: String)

    // Notes
    @Query("SELECT * FROM study_notes WHERE subjectCode = :subjectCode AND unitNumber = :unitNumber")
    fun getNotesBySubjectAndUnit(subjectCode: String, unitNumber: Int): Flow<List<StudyNote>>

    @Query("SELECT * FROM study_notes WHERE subjectCode = :subjectCode")
    fun getNotesBySubject(subjectCode: String): Flow<List<StudyNote>>

    @Query("SELECT * FROM study_notes ORDER BY id DESC")
    fun getAllNotes(): Flow<List<StudyNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: StudyNote): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<StudyNote>)

    @Update
    suspend fun updateNote(note: StudyNote)

    @Delete
    suspend fun deleteNote(note: StudyNote)

    @Query("DELETE FROM study_notes WHERE id = :noteId")
    suspend fun deleteNoteById(noteId: Long)

    @Query("DELETE FROM study_notes")
    suspend fun clearAllNotes()

    @Query("UPDATE study_notes SET isBookmarked = :isBookmarked WHERE id = :noteId")
    suspend fun toggleBookmarkNote(noteId: Long, isBookmarked: Boolean)

    @Query("UPDATE study_notes SET isCompleted = :isCompleted WHERE id = :noteId")
    suspend fun toggleCompleteNote(noteId: Long, isCompleted: Boolean)

    // PYQs
    @Query("SELECT * FROM pyq_items WHERE subjectCode = :subjectCode ORDER BY year DESC, marks DESC")
    fun getPyqsBySubject(subjectCode: String): Flow<List<PyqItem>>

    @Query("SELECT * FROM pyq_items WHERE subjectCode = :subjectCode AND unitNumber = :unitNumber ORDER BY year DESC")
    fun getPyqsBySubjectAndUnit(subjectCode: String, unitNumber: Int): Flow<List<PyqItem>>

    @Query("SELECT * FROM pyq_items ORDER BY id DESC")
    fun getAllPyqs(): Flow<List<PyqItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPyq(pyq: PyqItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPyqs(pyqs: List<PyqItem>)

    @Update
    suspend fun updatePyq(pyq: PyqItem)

    @Delete
    suspend fun deletePyq(pyq: PyqItem)

    @Query("DELETE FROM pyq_items WHERE id = :pyqId")
    suspend fun deletePyqById(pyqId: Long)

    @Query("DELETE FROM pyq_items")
    suspend fun clearAllPyqs()

    @Query("UPDATE pyq_items SET isAttempted = :isAttempted, userScore = :score WHERE id = :pyqId")
    suspend fun updatePyqAttempt(pyqId: Long, isAttempted: Boolean, score: Int)

    // Lectures
    @Query("SELECT * FROM lecture_items WHERE subjectCode = :subjectCode ORDER BY unitNumber ASC")
    fun getLecturesBySubject(subjectCode: String): Flow<List<LectureItem>>

    @Query("SELECT * FROM lecture_items ORDER BY id DESC")
    fun getAllLectures(): Flow<List<LectureItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLecture(lecture: LectureItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLectures(lectures: List<LectureItem>)

    @Update
    suspend fun updateLecture(lecture: LectureItem)

    @Delete
    suspend fun deleteLecture(lecture: LectureItem)

    @Query("DELETE FROM lecture_items WHERE id = :lectureId")
    suspend fun deleteLectureById(lectureId: Long)

    @Query("DELETE FROM lecture_items")
    suspend fun clearAllLectures()

    @Query("UPDATE lecture_items SET isWatched = :isWatched WHERE id = :lectureId")
    suspend fun toggleWatchedLecture(lectureId: Long, isWatched: Boolean)

    @Query("UPDATE lecture_items SET isWatchLater = :isWatchLater WHERE id = :lectureId")
    suspend fun toggleWatchLater(lectureId: Long, isWatchLater: Boolean)

    // Timetable
    @Query("SELECT * FROM timetable_slots ORDER BY id ASC")
    fun getAllTimetableSlots(): Flow<List<TimetableSlot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableSlots(slots: List<TimetableSlot>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableSlot(slot: TimetableSlot): Long

    @Query("UPDATE timetable_slots SET isCompleted = :isCompleted WHERE id = :slotId")
    suspend fun updateTimetableSlotStatus(slotId: Long, isCompleted: Boolean)

    @Query("DELETE FROM timetable_slots")
    suspend fun clearTimetable()

    // Assignments
    @Query("SELECT * FROM assignment_items ORDER BY isCompleted ASC, id DESC")
    fun getAllAssignments(): Flow<List<AssignmentItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(item: AssignmentItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignments(items: List<AssignmentItem>)

    @Update
    suspend fun updateAssignment(item: AssignmentItem)

    @Delete
    suspend fun deleteAssignment(item: AssignmentItem)

    // Placement
    @Query("SELECT * FROM placement_problems ORDER BY id ASC")
    fun getAllPlacementProblems(): Flow<List<PlacementProblem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlacementProblems(problems: List<PlacementProblem>)

    @Update
    suspend fun updatePlacementProblem(problem: PlacementProblem)

    // Chat
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getChatMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()
}
