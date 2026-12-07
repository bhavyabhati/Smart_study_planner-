package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.StudentProfile
import com.example.data.model.SyllabusSubject
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.StudyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContent()
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: StudyViewModel = viewModel()) {
    var currentScreen by remember { mutableStateOf(AppScreen.DASHBOARD) }
    var showGlobalSearch by remember { mutableStateOf(false) }
    var pendingAdminLoginTab by remember { mutableStateOf(false) }
    var showAdminAccessRestrictedDialog by remember { mutableStateOf(false) }

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val subjects by viewModel.allSubjects.collectAsStateWithLifecycle()
    val units by viewModel.allUnits.collectAsStateWithLifecycle()
    val notes by viewModel.allNotes.collectAsStateWithLifecycle()
    val pyqs by viewModel.allPyqs.collectAsStateWithLifecycle()
    val lectures by viewModel.allLectures.collectAsStateWithLifecycle()
    val timetable by viewModel.timetable.collectAsStateWithLifecycle()
    val assignments by viewModel.assignments.collectAsStateWithLifecycle()
    val placementProblems by viewModel.placementProblems.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()

    val selectedBranchCode by viewModel.selectedBranchCode.collectAsStateWithLifecycle()
    val selectedSemester by viewModel.selectedSemester.collectAsStateWithLifecycle()
    val selectedSubject by viewModel.selectedSubject.collectAsStateWithLifecycle()
    val tutorMode by viewModel.tutorMode.collectAsStateWithLifecycle()
    val isGeneratingAi by viewModel.isGeneratingAi.collectAsStateWithLifecycle()
    val isCloudSyncing by viewModel.isCloudSyncing.collectAsStateWithLifecycle()
    val lastSyncStatus by viewModel.lastSyncStatus.collectAsStateWithLifecycle()

    val isUserLoggedIn = profile?.isLoggedIn == true
    val isOfficialAdmin = profile?.isAdmin == true &&
        profile?.email?.trim().equals("bhavyabhati0001@gmail.com", ignoreCase = true)

    if (!isUserLoggedIn) {
        LoginScreen(
            currentProfile = profile,
            initialRoleTab = if (pendingAdminLoginTab) 1 else 0,
            onLoginSuccess = { updatedProfile, isAdmin ->
                viewModel.updateProfile(updatedProfile.copy(isLoggedIn = true, isAdmin = isAdmin))
                currentScreen = if (isAdmin) AppScreen.ADMIN else AppScreen.DASHBOARD
                pendingAdminLoginTab = false
            }
        )
        return
    }

    // Protect Admin Screen from unauthorized student navigation
    if (currentScreen == AppScreen.ADMIN && !isOfficialAdmin) {
        currentScreen = AppScreen.DASHBOARD
        showAdminAccessRestrictedDialog = true
    }

    // Back handling: pop back to Dashboard if in secondary screens
    BackHandler(enabled = currentScreen != AppScreen.DASHBOARD) {
        currentScreen = AppScreen.DASHBOARD
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isTablet) {
                AppNavigationRail(
                    currentScreen = currentScreen,
                    onNavigate = { currentScreen = it }
                )
            }

            Scaffold(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                topBar = {
                    AppTopBar(
                        title = when (currentScreen) {
                            AppScreen.DASHBOARD -> "AKTU StudyAI"
                            AppScreen.SYLLABUS -> "AKTU Syllabus"
                            AppScreen.NOTES -> "Subject Notes"
                            AppScreen.PYQS -> "Past Papers"
                            AppScreen.LECTURES -> "Video Lectures"
                            AppScreen.AI_TUTOR -> "Smart AI Tutor"
                            AppScreen.TIMETABLE -> "Study Timetable"
                            AppScreen.TRACKER -> "Exam Readiness"
                            AppScreen.PLACEMENT -> "Coding & Placement"
                            AppScreen.LABS -> "Labs & Assignments"
                            AppScreen.ADMIN -> "Admin Control"
                            AppScreen.PROFILE -> "Student Profile"
                        },
                        studentName = profile?.fullName ?: "Student",
                        streakCount = profile?.currentStreak ?: 0,
                        isAdmin = profile?.isAdmin ?: false,
                        onProfileClick = { currentScreen = AppScreen.PROFILE },
                        onAdminToggle = {
                            if (isOfficialAdmin) {
                                currentScreen = if (currentScreen == AppScreen.ADMIN) AppScreen.DASHBOARD else AppScreen.ADMIN
                            } else {
                                showAdminAccessRestrictedDialog = true
                            }
                        },
                        onSearchClick = { showGlobalSearch = true },
                        onLogout = {
                            viewModel.updateProfile((profile ?: StudentProfile()).copy(isLoggedIn = false))
                        }
                    )
                },
                bottomBar = {
                    if (!isTablet) {
                        AppBottomNavigation(
                            currentScreen = currentScreen,
                            onNavigate = { currentScreen = it }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentScreen) {
                        AppScreen.DASHBOARD -> {
                            DashboardScreen(
                                profile = profile,
                                subjects = subjects,
                                timetable = timetable,
                                assignments = assignments,
                                onNavigate = { currentScreen = it },
                                onToggleSlot = { slotId, current ->
                                    viewModel.toggleTimetableSlot(slotId, current)
                                },
                                onSubjectClick = { subj ->
                                    viewModel.selectSubject(subj)
                                    currentScreen = AppScreen.SYLLABUS
                                },
                                onLogout = {
                                    viewModel.updateProfile((profile ?: StudentProfile()).copy(isLoggedIn = false))
                                }
                            )
                        }

                        AppScreen.SYLLABUS -> {
                            SyllabusScreen(
                                subjects = subjects,
                                units = units,
                                selectedBranchCode = selectedBranchCode,
                                selectedSemester = selectedSemester,
                                onBranchChange = { viewModel.setBranch(it) },
                                onSemesterChange = { viewModel.setSemester(it) },
                                onUpdateUnitStatus = { id, st -> viewModel.updateUnitStatus(id, st) },
                                onNavigate = { currentScreen = it },
                                onSelectSubjectForTutor = { subj ->
                                    viewModel.selectSubject(subj)
                                }
                            )
                        }

                        AppScreen.NOTES -> {
                            NotesScreen(
                                notes = notes,
                                subjects = subjects,
                                onToggleBookmark = { id, current -> viewModel.toggleBookmarkNote(id, current) },
                                onToggleComplete = { id, current -> viewModel.toggleCompleteNote(id, current) },
                                onAddNote = { viewModel.addNote(it) }
                            )
                        }

                        AppScreen.PYQS -> {
                            PyqScreen(
                                pyqs = pyqs,
                                subjects = subjects,
                                onRecordAttempt = { id, score -> viewModel.recordPyqAttempt(id, score) },
                                onAddPyq = { viewModel.addPyq(it) }
                            )
                        }

                        AppScreen.LECTURES -> {
                            LecturesScreen(
                                lectures = lectures,
                                subjects = subjects,
                                onToggleWatched = { id, current -> viewModel.toggleWatchedLecture(id, current) },
                                onToggleWatchLater = { id, current -> viewModel.toggleWatchLaterLecture(id, current) }
                            )
                        }

                        AppScreen.AI_TUTOR -> {
                            AiTutorScreen(
                                messages = chatMessages,
                                subjects = subjects,
                                selectedSubject = selectedSubject,
                                activeMode = tutorMode,
                                isGenerating = isGeneratingAi,
                                onModeChange = { viewModel.setTutorMode(it) },
                                onSubjectChange = { viewModel.selectSubject(it) },
                                onSendMessage = { viewModel.askAiTutor(it) },
                                onClearChat = { viewModel.clearChat() }
                            )
                        }

                        AppScreen.TIMETABLE -> {
                            TimetableScreen(
                                timetable = timetable,
                                profile = profile,
                                subjects = subjects,
                                onToggleSlot = { id, current -> viewModel.toggleTimetableSlot(id, current) },
                                onRegenerate = { viewModel.regenerateTimetable() },
                                onAddSlot = { viewModel.addTimetableSlot(it) }
                            )
                        }

                        AppScreen.TRACKER -> {
                            TrackerScreen(
                                subjects = subjects,
                                units = units,
                                onUpdateUnitStatus = { id, st -> viewModel.updateUnitStatus(id, st) }
                            )
                        }

                        AppScreen.PLACEMENT -> {
                            PlacementScreen(
                                problems = placementProblems,
                                onUpdateStatus = { prob, st -> viewModel.updatePlacementProblemStatus(prob, st) }
                            )
                        }

                        AppScreen.LABS -> {
                            LabAssignmentScreen(
                                assignments = assignments,
                                subjects = subjects,
                                onToggleStatus = { viewModel.toggleAssignmentStatus(it) },
                                onDelete = { viewModel.deleteAssignment(it) },
                                onAddAssignment = { viewModel.addAssignment(it) }
                            )
                        }

                        AppScreen.ADMIN -> {
                            AdminScreen(
                                subjects = subjects,
                                units = units,
                                notes = notes,
                                lectures = lectures,
                                pyqs = pyqs,
                                cloudSyncStatus = lastSyncStatus,
                                isCloudSyncing = isCloudSyncing,
                                onPublishSubject = { subj, uList ->
                                    viewModel.adminPublishSubject(subj, uList)
                                },
                                onDeleteSubject = { subjId ->
                                    viewModel.adminDeleteSubject(subjId)
                                },
                                onPublishNote = { note ->
                                    viewModel.adminPublishOrEditNote(note)
                                },
                                onDeleteNote = { noteId ->
                                    viewModel.adminDeleteNote(noteId)
                                },
                                onPublishLecture = { lecture ->
                                    viewModel.adminPublishOrEditLecture(lecture)
                                },
                                onDeleteLecture = { lectureId ->
                                    viewModel.adminDeleteLecture(lectureId)
                                },
                                onPublishPyq = { pyq ->
                                    viewModel.adminPublishOrEditPyq(pyq)
                                },
                                onDeletePyq = { pyqId ->
                                    viewModel.adminDeletePyq(pyqId)
                                },
                                onWipeAllCurriculum = {
                                    viewModel.adminWipeAllCurriculum()
                                },
                                onPushAllToCloud = {
                                    viewModel.adminPushAllToCloud()
                                },
                                onNavigateToDashboard = {
                                    currentScreen = AppScreen.DASHBOARD
                                }
                            )
                        }

                        AppScreen.PROFILE -> {
                            ProfileScreen(
                                profile = profile,
                                onSaveProfile = { viewModel.updateProfile(it) },
                                onLogout = {
                                    viewModel.updateProfile((profile ?: StudentProfile()).copy(isLoggedIn = false))
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    GlobalSearchDialog(
        isOpen = showGlobalSearch,
        onDismiss = { showGlobalSearch = false },
        subjects = subjects,
        units = units,
        notes = notes,
        pyqs = pyqs,
        onSelectScreen = { screen ->
            currentScreen = screen
        }
    )

    if (showAdminAccessRestrictedDialog) {
        AlertDialog(
            onDismissRequest = { showAdminAccessRestrictedDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Administrator Access Restricted",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Text(
                    text = "The Admin Dashboard is strictly reserved for authorized university administrators to update syllabus and notes for all students.\n\nYou are currently signed in as a student.\n\nWould you like to switch to the Admin Login portal?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAdminAccessRestrictedDialog = false
                        pendingAdminLoginTab = true
                        viewModel.updateProfile((profile ?: StudentProfile()).copy(isLoggedIn = false))
                    }
                ) {
                    Text("Switch to Admin Login", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminAccessRestrictedDialog = false }) {
                    Text("Stay in Student Mode")
                }
            }
        )
    }
}
