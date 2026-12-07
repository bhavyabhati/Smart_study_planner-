package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudentProfile
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: StudentProfile?,
    onSaveProfile: (StudentProfile) -> Unit,
    onLogout: () -> Unit = {}
) {
    var fullName by remember(profile) { mutableStateOf(profile?.fullName ?: "") }
    var email by remember(profile) { mutableStateOf(profile?.email ?: "") }
    var collegeName by remember(profile) { mutableStateOf(profile?.collegeName ?: "") }
    var rollNo by remember(profile) { mutableStateOf(profile?.rollNumber ?: "") }
    var branch by remember(profile) { mutableStateOf(profile?.branch ?: "Computer Science & Engineering") }
    var branchCode by remember(profile) { mutableStateOf(profile?.branchCode ?: "CSE") }
    var semester by remember(profile) { mutableStateOf(profile?.semester ?: 5) }
    var studyHours by remember(profile) { mutableStateOf(profile?.dailyStudyHours ?: 4.5f) }
    var preferredSlot by remember(profile) { mutableStateOf(profile?.preferredStudyTime ?: "Evening (6:00 PM - 10:30 PM)") }
    var targetCgpa by remember(profile) { mutableStateOf(profile?.targetCgpa ?: 8.8f) }
    var placementGoal by remember(profile) { mutableStateOf(profile?.placementGoal ?: "Product Software Engineer (SDE / FAANG)") }
    var isAdmin by remember(profile) { mutableStateOf(profile?.isAdmin ?: false) }

    var isSavedSnackbar by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Avatar & Header Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(IndigoPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = fullName.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )

                    Text(
                        text = "$branch • Semester $semester",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onPrimaryContainer)
                    )

                    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primary) {
                        Text(
                            text = "AKTU Session 2026–2027",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Student Info Fields
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Academic Credentials & College",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_email_input")
                    )

                    OutlinedTextField(
                        value = collegeName,
                        onValueChange = { collegeName = it },
                        label = { Text("AKTU Affiliated College Name") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_college_input")
                    )

                    OutlinedTextField(
                        value = rollNo,
                        onValueChange = { rollNo = it },
                        label = { Text("University Roll Number") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_roll_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = branchCode,
                            onValueChange = { branchCode = it },
                            label = { Text("Branch Code (e.g. CSE)") },
                            modifier = Modifier.weight(1f).testTag("profile_branch_input")
                        )

                        OutlinedTextField(
                            value = semester.toString(),
                            onValueChange = { semester = it.toIntOrNull() ?: 5 },
                            label = { Text("Semester (1-8)") },
                            modifier = Modifier.weight(1f).testTag("profile_semester_input")
                        )
                    }
                }
            }
        }

        // Study Goals & Hours
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Study Goals & Timetable Preferences",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Text(
                        text = "Daily Available Study Hours: ${String.format("%.1f", studyHours)} hours",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                    )

                    Slider(
                        value = studyHours,
                        onValueChange = { studyHours = it },
                        valueRange = 1f..10f,
                        steps = 17,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = preferredSlot,
                        onValueChange = { preferredSlot = it },
                        label = { Text("Preferred Study Time Slot") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = targetCgpa.toString(),
                        onValueChange = { targetCgpa = it.toFloatOrNull() ?: 8.5f },
                        label = { Text("Target CGPA (e.g. 8.8)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = placementGoal,
                        onValueChange = { placementGoal = it },
                        label = { Text("Career / Placement Goal") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    val isOfficialAdminAccount = email.trim().equals("bhavyabhati0001@gmail.com", ignoreCase = true)

                    if (isOfficialAdminAccount) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFEF3C7),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Official Admin Account",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = Color(0xFF92400E),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "Authorized to modify syllabus & notes for all students.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Color(0xFF92400E),
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                                Switch(checked = isAdmin, onCheckedChange = { isAdmin = it })
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "Account Role: Student",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "Administrator controls are restricted exclusively to authorized administrator accounts.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Save Button
        item {
            Button(
                onClick = {
                    val updated = (profile ?: StudentProfile()).copy(
                        fullName = fullName,
                        email = email,
                        collegeName = collegeName,
                        rollNumber = rollNo,
                        branch = branch,
                        branchCode = branchCode,
                        semester = semester,
                        dailyStudyHours = studyHours,
                        preferredStudyTime = preferredSlot,
                        targetCgpa = targetCgpa,
                        placementGoal = placementGoal,
                        isAdmin = isAdmin
                    )
                    onSaveProfile(updated)
                    isSavedSnackbar = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_profile_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Save Profile & Academic Preferences", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_logout_btn"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444))
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Switch Role / Logout", fontWeight = FontWeight.Bold)
            }

            if (isSavedSnackbar) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SuccessGreen.copy(alpha = 0.15f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✓ Profile & AKTU 2026–2027 curriculum settings saved successfully!",
                        color = SuccessGreen,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}
