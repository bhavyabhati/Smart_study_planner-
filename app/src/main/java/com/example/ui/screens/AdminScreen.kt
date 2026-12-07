package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LectureItem
import com.example.data.model.PyqItem
import com.example.data.model.StudyNote
import com.example.data.model.SyllabusSubject
import com.example.data.model.SyllabusUnit
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    subjects: List<SyllabusSubject>,
    units: List<SyllabusUnit>,
    notes: List<StudyNote>,
    lectures: List<LectureItem>,
    pyqs: List<PyqItem>,
    cloudSyncStatus: String,
    isCloudSyncing: Boolean,
    onPublishSubject: (SyllabusSubject, List<SyllabusUnit>) -> Unit,
    onDeleteSubject: (String) -> Unit,
    onPublishNote: (StudyNote) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onPublishLecture: (LectureItem) -> Unit,
    onDeleteLecture: (Long) -> Unit,
    onPublishPyq: (PyqItem) -> Unit,
    onDeletePyq: (Long) -> Unit,
    onWipeAllCurriculum: () -> Unit,
    onPushAllToCloud: () -> Unit,
    onNavigateToDashboard: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Syllabus", "Notes", "Lectures", "PYQs", "Sync & Data")

    // State for Subject Editing
    var editingSubject by remember { mutableStateOf<SyllabusSubject?>(null) }
    var managingUnitsForSubject by remember { mutableStateOf<SyllabusSubject?>(null) }
    var showNewSubjectDialog by remember { mutableStateOf(false) }

    // State for Note Editing
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }
    var showNewNoteDialog by remember { mutableStateOf(false) }

    // State for Lecture Editing
    var editingLecture by remember { mutableStateOf<LectureItem?>(null) }
    var showNewLectureDialog by remember { mutableStateOf(false) }

    // State for PYQ Editing
    var editingPyq by remember { mutableStateOf<PyqItem?>(null) }
    var showNewPyqDialog by remember { mutableStateOf(false) }

    // State for Wipe Confirmation
    var showWipeConfirmDialog by remember { mutableStateOf(false) }

    // Filters
    var branchFilter by remember { mutableStateOf("All") }
    var subjectFilterCode by remember { mutableStateOf<String?>(null) }
    val branches = listOf("All", "CSE", "IT", "ECE", "EE", "ME", "CE", "AI/ML")

    Scaffold(
        floatingActionButton = {
            when (selectedTab) {
                0 -> {
                    ExtendedFloatingActionButton(
                        onClick = { showNewSubjectDialog = true },
                        icon = { Icon(Icons.Default.Add, null) },
                        text = { Text("Add Subject (PDF/Video)") },
                        containerColor = IndigoPrimary,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("admin_add_subject_fab")
                    )
                }
                1 -> {
                    ExtendedFloatingActionButton(
                        onClick = { showNewNoteDialog = true },
                        icon = { Icon(Icons.Default.Add, null) },
                        text = { Text("Add Note (PDF/Video)") },
                        containerColor = IndigoPrimary,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("admin_add_note_fab")
                    )
                }
                2 -> {
                    ExtendedFloatingActionButton(
                        onClick = { showNewLectureDialog = true },
                        icon = { Icon(Icons.Default.Add, null) },
                        text = { Text("Add Lecture (Video/PDF)") },
                        containerColor = IndigoPrimary,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("admin_add_lecture_fab")
                    )
                }
                3 -> {
                    ExtendedFloatingActionButton(
                        onClick = { showNewPyqDialog = true },
                        icon = { Icon(Icons.Default.Add, null) },
                        text = { Text("Add PYQ Paper (PDF)") },
                        containerColor = IndigoPrimary,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("admin_add_pyq_fab")
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("admin_dashboard_screen")
        ) {
            // Admin Banner Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.AdminPanelSettings, null, tint = IndigoPrimary)
                            Text(
                                text = "Faculty & Curriculum Admin Console",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        FilledTonalButton(
                            onClick = onNavigateToDashboard,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Student View", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Admin can add or change syllabus, notes, lectures & PYQs in PDF & Video form",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isCloudSyncing) Color(0xFFFDE68A) else Color(0xFFDCFCE7)
                        ) {
                            Text(
                                text = if (isCloudSyncing) "Syncing..." else "Cloud Active",
                                color = if (isCloudSyncing) Color(0xFF92400E) else Color(0xFF166534),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Tab Bar
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            // Tab Contents
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    0 -> SyllabusAdminTab(
                        subjects = subjects,
                        units = units,
                        branchFilter = branchFilter,
                        branches = branches,
                        onBranchFilterChange = { branchFilter = it },
                        onEditSubject = { editingSubject = it },
                        onManageUnits = { managingUnitsForSubject = it },
                        onDeleteSubject = onDeleteSubject,
                        onOpenUrl = { url ->
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            } catch (_: Exception) {}
                        }
                    )
                    1 -> NotesAdminTab(
                        notes = notes,
                        subjects = subjects,
                        selectedSubjCode = subjectFilterCode,
                        onSelectSubjCode = { subjectFilterCode = it },
                        onEditNote = { editingNote = it },
                        onDeleteNote = onDeleteNote,
                        onOpenUrl = { url ->
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            } catch (_: Exception) {}
                        }
                    )
                    2 -> LecturesAdminTab(
                        lectures = lectures,
                        subjects = subjects,
                        selectedSubjCode = subjectFilterCode,
                        onSelectSubjCode = { subjectFilterCode = it },
                        onEditLecture = { editingLecture = it },
                        onDeleteLecture = onDeleteLecture,
                        onOpenUrl = { url ->
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            } catch (_: Exception) {}
                        }
                    )
                    3 -> PyqsAdminTab(
                        pyqs = pyqs,
                        subjects = subjects,
                        selectedSubjCode = subjectFilterCode,
                        onSelectSubjCode = { subjectFilterCode = it },
                        onEditPyq = { editingPyq = it },
                        onDeletePyq = onDeletePyq,
                        onOpenUrl = { url ->
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            } catch (_: Exception) {}
                        }
                    )
                    4 -> CloudSyncAdminTab(
                        cloudSyncStatus = cloudSyncStatus,
                        isCloudSyncing = isCloudSyncing,
                        subjectsCount = subjects.size,
                        unitsCount = units.size,
                        notesCount = notes.size,
                        lecturesCount = lectures.size,
                        pyqsCount = pyqs.size,
                        onPushAll = onPushAllToCloud,
                        onWipeRequest = { showWipeConfirmDialog = true }
                    )
                }
            }
        }
    }

    // Dialog: Add / Edit Subject
    if (showNewSubjectDialog || editingSubject != null) {
        val current = editingSubject
        SubjectEditorDialog(
            initialSubject = current,
            onDismiss = {
                showNewSubjectDialog = false
                editingSubject = null
            },
            onSave = { updatedSubj ->
                val currentUnits = if (current != null) {
                    units.filter { it.subjectId == current.id || it.subjectCode == current.subjectCode }
                } else emptyList()
                onPublishSubject(updatedSubj, currentUnits)
                showNewSubjectDialog = false
                editingSubject = null
            }
        )
    }

    // Dialog: Manage Units for Subject
    if (managingUnitsForSubject != null) {
        val targetSubject = managingUnitsForSubject!!
        val subjectUnits = units.filter { it.subjectId == targetSubject.id || it.subjectCode == targetSubject.subjectCode }
        UnitsManagerDialog(
            subject = targetSubject,
            units = subjectUnits,
            onDismiss = { managingUnitsForSubject = null },
            onSaveUnits = { updatedUnits ->
                onPublishSubject(targetSubject, updatedUnits)
                managingUnitsForSubject = null
            }
        )
    }

    // Dialog: Add / Edit Note
    if (showNewNoteDialog || editingNote != null) {
        NoteEditorDialog(
            initialNote = editingNote,
            subjects = subjects,
            onDismiss = {
                showNewNoteDialog = false
                editingNote = null
            },
            onSave = { updatedNote ->
                onPublishNote(updatedNote)
                showNewNoteDialog = false
                editingNote = null
            }
        )
    }

    // Dialog: Add / Edit Lecture
    if (showNewLectureDialog || editingLecture != null) {
        LectureEditorDialog(
            initialLecture = editingLecture,
            subjects = subjects,
            onDismiss = {
                showNewLectureDialog = false
                editingLecture = null
            },
            onSave = { updatedLecture ->
                onPublishLecture(updatedLecture)
                showNewLectureDialog = false
                editingLecture = null
            }
        )
    }

    // Dialog: Add / Edit PYQ
    if (showNewPyqDialog || editingPyq != null) {
        PyqEditorDialog(
            initialPyq = editingPyq,
            subjects = subjects,
            onDismiss = {
                showNewPyqDialog = false
                editingPyq = null
            },
            onSave = { updatedPyq ->
                onPublishPyq(updatedPyq)
                showNewPyqDialog = false
                editingPyq = null
            }
        )
    }

    // Dialog: Wipe Confirmation
    if (showWipeConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showWipeConfirmDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Wipe All Curriculum Content?") },
            text = {
                Text("This will remove all subjects, units, notes, lectures, and PYQs stored locally, giving you a 100% clean slate to add your own materials. This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onWipeAllCurriculum()
                        showWipeConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Yes, Wipe All Data", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showWipeConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// -------------------------------------------------------------
// TAB 0: SYLLABUS ADMIN TAB
// -------------------------------------------------------------
@Composable
private fun SyllabusAdminTab(
    subjects: List<SyllabusSubject>,
    units: List<SyllabusUnit>,
    branchFilter: String,
    branches: List<String>,
    onBranchFilterChange: (String) -> Unit,
    onEditSubject: (SyllabusSubject) -> Unit,
    onManageUnits: (SyllabusSubject) -> Unit,
    onDeleteSubject: (String) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val filtered = if (branchFilter == "All") subjects else subjects.filter { it.branchCode == branchFilter }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(branches) { b ->
                    FilterChip(
                        selected = branchFilter == b,
                        onClick = { onBranchFilterChange(b) },
                        label = { Text(b) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.MenuBook, null, tint = IndigoPrimary, modifier = Modifier.size(36.dp))
                        Text("No Syllabus Subjects Added", fontWeight = FontWeight.Bold)
                        Text(
                            "Tap the '+' button below to add subjects with Syllabus PDF link and Video course links.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filtered) { subj ->
                val subjUnits = units.filter { it.subjectId == subj.id || it.subjectCode == subj.subjectCode }
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(
                                        text = subj.subjectCode,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text("Sem ${subj.semester} • ${subj.branchCode}", style = MaterialTheme.typography.bodySmall)
                            }

                            Row {
                                IconButton(onClick = { onEditSubject(subj) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Subject", tint = IndigoPrimary)
                                }
                                IconButton(onClick = { onDeleteSubject(subj.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Subject", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        Text(subj.subjectName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

                        // PDF & Video badges
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (subj.pdfUrl.isNotBlank()) {
                                FilledTonalButton(
                                    onClick = { onOpenUrl(subj.pdfUrl) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Syllabus PDF", fontSize = 11.sp)
                                }
                            }
                            if (subj.videoUrl.isNotBlank()) {
                                FilledTonalButton(
                                    onClick = { onOpenUrl(subj.videoUrl) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Icon(Icons.Default.VideoLibrary, null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Video Course", fontSize = 11.sp)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${subjUnits.size} Units Configured",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Button(
                                onClick = { onManageUnits(subj) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Default.FormatListNumbered, null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Manage Units", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

// -------------------------------------------------------------
// TAB 1: NOTES ADMIN TAB
// -------------------------------------------------------------
@Composable
private fun NotesAdminTab(
    notes: List<StudyNote>,
    subjects: List<SyllabusSubject>,
    selectedSubjCode: String?,
    onSelectSubjCode: (String?) -> Unit,
    onEditNote: (StudyNote) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val filtered = if (selectedSubjCode == null) notes else notes.filter { it.subjectCode == selectedSubjCode }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = selectedSubjCode == null,
                        onClick = { onSelectSubjCode(null) },
                        label = { Text("All Subjects") }
                    )
                }
                items(subjects) { s ->
                    FilterChip(
                        selected = selectedSubjCode == s.subjectCode,
                        onClick = { onSelectSubjCode(if (selectedSubjCode == s.subjectCode) null else s.subjectCode) },
                        label = { Text(s.subjectCode) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Description, null, tint = IndigoPrimary, modifier = Modifier.size(36.dp))
                        Text("No Notes Uploaded Yet", fontWeight = FontWeight.Bold)
                        Text(
                            "Tap the '+' button below to upload study notes with PDF document links and Video explanation links.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filtered) { note ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                Text(
                                    text = "${note.subjectCode} • Unit ${note.unitNumber}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Row {
                                IconButton(onClick = { onEditNote(note) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Note", tint = IndigoPrimary)
                                }
                                IconButton(onClick = { onDeleteNote(note.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Note", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        Text(note.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        if (note.summary.isNotBlank()) {
                            Text(note.summary, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("By: ${note.author}", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (note.pdfUrl.isNotBlank()) {
                                    FilledTonalButton(
                                        onClick = { onOpenUrl(note.pdfUrl) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("PDF", fontSize = 11.sp)
                                    }
                                }
                                if (note.videoUrl.isNotBlank()) {
                                    FilledTonalButton(
                                        onClick = { onOpenUrl(note.videoUrl) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Icon(Icons.Default.PlayCircle, null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Video", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

// -------------------------------------------------------------
// TAB 2: LECTURES ADMIN TAB
// -------------------------------------------------------------
@Composable
private fun LecturesAdminTab(
    lectures: List<LectureItem>,
    subjects: List<SyllabusSubject>,
    selectedSubjCode: String?,
    onSelectSubjCode: (String?) -> Unit,
    onEditLecture: (LectureItem) -> Unit,
    onDeleteLecture: (Long) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val filtered = if (selectedSubjCode == null) lectures else lectures.filter { it.subjectCode == selectedSubjCode }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = selectedSubjCode == null,
                        onClick = { onSelectSubjCode(null) },
                        label = { Text("All Subjects") }
                    )
                }
                items(subjects) { s ->
                    FilterChip(
                        selected = selectedSubjCode == s.subjectCode,
                        onClick = { onSelectSubjCode(if (selectedSubjCode == s.subjectCode) null else s.subjectCode) },
                        label = { Text(s.subjectCode) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.VideoLibrary, null, tint = IndigoPrimary, modifier = Modifier.size(36.dp))
                        Text("No Lectures Added Yet", fontWeight = FontWeight.Bold)
                        Text(
                            "Tap the '+' button below to add video lectures (YouTube/MP4) with companion PDF notes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filtered) { lec ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                Text(
                                    text = "${lec.subjectCode} • Unit ${lec.unitNumber}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Row {
                                IconButton(onClick = { onEditLecture(lec) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Lecture", tint = IndigoPrimary)
                                }
                                IconButton(onClick = { onDeleteLecture(lec.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Lecture", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        Text(lec.topicTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("Channel: ${lec.channelName} • Duration: ${lec.duration} • ${lec.language}", style = MaterialTheme.typography.bodySmall)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (lec.videoUrl.isNotBlank()) {
                                Button(
                                    onClick = { onOpenUrl(lec.videoUrl) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Open Video", fontSize = 11.sp, color = Color.White)
                                }
                            }
                            if (lec.pdfNotesUrl.isNotBlank()) {
                                FilledTonalButton(
                                    onClick = { onOpenUrl(lec.pdfNotesUrl) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Companion PDF", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

// -------------------------------------------------------------
// TAB 3: PYQS ADMIN TAB
// -------------------------------------------------------------
@Composable
private fun PyqsAdminTab(
    pyqs: List<PyqItem>,
    subjects: List<SyllabusSubject>,
    selectedSubjCode: String?,
    onSelectSubjCode: (String?) -> Unit,
    onEditPyq: (PyqItem) -> Unit,
    onDeletePyq: (Long) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val filtered = if (selectedSubjCode == null) pyqs else pyqs.filter { it.subjectCode == selectedSubjCode }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = selectedSubjCode == null,
                        onClick = { onSelectSubjCode(null) },
                        label = { Text("All Subjects") }
                    )
                }
                items(subjects) { s ->
                    FilterChip(
                        selected = selectedSubjCode == s.subjectCode,
                        onClick = { onSelectSubjCode(if (selectedSubjCode == s.subjectCode) null else s.subjectCode) },
                        label = { Text(s.subjectCode) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Quiz, null, tint = IndigoPrimary, modifier = Modifier.size(36.dp))
                        Text("No PYQs Uploaded Yet", fontWeight = FontWeight.Bold)
                        Text(
                            "Tap the '+' button below to add previous year question papers and solution PDFs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filtered) { p ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                Text(
                                    text = "${p.subjectCode} • ${p.year} (${p.section})",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Row {
                                IconButton(onClick = { onEditPyq(p) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit PYQ", tint = IndigoPrimary)
                                }
                                IconButton(onClick = { onDeletePyq(p.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete PYQ", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        Text(p.questionText, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (p.pdfUrl.isNotBlank()) {
                                FilledTonalButton(
                                    onClick = { onOpenUrl(p.pdfUrl) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Paper PDF", fontSize = 11.sp)
                                }
                            }
                            if (p.solutionPdfUrl.isNotBlank()) {
                                FilledTonalButton(
                                    onClick = { onOpenUrl(p.solutionPdfUrl) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Icon(Icons.Default.Description, null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Solution PDF", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

// -------------------------------------------------------------
// TAB 4: CLOUD SYNC & DATA CONTROL
// -------------------------------------------------------------
@Composable
private fun CloudSyncAdminTab(
    cloudSyncStatus: String,
    isCloudSyncing: Boolean,
    subjectsCount: Int,
    unitsCount: Int,
    notesCount: Int,
    lecturesCount: Int,
    pyqsCount: Int,
    onPushAll: () -> Unit,
    onWipeRequest: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.CloudSync, null, tint = IndigoPrimary)
                    Text("Cloud Firestore Synchronization", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                Text("Status: $cloudSyncStatus", style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider()
                Text("Local Database Inventory:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                Text("• $subjectsCount Subjects ($unitsCount Units)")
                Text("• $notesCount Study Notes")
                Text("• $lecturesCount Video Lectures")
                Text("• $pyqsCount Previous Year Questions")

                Button(
                    onClick = onPushAll,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isCloudSyncing
                ) {
                    Icon(Icons.Default.CloudUpload, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isCloudSyncing) "Pushing to Cloud..." else "Push All Local Content to Cloud")
                }
            }
        }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.DeleteSweep, null, tint = MaterialTheme.colorScheme.error)
                    Text("Clean / Reset Curriculum Data", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error))
                }
                Text(
                    "Remove all pre-delivered or test data to start fresh. You can then add new syllabus, notes, lectures, and PYQs with custom PDF and video links.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedButton(
                    onClick = onWipeRequest,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteForever, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Wipe All Curriculum Data")
                }
            }
        }
    }
}

// -------------------------------------------------------------
// DIALOG: SUBJECT EDITOR (WITH PDF & VIDEO URLS)
// -------------------------------------------------------------
@Composable
private fun SubjectEditorDialog(
    initialSubject: SyllabusSubject?,
    onDismiss: () -> Unit,
    onSave: (SyllabusSubject) -> Unit
) {
    var subjectCode by remember { mutableStateOf(initialSubject?.subjectCode ?: "") }
    var subjectName by remember { mutableStateOf(initialSubject?.subjectName ?: "") }
    var branchCode by remember { mutableStateOf(initialSubject?.branchCode ?: "CSE") }
    var semester by remember { mutableStateOf(initialSubject?.semester?.toString() ?: "5") }
    var credits by remember { mutableStateOf(initialSubject?.credits?.toString() ?: "4") }
    var category by remember { mutableStateOf(initialSubject?.category ?: "PCC - Professional Core Course") }
    var referenceBooks by remember { mutableStateOf(initialSubject?.referenceBooks ?: "") }
    var pdfUrl by remember { mutableStateOf(initialSubject?.pdfUrl ?: "") }
    var videoUrl by remember { mutableStateOf(initialSubject?.videoUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialSubject == null) "Add Subject (PDF/Video)" else "Edit Subject") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = subjectCode,
                    onValueChange = { subjectCode = it },
                    label = { Text("Subject Code (e.g. KCS-501)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Subject Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = branchCode,
                        onValueChange = { branchCode = it },
                        label = { Text("Branch (CSE/IT/etc)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = semester,
                        onValueChange = { semester = it },
                        label = { Text("Semester (1-8)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = credits,
                        onValueChange = { credits = it },
                        label = { Text("Credits") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        modifier = Modifier.weight(1.5f)
                    )
                }
                OutlinedTextField(
                    value = pdfUrl,
                    onValueChange = { pdfUrl = it },
                    label = { Text("📄 Official Syllabus PDF URL / Link") },
                    placeholder = { Text("https://example.com/syllabus.pdf") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("🎥 Course Video Playlist / Intro URL") },
                    placeholder = { Text("https://youtube.com/playlist?list=...") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = referenceBooks,
                    onValueChange = { referenceBooks = it },
                    label = { Text("Reference Textbooks") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val semInt = semester.toIntOrNull() ?: 5
                    val credInt = credits.toIntOrNull() ?: 4
                    val generatedId = initialSubject?.id ?: "${branchCode}_SEM${semInt}_${subjectCode.replace("-", "").replace(" ", "")}"
                    val updated = SyllabusSubject(
                        id = generatedId,
                        branch = branchCode,
                        branchCode = branchCode,
                        semester = semInt,
                        subjectName = subjectName,
                        subjectCode = subjectCode,
                        credits = credInt,
                        category = category,
                        referenceBooks = referenceBooks,
                        isVerified = true,
                        readinessScore = initialSubject?.readinessScore ?: 70,
                        pdfUrl = pdfUrl,
                        videoUrl = videoUrl
                    )
                    onSave(updated)
                },
                enabled = subjectCode.isNotBlank() && subjectName.isNotBlank()
            ) {
                Text("Save Subject")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// -------------------------------------------------------------
// DIALOG: UNITS MANAGER (WITH PDF & VIDEO URLS FOR UNITS)
// -------------------------------------------------------------
@Composable
private fun UnitsManagerDialog(
    subject: SyllabusSubject,
    units: List<SyllabusUnit>,
    onDismiss: () -> Unit,
    onSaveUnits: (List<SyllabusUnit>) -> Unit
) {
    var unitList by remember { mutableStateOf(units.toMutableList()) }
    var editingUnitIndex by remember { mutableStateOf<Int?>(null) }

    // State for editing a unit
    var uNumber by remember { mutableStateOf(1) }
    var uTitle by remember { mutableStateOf("") }
    var uTopics by remember { mutableStateOf("") }
    var uPdfUrl by remember { mutableStateOf("") }
    var uVideoUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Units for ${subject.subjectCode}") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (editingUnitIndex == null) {
                    Text(
                        text = "Subject: ${subject.subjectName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    unitList.forEachIndexed { idx, u ->
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Unit ${u.unitNumber}: ${u.unitTitle}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text(u.topics, maxLines = 1, style = MaterialTheme.typography.bodySmall)
                                }
                                Row {
                                    IconButton(onClick = {
                                        editingUnitIndex = idx
                                        uNumber = u.unitNumber
                                        uTitle = u.unitTitle
                                        uTopics = u.topics
                                        uPdfUrl = u.pdfUrl
                                        uVideoUrl = u.videoUrl
                                    }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Edit, null, tint = IndigoPrimary, modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(onClick = {
                                        unitList = unitList.toMutableList().also { it.removeAt(idx) }
                                    }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            editingUnitIndex = -1 // new
                            uNumber = (unitList.maxOfOrNull { it.unitNumber } ?: 0) + 1
                            uTitle = ""
                            uTopics = ""
                            uPdfUrl = ""
                            uVideoUrl = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(4.dp))
                        Text("Add Unit")
                    }
                } else {
                    // Editing unit form
                    Text(
                        text = if (editingUnitIndex == -1) "Add Unit Details" else "Edit Unit $uNumber",
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = uNumber.toString(),
                        onValueChange = { uNumber = it.toIntOrNull() ?: 1 },
                        label = { Text("Unit Number (1-5)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uTitle,
                        onValueChange = { uTitle = it },
                        label = { Text("Unit Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uTopics,
                        onValueChange = { uTopics = it },
                        label = { Text("Unit Topics (Comma/Bullet separated)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                    OutlinedTextField(
                        value = uPdfUrl,
                        onValueChange = { uPdfUrl = it },
                        label = { Text("📄 Unit PDF Notes URL") },
                        placeholder = { Text("https://.../unit_notes.pdf") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uVideoUrl,
                        onValueChange = { uVideoUrl = it },
                        label = { Text("🎥 Unit Video Lecture URL") },
                        placeholder = { Text("https://youtube.com/watch?v=...") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { editingUnitIndex = null }, modifier = Modifier.weight(1f)) {
                            Text("Back")
                        }
                        Button(
                            onClick = {
                                val unitId = "${subject.id}_U$uNumber"
                                val newUnit = SyllabusUnit(
                                    id = unitId,
                                    subjectId = subject.id,
                                    subjectCode = subject.subjectCode,
                                    unitNumber = uNumber,
                                    unitTitle = uTitle,
                                    topics = uTopics,
                                    status = "Not Started",
                                    weightageMarks = 20,
                                    pdfUrl = uPdfUrl,
                                    videoUrl = uVideoUrl
                                )
                                val currentMutable = unitList.toMutableList()
                                if (editingUnitIndex == -1) {
                                    currentMutable.add(newUnit)
                                } else {
                                    currentMutable[editingUnitIndex!!] = newUnit
                                }
                                unitList = currentMutable
                                editingUnitIndex = null
                            },
                            enabled = uTitle.isNotBlank(),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Done")
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (editingUnitIndex == null) {
                Button(onClick = { onSaveUnits(unitList) }) {
                    Text("Save All Units")
                }
            }
        },
        dismissButton = {
            if (editingUnitIndex == null) {
                OutlinedButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

// -------------------------------------------------------------
// DIALOG: NOTE EDITOR (WITH PDF & VIDEO URLS)
// -------------------------------------------------------------
@Composable
private fun NoteEditorDialog(
    initialNote: StudyNote?,
    subjects: List<SyllabusSubject>,
    onDismiss: () -> Unit,
    onSave: (StudyNote) -> Unit
) {
    var subjectCode by remember { mutableStateOf(initialNote?.subjectCode ?: (subjects.firstOrNull()?.subjectCode ?: "KCS-501")) }
    var unitNumber by remember { mutableStateOf(initialNote?.unitNumber?.toString() ?: "1") }
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var summary by remember { mutableStateOf(initialNote?.summary ?: "") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }
    var noteType by remember { mutableStateOf(initialNote?.noteType ?: "Quantum Quick Revision") }
    var author by remember { mutableStateOf(initialNote?.author ?: "Academic Faculty") }
    var pdfUrl by remember { mutableStateOf(initialNote?.pdfUrl ?: "") }
    var videoUrl by remember { mutableStateOf(initialNote?.videoUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialNote == null) "Add Note (PDF/Video)" else "Edit Note") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subjectCode,
                        onValueChange = { subjectCode = it },
                        label = { Text("Subject Code") },
                        modifier = Modifier.weight(1.5f)
                    )
                    OutlinedTextField(
                        value = unitNumber,
                        onValueChange = { unitNumber = it },
                        label = { Text("Unit (1-5)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Note Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pdfUrl,
                    onValueChange = { pdfUrl = it },
                    label = { Text("📄 PDF Document URL / File Link") },
                    placeholder = { Text("https://example.com/notes.pdf") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("🎥 Video Lecture / Walkthrough URL") },
                    placeholder = { Text("https://youtube.com/watch?v=...") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteType,
                    onValueChange = { noteType = it },
                    label = { Text("Note Type (Quantum / Formula / Summary)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Author / Faculty") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Summary Key Points") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Detailed Revision Content") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 6
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val matchingSubj = subjects.find { it.subjectCode == subjectCode }
                    val subjName = matchingSubj?.subjectName ?: subjectCode
                    val uInt = unitNumber.toIntOrNull() ?: 1
                    val note = StudyNote(
                        id = initialNote?.id ?: 0L,
                        subjectCode = subjectCode,
                        subjectName = subjName,
                        unitNumber = uInt,
                        title = title,
                        summary = summary,
                        content = content,
                        isBookmarked = initialNote?.isBookmarked ?: false,
                        isCompleted = initialNote?.isCompleted ?: false,
                        noteType = noteType,
                        author = author,
                        pdfFileName = "${subjectCode}_Unit${uInt}_Notes.pdf",
                        pdfUrl = pdfUrl,
                        videoUrl = videoUrl
                    )
                    onSave(note)
                },
                enabled = title.isNotBlank()
            ) {
                Text("Save Note")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// -------------------------------------------------------------
// DIALOG: LECTURE EDITOR (WITH VIDEO & PDF NOTES URLS)
// -------------------------------------------------------------
@Composable
private fun LectureEditorDialog(
    initialLecture: LectureItem?,
    subjects: List<SyllabusSubject>,
    onDismiss: () -> Unit,
    onSave: (LectureItem) -> Unit
) {
    var subjectCode by remember { mutableStateOf(initialLecture?.subjectCode ?: (subjects.firstOrNull()?.subjectCode ?: "KCS-501")) }
    var unitNumber by remember { mutableStateOf(initialLecture?.unitNumber?.toString() ?: "1") }
    var topicTitle by remember { mutableStateOf(initialLecture?.topicTitle ?: "") }
    var channelName by remember { mutableStateOf(initialLecture?.channelName ?: "Academic Faculty") }
    var videoUrl by remember { mutableStateOf(initialLecture?.videoUrl ?: "") }
    var duration by remember { mutableStateOf(initialLecture?.duration ?: "35 mins") }
    var language by remember { mutableStateOf(initialLecture?.language ?: "Hindi") }
    var pdfNotesUrl by remember { mutableStateOf(initialLecture?.pdfNotesUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialLecture == null) "Add Lecture (Video/PDF)" else "Edit Lecture") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subjectCode,
                        onValueChange = { subjectCode = it },
                        label = { Text("Subject Code") },
                        modifier = Modifier.weight(1.5f)
                    )
                    OutlinedTextField(
                        value = unitNumber,
                        onValueChange = { unitNumber = it },
                        label = { Text("Unit (1-5)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = topicTitle,
                    onValueChange = { topicTitle = it },
                    label = { Text("Topic / Lecture Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("🎥 Video URL (YouTube / MP4 / Drive)") },
                    placeholder = { Text("https://youtube.com/watch?v=...") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pdfNotesUrl,
                    onValueChange = { pdfNotesUrl = it },
                    label = { Text("📄 Companion PDF Notes URL") },
                    placeholder = { Text("https://.../lecture_slides.pdf") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = channelName,
                    onValueChange = { channelName = it },
                    label = { Text("Faculty / Channel Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        label = { Text("Duration (e.g. 35 mins)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = language,
                        onValueChange = { language = it },
                        label = { Text("Language (Hindi/English)") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val matchingSubj = subjects.find { it.subjectCode == subjectCode }
                    val subjName = matchingSubj?.subjectName ?: subjectCode
                    val uInt = unitNumber.toIntOrNull() ?: 1
                    val lecture = LectureItem(
                        id = initialLecture?.id ?: 0L,
                        subjectCode = subjectCode,
                        subjectName = subjName,
                        unitNumber = uInt,
                        topicTitle = topicTitle,
                        channelName = channelName,
                        videoUrl = videoUrl,
                        duration = duration,
                        language = language,
                        isWatched = initialLecture?.isWatched ?: false,
                        isWatchLater = initialLecture?.isWatchLater ?: false,
                        pdfNotesUrl = pdfNotesUrl
                    )
                    onSave(lecture)
                },
                enabled = topicTitle.isNotBlank() && videoUrl.isNotBlank()
            ) {
                Text("Save Lecture")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// -------------------------------------------------------------
// DIALOG: PYQ EDITOR (WITH QUESTION & SOLUTION PDF URLS)
// -------------------------------------------------------------
@Composable
private fun PyqEditorDialog(
    initialPyq: PyqItem?,
    subjects: List<SyllabusSubject>,
    onDismiss: () -> Unit,
    onSave: (PyqItem) -> Unit
) {
    var subjectCode by remember { mutableStateOf(initialPyq?.subjectCode ?: (subjects.firstOrNull()?.subjectCode ?: "KCS-501")) }
    var year by remember { mutableStateOf(initialPyq?.year?.toString() ?: "2024") }
    var semester by remember { mutableStateOf(initialPyq?.semester?.toString() ?: "5") }
    var unitNumber by remember { mutableStateOf(initialPyq?.unitNumber?.toString() ?: "1") }
    var section by remember { mutableStateOf(initialPyq?.section ?: "Section B (7 Marks)") }
    var questionText by remember { mutableStateOf(initialPyq?.questionText ?: "") }
    var marks by remember { mutableStateOf(initialPyq?.marks?.toString() ?: "7") }
    var solution by remember { mutableStateOf(initialPyq?.solution ?: "") }
    var pdfUrl by remember { mutableStateOf(initialPyq?.pdfUrl ?: "") }
    var solutionPdfUrl by remember { mutableStateOf(initialPyq?.solutionPdfUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialPyq == null) "Add PYQ (PDF Paper)" else "Edit PYQ") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subjectCode,
                        onValueChange = { subjectCode = it },
                        label = { Text("Subject") },
                        modifier = Modifier.weight(1.5f)
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("Exam Year") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = unitNumber,
                        onValueChange = { unitNumber = it },
                        label = { Text("Unit") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = marks,
                        onValueChange = { marks = it },
                        label = { Text("Marks") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = section,
                        onValueChange = { section = it },
                        label = { Text("Section") },
                        modifier = Modifier.weight(2f)
                    )
                }
                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    label = { Text("Question Statement") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                OutlinedTextField(
                    value = pdfUrl,
                    onValueChange = { pdfUrl = it },
                    label = { Text("📄 Official Question Paper PDF URL") },
                    placeholder = { Text("https://.../paper_2024.pdf") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = solutionPdfUrl,
                    onValueChange = { solutionPdfUrl = it },
                    label = { Text("📄 Official Solution PDF URL") },
                    placeholder = { Text("https://.../solutions_2024.pdf") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = solution,
                    onValueChange = { solution = it },
                    label = { Text("Step-by-Step Text Solution") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 5
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val matchingSubj = subjects.find { it.subjectCode == subjectCode }
                    val subjName = matchingSubj?.subjectName ?: subjectCode
                    val pyq = PyqItem(
                        id = initialPyq?.id ?: 0L,
                        subjectCode = subjectCode,
                        subjectName = subjName,
                        semester = semester.toIntOrNull() ?: 5,
                        year = year.toIntOrNull() ?: 2024,
                        examSession = initialPyq?.examSession ?: "Regular End Sem",
                        unitNumber = unitNumber.toIntOrNull() ?: 1,
                        section = section,
                        questionText = questionText,
                        marks = marks.toIntOrNull() ?: 7,
                        difficulty = initialPyq?.difficulty ?: "Medium",
                        solution = solution,
                        frequencyNote = "AKTU Board Question",
                        isAttempted = initialPyq?.isAttempted ?: false,
                        userScore = initialPyq?.userScore ?: 0,
                        isBookmarked = initialPyq?.isBookmarked ?: false,
                        pdfUrl = pdfUrl,
                        solutionPdfUrl = solutionPdfUrl
                    )
                    onSave(pyq)
                },
                enabled = questionText.isNotBlank()
            ) {
                Text("Save PYQ")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
