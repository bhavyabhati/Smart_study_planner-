package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.StudyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StudyRepository

    val profile: StateFlow<StudentProfile?>
    val allSubjects: StateFlow<List<SyllabusSubject>>
    val allUnits: StateFlow<List<SyllabusUnit>>
    val allNotes: StateFlow<List<StudyNote>>
    val allPyqs: StateFlow<List<PyqItem>>
    val allLectures: StateFlow<List<LectureItem>>
    val timetable: StateFlow<List<TimetableSlot>>
    val assignments: StateFlow<List<AssignmentItem>>
    val placementProblems: StateFlow<List<PlacementProblem>>
    val chatMessages: StateFlow<List<ChatMessage>>

    private val _selectedBranchCode = MutableStateFlow("CSE")
    val selectedBranchCode: StateFlow<String> = _selectedBranchCode.asStateFlow()

    private val _selectedSemester = MutableStateFlow(5)
    val selectedSemester: StateFlow<Int> = _selectedSemester.asStateFlow()

    private val _selectedSubject = MutableStateFlow<SyllabusSubject?>(null)
    val selectedSubject: StateFlow<SyllabusSubject?> = _selectedSubject.asStateFlow()

    private val _tutorMode = MutableStateFlow("Concept Explanation")
    val tutorMode: StateFlow<String> = _tutorMode.asStateFlow()

    private val _isGeneratingAi = MutableStateFlow(false)
    val isGeneratingAi: StateFlow<Boolean> = _isGeneratingAi.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val firestoreSyncManager: com.example.data.cloud.FirestoreSyncManager
    val isCloudSyncing: StateFlow<Boolean>
    val lastSyncStatus: StateFlow<String>

    init {
        val database = AppDatabase.getInstance(application)
        repository = StudyRepository(database.studyDao())
        firestoreSyncManager = com.example.data.cloud.FirestoreSyncManager(application, database.studyDao())
        isCloudSyncing = firestoreSyncManager.isCloudSyncing
        lastSyncStatus = firestoreSyncManager.lastSyncStatus
        firestoreSyncManager.startRealtimeSync()

        profile = repository.getProfile()
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

        allSubjects = repository.getAllSubjects()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        allUnits = repository.getAllUnits()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        allNotes = repository.getAllNotes()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        allPyqs = repository.getAllPyqs()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        allLectures = repository.getAllLectures()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        timetable = repository.getTimetable()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        assignments = repository.getAssignments()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        placementProblems = repository.getPlacementProblems()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        chatMessages = repository.getChatMessages()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        viewModelScope.launch {
            repository.checkAndSeedInitialData()
        }

        // Initialize selected branch/semester from profile when available
        viewModelScope.launch {
            profile.filterNotNull().collectLatest { prof ->
                _selectedBranchCode.value = prof.branchCode
                _selectedSemester.value = prof.semester
            }
        }
    }

    fun setBranch(branchCode: String) {
        _selectedBranchCode.value = branchCode
        _selectedSubject.value = null
    }

    fun setSemester(semester: Int) {
        _selectedSemester.value = semester
        _selectedSubject.value = null
    }

    fun selectSubject(subject: SyllabusSubject?) {
        _selectedSubject.value = subject
    }

    fun setTutorMode(mode: String) {
        _tutorMode.value = mode
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateProfile(updated: StudentProfile) {
        viewModelScope.launch {
            repository.updateProfile(updated)
        }
    }

    fun updateUnitStatus(unitId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateUnitStatus(unitId, newStatus)
        }
    }

    fun toggleBookmarkNote(noteId: Long, current: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmarkNote(noteId, !current)
        }
    }

    fun toggleCompleteNote(noteId: Long, current: Boolean) {
        viewModelScope.launch {
            repository.toggleCompleteNote(noteId, !current)
        }
    }

    fun addNote(note: StudyNote) {
        viewModelScope.launch {
            repository.addNote(note)
        }
    }

    fun recordPyqAttempt(pyqId: Long, score: Int) {
        viewModelScope.launch {
            repository.recordPyqAttempt(pyqId, score)
        }
    }

    fun addPyq(pyq: PyqItem) {
        viewModelScope.launch {
            repository.addPyq(pyq)
        }
    }

    fun toggleWatchedLecture(lectureId: Long, current: Boolean) {
        viewModelScope.launch {
            repository.toggleWatchedLecture(lectureId, !current)
        }
    }

    fun toggleWatchLaterLecture(lectureId: Long, current: Boolean) {
        viewModelScope.launch {
            repository.toggleWatchLater(lectureId, !current)
        }
    }

    fun toggleTimetableSlot(slotId: Long, current: Boolean) {
        viewModelScope.launch {
            repository.updateTimetableSlotStatus(slotId, !current)
            // Update streak if needed
            profile.value?.let { prof ->
                if (!current) {
                    repository.updateProfile(prof.copy(currentStreak = prof.currentStreak + 1))
                }
            }
        }
    }

    fun regenerateTimetable() {
        viewModelScope.launch {
            val prof = profile.value ?: return@launch
            val branchSubjs = allSubjects.value.filter {
                it.branchCode == prof.branchCode && it.semester == prof.semester
            }
            repository.regenerateTimetable(prof.dailyStudyHours, branchSubjs)
        }
    }

    fun addTimetableSlot(slot: TimetableSlot) {
        viewModelScope.launch {
            repository.addTimetableSlot(slot)
        }
    }

    fun addAssignment(item: AssignmentItem) {
        viewModelScope.launch {
            repository.addAssignment(item)
        }
    }

    fun toggleAssignmentStatus(item: AssignmentItem) {
        viewModelScope.launch {
            repository.updateAssignment(item.copy(isCompleted = !item.isCompleted))
        }
    }

    fun deleteAssignment(item: AssignmentItem) {
        viewModelScope.launch {
            repository.deleteAssignment(item)
        }
    }

    fun updatePlacementProblemStatus(problem: PlacementProblem, newStatus: String) {
        viewModelScope.launch {
            repository.updatePlacementProblem(problem.copy(status = newStatus))
        }
    }

    fun askAiTutor(prompt: String) {
        if (prompt.isBlank()) return
        val currentProf = profile.value ?: return
        val subj = selectedSubject.value?.subjectName ?: "AKTU BTech 2026-2027 Subjects"
        val mode = tutorMode.value

        viewModelScope.launch {
            _isGeneratingAi.value = true
            try {
                repository.sendMessageToTutor(
                    userPrompt = prompt,
                    mode = mode,
                    branch = currentProf.branch,
                    semester = currentProf.semester,
                    subjectContext = subj
                )
            } finally {
                _isGeneratingAi.value = false
            }
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChat()
        }
    }

    fun adminPublishSubject(subject: SyllabusSubject, units: List<SyllabusUnit>) {
        firestoreSyncManager.publishSubjectToCloud(subject, units)
    }

    fun adminDeleteSubject(subjectId: String) {
        firestoreSyncManager.deleteSubjectFromCloud(subjectId)
    }

    fun adminPublishOrEditNote(note: StudyNote) {
        firestoreSyncManager.publishNoteToCloud(note)
    }

    fun adminDeleteNote(noteId: Long) {
        firestoreSyncManager.deleteNoteFromCloud(noteId)
    }

    fun adminPublishOrEditLecture(lecture: LectureItem) {
        firestoreSyncManager.publishLectureToCloud(lecture)
    }

    fun adminDeleteLecture(lectureId: Long) {
        firestoreSyncManager.deleteLectureFromCloud(lectureId)
    }

    fun adminPublishOrEditPyq(pyq: PyqItem) {
        firestoreSyncManager.publishPyqToCloud(pyq)
    }

    fun adminDeletePyq(pyqId: Long) {
        firestoreSyncManager.deletePyqFromCloud(pyqId)
    }

    fun adminWipeAllCurriculum() {
        viewModelScope.launch {
            repository.clearAllCurriculumData()
        }
    }

    fun adminPushAllToCloud() {
        firestoreSyncManager.pushAllLocalToCloud(
            subjects = allSubjects.value,
            units = allUnits.value,
            notes = allNotes.value,
            lectures = allLectures.value,
            pyqs = allPyqs.value
        )
    }

    override fun onCleared() {
        super.onCleared()
        firestoreSyncManager.stop()
    }
}
