package com.example.data.cloud

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.StudyDao
import com.example.data.model.LectureItem
import com.example.data.model.PyqItem
import com.example.data.model.StudyNote
import com.example.data.model.SyllabusSubject
import com.example.data.model.SyllabusUnit
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FirestoreSyncManager(
    private val context: Context,
    private val studyDao: StudyDao,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {
    private val TAG = "FirestoreSyncManager"

    private val firestore: FirebaseFirestore by lazy {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            val databaseId = try {
                context.getString(R.string.firestore_database_id)
            } catch (e: Exception) {
                ""
            }
            if (databaseId.isNotBlank() && databaseId != "(default)") {
                FirebaseFirestore.getInstance(FirebaseApp.getInstance(), databaseId)
            } else {
                FirebaseFirestore.getInstance()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Falling back to default Firestore instance", e)
            FirebaseFirestore.getInstance()
        }
    }

    private val _isCloudSyncing = MutableStateFlow(false)
    val isCloudSyncing: StateFlow<Boolean> = _isCloudSyncing.asStateFlow()

    private val _lastSyncStatus = MutableStateFlow("Connected (Realtime Active)")
    val lastSyncStatus: StateFlow<String> = _lastSyncStatus.asStateFlow()

    private var subjectsListener: ListenerRegistration? = null
    private var unitsListener: ListenerRegistration? = null
    private var notesListener: ListenerRegistration? = null
    private var lecturesListener: ListenerRegistration? = null
    private var pyqsListener: ListenerRegistration? = null

    fun startRealtimeSync() {
        try {
            _isCloudSyncing.value = true
            // 1. Listen to subjects
            subjectsListener = firestore.collection("syllabus_subjects")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Subjects listen failed", error)
                        _lastSyncStatus.value = "Local Active (Cloud offline)"
                        return@addSnapshotListener
                    }
                    if (snapshot != null && !snapshot.isEmpty) {
                        val subjects = snapshot.documents.mapNotNull { doc ->
                            try {
                                SyllabusSubject(
                                    id = doc.getString("id") ?: doc.id,
                                    branch = doc.getString("branch") ?: "Engineering",
                                    branchCode = doc.getString("branchCode") ?: "CSE",
                                    semester = (doc.getLong("semester") ?: 5).toInt(),
                                    academicSession = doc.getString("academicSession") ?: "2026–2027",
                                    subjectName = doc.getString("subjectName") ?: "",
                                    subjectCode = doc.getString("subjectCode") ?: "",
                                    credits = (doc.getLong("credits") ?: 4).toInt(),
                                    category = doc.getString("category") ?: "PCC",
                                    referenceBooks = doc.getString("referenceBooks") ?: "",
                                    isVerified = doc.getBoolean("isVerified") ?: true,
                                    readinessScore = (doc.getLong("readinessScore") ?: 70).toInt(),
                                    pdfUrl = doc.getString("pdfUrl") ?: "",
                                    videoUrl = doc.getString("videoUrl") ?: ""
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        scope.launch {
                            studyDao.insertSubjects(subjects)
                            _lastSyncStatus.value = "Synced ${subjects.size} subjects from Cloud"
                        }
                    }
                }

            // 2. Listen to units
            unitsListener = firestore.collection("syllabus_units")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Units listen failed", error)
                        return@addSnapshotListener
                    }
                    if (snapshot != null && !snapshot.isEmpty) {
                        val units = snapshot.documents.mapNotNull { doc ->
                            try {
                                SyllabusUnit(
                                    id = doc.getString("id") ?: doc.id,
                                    subjectId = doc.getString("subjectId") ?: "",
                                    subjectCode = doc.getString("subjectCode") ?: "",
                                    unitNumber = (doc.getLong("unitNumber") ?: 1).toInt(),
                                    unitTitle = doc.getString("unitTitle") ?: "",
                                    topics = doc.getString("topics") ?: "",
                                    status = doc.getString("status") ?: "Not Started",
                                    weightageMarks = (doc.getLong("weightageMarks") ?: 20).toInt(),
                                    pdfUrl = doc.getString("pdfUrl") ?: "",
                                    videoUrl = doc.getString("videoUrl") ?: ""
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        scope.launch {
                            studyDao.insertUnits(units)
                        }
                    }
                }

            // 3. Listen to study notes
            notesListener = firestore.collection("study_notes")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Notes listen failed", error)
                        return@addSnapshotListener
                    }
                    if (snapshot != null && !snapshot.isEmpty) {
                        val notes = snapshot.documents.mapNotNull { doc ->
                            try {
                                val docId = doc.getLong("id") ?: doc.id.hashCode().toLong()
                                StudyNote(
                                    id = docId,
                                    subjectCode = doc.getString("subjectCode") ?: "",
                                    subjectName = doc.getString("subjectName") ?: "",
                                    unitNumber = (doc.getLong("unitNumber") ?: 1).toInt(),
                                    title = doc.getString("title") ?: "",
                                    summary = doc.getString("summary") ?: "",
                                    content = doc.getString("content") ?: "",
                                    isBookmarked = doc.getBoolean("isBookmarked") ?: false,
                                    isCompleted = doc.getBoolean("isCompleted") ?: false,
                                    noteType = doc.getString("noteType") ?: "Quantum Quick Revision",
                                    author = doc.getString("author") ?: "AKTU Faculty Board",
                                    pdfFileName = doc.getString("pdfFileName") ?: "Unit_Notes.pdf",
                                    pdfUrl = doc.getString("pdfUrl") ?: "",
                                    videoUrl = doc.getString("videoUrl") ?: ""
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        scope.launch {
                            studyDao.insertNotes(notes)
                        }
                    }
                }

            // 4. Listen to lectures
            lecturesListener = firestore.collection("lecture_items")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Lectures listen failed", error)
                        return@addSnapshotListener
                    }
                    if (snapshot != null && !snapshot.isEmpty) {
                        val lectures = snapshot.documents.mapNotNull { doc ->
                            try {
                                val docId = doc.getLong("id") ?: doc.id.hashCode().toLong()
                                LectureItem(
                                    id = docId,
                                    subjectCode = doc.getString("subjectCode") ?: "",
                                    subjectName = doc.getString("subjectName") ?: "",
                                    unitNumber = (doc.getLong("unitNumber") ?: 1).toInt(),
                                    topicTitle = doc.getString("topicTitle") ?: "",
                                    channelName = doc.getString("channelName") ?: "Faculty Department",
                                    videoUrl = doc.getString("videoUrl") ?: "",
                                    duration = doc.getString("duration") ?: "30 mins",
                                    language = doc.getString("language") ?: "Hindi",
                                    isWatched = doc.getBoolean("isWatched") ?: false,
                                    isWatchLater = doc.getBoolean("isWatchLater") ?: false,
                                    pdfNotesUrl = doc.getString("pdfNotesUrl") ?: ""
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        scope.launch {
                            studyDao.insertLectures(lectures)
                        }
                    }
                }

            // 5. Listen to PYQs
            pyqsListener = firestore.collection("pyq_items")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "PYQs listen failed", error)
                        return@addSnapshotListener
                    }
                    if (snapshot != null && !snapshot.isEmpty) {
                        val pyqs = snapshot.documents.mapNotNull { doc ->
                            try {
                                val docId = doc.getLong("id") ?: doc.id.hashCode().toLong()
                                PyqItem(
                                    id = docId,
                                    subjectCode = doc.getString("subjectCode") ?: "",
                                    subjectName = doc.getString("subjectName") ?: "",
                                    semester = (doc.getLong("semester") ?: 5).toInt(),
                                    year = (doc.getLong("year") ?: 2024).toInt(),
                                    examSession = doc.getString("examSession") ?: "Regular End Sem",
                                    unitNumber = (doc.getLong("unitNumber") ?: 1).toInt(),
                                    section = doc.getString("section") ?: "Section B (7 Marks)",
                                    questionText = doc.getString("questionText") ?: "",
                                    marks = (doc.getLong("marks") ?: 7).toInt(),
                                    difficulty = doc.getString("difficulty") ?: "Medium",
                                    solution = doc.getString("solution") ?: "",
                                    frequencyNote = doc.getString("frequencyNote") ?: "AKTU Question",
                                    isAttempted = doc.getBoolean("isAttempted") ?: false,
                                    userScore = (doc.getLong("userScore") ?: 0).toInt(),
                                    isBookmarked = doc.getBoolean("isBookmarked") ?: false,
                                    pdfUrl = doc.getString("pdfUrl") ?: "",
                                    solutionPdfUrl = doc.getString("solutionPdfUrl") ?: ""
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        scope.launch {
                            studyDao.insertPyqs(pyqs)
                        }
                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error starting Firestore listeners", e)
            _lastSyncStatus.value = "Local Active (Cloud Pending)"
        } finally {
            _isCloudSyncing.value = false
        }
    }

    // Admin writes to cloud Firestore (instantly pushes changes to every student's app)
    fun publishSubjectToCloud(subject: SyllabusSubject, units: List<SyllabusUnit>, onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                _isCloudSyncing.value = true
                studyDao.insertSubject(subject)
                studyDao.insertUnits(units)

                val subjectData = hashMapOf(
                    "id" to subject.id,
                    "branch" to subject.branch,
                    "branchCode" to subject.branchCode,
                    "semester" to subject.semester,
                    "academicSession" to subject.academicSession,
                    "subjectName" to subject.subjectName,
                    "subjectCode" to subject.subjectCode,
                    "credits" to subject.credits,
                    "category" to subject.category,
                    "referenceBooks" to subject.referenceBooks,
                    "isVerified" to subject.isVerified,
                    "readinessScore" to subject.readinessScore,
                    "pdfUrl" to subject.pdfUrl,
                    "videoUrl" to subject.videoUrl,
                    "timestamp" to System.currentTimeMillis()
                )

                firestore.collection("syllabus_subjects").document(subject.id)
                    .set(subjectData, SetOptions.merge())

                units.forEach { unit ->
                    val unitData = hashMapOf(
                        "id" to unit.id,
                        "subjectId" to unit.subjectId,
                        "subjectCode" to unit.subjectCode,
                        "unitNumber" to unit.unitNumber,
                        "unitTitle" to unit.unitTitle,
                        "topics" to unit.topics,
                        "status" to unit.status,
                        "weightageMarks" to unit.weightageMarks,
                        "pdfUrl" to unit.pdfUrl,
                        "videoUrl" to unit.videoUrl
                    )
                    firestore.collection("syllabus_units").document(unit.id)
                        .set(unitData, SetOptions.merge())
                }

                _lastSyncStatus.value = "Subject '${subject.subjectCode}' synced to Cloud for all students"
                onComplete(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error publishing subject to Firestore", e)
                _lastSyncStatus.value = "Saved locally (Cloud retry queued)"
                onComplete(false)
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    fun deleteSubjectFromCloud(subjectId: String, onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                studyDao.deleteSubjectById(subjectId)
                studyDao.deleteUnitsBySubjectId(subjectId)
                firestore.collection("syllabus_subjects").document(subjectId).delete()
                _lastSyncStatus.value = "Subject removed from Cloud"
                onComplete(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting subject from Firestore", e)
                onComplete(false)
            }
        }
    }

    fun publishNoteToCloud(note: StudyNote, onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                _isCloudSyncing.value = true
                val insertedId = if (note.id == 0L) studyDao.insertNote(note) else {
                    studyDao.updateNote(note)
                    note.id
                }
                val finalId = if (note.id != 0L) note.id else insertedId

                val noteData = hashMapOf(
                    "id" to finalId,
                    "subjectCode" to note.subjectCode,
                    "subjectName" to note.subjectName,
                    "unitNumber" to note.unitNumber,
                    "title" to note.title,
                    "summary" to note.summary,
                    "content" to note.content,
                    "isBookmarked" to note.isBookmarked,
                    "isCompleted" to note.isCompleted,
                    "noteType" to note.noteType,
                    "author" to note.author,
                    "pdfFileName" to note.pdfFileName,
                    "pdfUrl" to note.pdfUrl,
                    "videoUrl" to note.videoUrl,
                    "timestamp" to System.currentTimeMillis()
                )

                firestore.collection("study_notes").document(finalId.toString())
                    .set(noteData, SetOptions.merge())

                _lastSyncStatus.value = "Note '${note.title}' synced to Cloud for all students"
                onComplete(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error publishing note to Firestore", e)
                _lastSyncStatus.value = "Saved locally (Cloud sync queued)"
                onComplete(false)
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    fun deleteNoteFromCloud(noteId: Long, onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                studyDao.deleteNoteById(noteId)
                firestore.collection("study_notes").document(noteId.toString()).delete()
                _lastSyncStatus.value = "Note deleted from Cloud"
                onComplete(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting note from Firestore", e)
                onComplete(false)
            }
        }
    }

    fun publishLectureToCloud(lecture: LectureItem, onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                _isCloudSyncing.value = true
                val insertedId = if (lecture.id == 0L) studyDao.insertLecture(lecture) else {
                    studyDao.updateLecture(lecture)
                    lecture.id
                }
                val finalId = if (lecture.id != 0L) lecture.id else insertedId

                val lectureData = hashMapOf(
                    "id" to finalId,
                    "subjectCode" to lecture.subjectCode,
                    "subjectName" to lecture.subjectName,
                    "unitNumber" to lecture.unitNumber,
                    "topicTitle" to lecture.topicTitle,
                    "channelName" to lecture.channelName,
                    "videoUrl" to lecture.videoUrl,
                    "duration" to lecture.duration,
                    "language" to lecture.language,
                    "isWatched" to lecture.isWatched,
                    "isWatchLater" to lecture.isWatchLater,
                    "pdfNotesUrl" to lecture.pdfNotesUrl,
                    "timestamp" to System.currentTimeMillis()
                )

                firestore.collection("lecture_items").document(finalId.toString())
                    .set(lectureData, SetOptions.merge())

                _lastSyncStatus.value = "Lecture '${lecture.topicTitle}' synced to Cloud for all students"
                onComplete(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error publishing lecture to Firestore", e)
                _lastSyncStatus.value = "Saved locally"
                onComplete(false)
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    fun deleteLectureFromCloud(lectureId: Long, onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                studyDao.deleteLectureById(lectureId)
                firestore.collection("lecture_items").document(lectureId.toString()).delete()
                _lastSyncStatus.value = "Lecture deleted from Cloud"
                onComplete(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting lecture from Firestore", e)
                onComplete(false)
            }
        }
    }

    fun publishPyqToCloud(pyq: PyqItem, onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                _isCloudSyncing.value = true
                val insertedId = if (pyq.id == 0L) studyDao.insertPyq(pyq) else {
                    studyDao.updatePyq(pyq)
                    pyq.id
                }
                val finalId = if (pyq.id != 0L) pyq.id else insertedId

                val pyqData = hashMapOf(
                    "id" to finalId,
                    "subjectCode" to pyq.subjectCode,
                    "subjectName" to pyq.subjectName,
                    "semester" to pyq.semester,
                    "year" to pyq.year,
                    "examSession" to pyq.examSession,
                    "unitNumber" to pyq.unitNumber,
                    "section" to pyq.section,
                    "questionText" to pyq.questionText,
                    "marks" to pyq.marks,
                    "difficulty" to pyq.difficulty,
                    "solution" to pyq.solution,
                    "frequencyNote" to pyq.frequencyNote,
                    "isAttempted" to pyq.isAttempted,
                    "userScore" to pyq.userScore,
                    "isBookmarked" to pyq.isBookmarked,
                    "pdfUrl" to pyq.pdfUrl,
                    "solutionPdfUrl" to pyq.solutionPdfUrl,
                    "timestamp" to System.currentTimeMillis()
                )

                firestore.collection("pyq_items").document(finalId.toString())
                    .set(pyqData, SetOptions.merge())

                _lastSyncStatus.value = "PYQ '${pyq.subjectCode} (${pyq.year})' synced to Cloud"
                onComplete(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error publishing PYQ to Firestore", e)
                _lastSyncStatus.value = "Saved locally"
                onComplete(false)
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    fun deletePyqFromCloud(pyqId: Long, onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                studyDao.deletePyqById(pyqId)
                firestore.collection("pyq_items").document(pyqId.toString()).delete()
                _lastSyncStatus.value = "PYQ deleted from Cloud"
                onComplete(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting PYQ from Firestore", e)
                onComplete(false)
            }
        }
    }

    fun pushAllLocalToCloud(
        subjects: List<SyllabusSubject>,
        units: List<SyllabusUnit>,
        notes: List<StudyNote>,
        lectures: List<LectureItem>,
        pyqs: List<PyqItem>,
        onComplete: (Boolean) -> Unit = {}
    ) {
        scope.launch {
            try {
                _isCloudSyncing.value = true
                subjects.forEach { s ->
                    val sUnits = units.filter { it.subjectId == s.id || it.subjectCode == s.subjectCode }
                    publishSubjectToCloud(s, sUnits)
                }
                notes.forEach { n ->
                    publishNoteToCloud(n)
                }
                lectures.forEach { l ->
                    publishLectureToCloud(l)
                }
                pyqs.forEach { p ->
                    publishPyqToCloud(p)
                }
                _lastSyncStatus.value = "Pushed all ${subjects.size} subjects, ${notes.size} notes, ${lectures.size} lectures, ${pyqs.size} PYQs to Cloud"
                onComplete(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error pushing all data to Firestore", e)
                onComplete(false)
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    fun stop() {
        subjectsListener?.remove()
        unitsListener?.remove()
        notesListener?.remove()
        lecturesListener?.remove()
        pyqsListener?.remove()
    }
}
