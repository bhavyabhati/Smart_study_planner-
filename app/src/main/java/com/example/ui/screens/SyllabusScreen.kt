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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.model.SyllabusSubject
import com.example.data.model.SyllabusUnit
import com.example.ui.components.AppScreen
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(
    subjects: List<SyllabusSubject>,
    units: List<SyllabusUnit>,
    selectedBranchCode: String,
    selectedSemester: Int,
    onBranchChange: (String) -> Unit,
    onSemesterChange: (Int) -> Unit,
    onUpdateUnitStatus: (String, String) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onSelectSubjectForTutor: (SyllabusSubject) -> Unit
) {
    val context = LocalContext.current
    val branches = listOf("CSE", "IT", "AI/ML", "ECE", "EE", "ME", "CE")
    val semesters = (1..8).toList()

    var expandedSubjectId by remember { mutableStateOf<String?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }

    val filteredSubjects = subjects.filter {
        it.branchCode == selectedBranchCode && it.semester == selectedSemester
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("syllabus_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Session verification header
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verified",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AKTU 2026–2027 Approved Curriculum",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Academic Session 2026–2027 • Dr. A.P.J. Abdul Kalam Technical University, UP",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                        )
                    }

                    OutlinedButton(
                        onClick = { showImportDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("import_syllabus_btn")
                    ) {
                        Text("Verify PDF", fontSize = 11.sp)
                    }
                }
            }
        }

        // 2. Branch selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Engineering Branch",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(branches) { branch ->
                        val isSelected = selectedBranchCode == branch
                        FilterChip(
                            selected = isSelected,
                            onClick = { onBranchChange(branch) },
                            label = { Text(branch, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("branch_chip_$branch")
                        )
                    }
                }
            }
        }

        // 3. Semester selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Semester",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(semesters) { sem ->
                        val isSelected = selectedSemester == sem
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSemesterChange(sem) },
                            label = { Text("Sem $sem", fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IndigoPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("sem_chip_$sem")
                        )
                    }
                }
            }
        }

        // 4. Subjects List
        if (filteredSubjects.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "No Syllabus Uploaded Yet",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Curriculum documents for $selectedBranchCode Semester $selectedSemester have not been uploaded yet. Faculty / Admin will add syllabus with PDF & Video links.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredSubjects) { subject ->
                val isExpanded = expandedSubjectId == subject.id
                val subjectUnits = units.filter { it.subjectCode == subject.subjectCode }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("subject_card_${subject.subjectCode}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedSubjectId = if (isExpanded) null else subject.id
                                },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = subject.subjectCode,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SuccessGreenContainer
                                    ) {
                                        Text(
                                            text = "${subject.credits} Credits",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = SuccessGreen
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = subject.subjectName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = subject.category,
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }

                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle Subject"
                            )
                        }

                        // Subject PDF & Video quick links
                        if (subject.pdfUrl.isNotBlank() || subject.videoUrl.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (subject.pdfUrl.isNotBlank()) {
                                    FilledTonalButton(
                                        onClick = {
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(subject.pdfUrl)))
                                            } catch (_: Exception) {}
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Syllabus PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (subject.videoUrl.isNotBlank()) {
                                    FilledTonalButton(
                                        onClick = {
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(subject.videoUrl)))
                                            } catch (_: Exception) {}
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Icon(Icons.Default.VideoLibrary, null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Course Video", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Expanded unit details
                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                HorizontalDivider()

                                // Quick Resource Navigation
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    OutlinedButton(
                                        onClick = { onNavigate(AppScreen.NOTES) },
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Icon(Icons.Default.Description, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Notes", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { onNavigate(AppScreen.PYQS) },
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Icon(Icons.Default.Quiz, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("PYQs", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { onNavigate(AppScreen.LECTURES) },
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Icon(Icons.Default.PlayCircle, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Lectures", fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = {
                                            onSelectSubjectForTutor(subject)
                                            onNavigate(AppScreen.AI_TUTOR)
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Icon(Icons.Default.Psychology, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("AI Tutor", fontSize = 11.sp)
                                    }
                                }

                                Text(
                                    text = "Unit-Wise Syllabus (AKTU 5-Unit Pattern):",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )

                                subjectUnits.forEach { unit ->
                                    Card(
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Unit ${unit.unitNumber}: ${unit.unitTitle}",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    modifier = Modifier.weight(1f)
                                                )

                                                UnitStatusDropdown(
                                                    currentStatus = unit.status,
                                                    onStatusSelected = { newStatus ->
                                                        onUpdateUnitStatus(unit.id, newStatus)
                                                    }
                                                )
                                            }

                                            Text(
                                                text = unit.topics,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    lineHeight = 18.sp
                                                )
                                            )

                                            // Unit PDF and Video links
                                            if (unit.pdfUrl.isNotBlank() || unit.videoUrl.isNotBlank()) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                                                    if (unit.pdfUrl.isNotBlank()) {
                                                        FilledTonalButton(
                                                            onClick = {
                                                                try {
                                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(unit.pdfUrl)))
                                                                } catch (_: Exception) {}
                                                            },
                                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                            modifier = Modifier.height(28.dp)
                                                        ) {
                                                            Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(14.dp))
                                                            Spacer(Modifier.width(4.dp))
                                                            Text("Unit PDF", fontSize = 10.sp)
                                                        }
                                                    }
                                                    if (unit.videoUrl.isNotBlank()) {
                                                        FilledTonalButton(
                                                            onClick = {
                                                                try {
                                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(unit.videoUrl)))
                                                                } catch (_: Exception) {}
                                                            },
                                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                            modifier = Modifier.height(28.dp)
                                                        ) {
                                                            Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(14.dp))
                                                            Spacer(Modifier.width(4.dp))
                                                            Text("Unit Video", fontSize = 10.sp)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Recommended Textbooks
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "📚 Recommended Textbooks & References:",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = subject.referenceBooks,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("AKTU Curriculum Verification") },
            text = {
                Text(
                    "All subjects for the 2026–2027 academic session are verified against official AKTU University ordinances and curriculum circulars. You can upload an official syllabus notification PDF for administrator text extraction and verification review."
                )
            },
            confirmButton = {
                Button(onClick = { showImportDialog = false }) {
                    Text("Understood")
                }
            }
        )
    }
}

@Composable
fun UnitStatusDropdown(
    currentStatus: String,
    onStatusSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val statuses = listOf("Not Started", "Learning", "Needs Revision", "Completed", "Confident")

    Box {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = when (currentStatus) {
                "Confident" -> Color(0xFF10B981).copy(alpha = 0.2f)
                "Completed" -> Color(0xFF3B82F6).copy(alpha = 0.2f)
                "Learning" -> Color(0xFFF59E0B).copy(alpha = 0.2f)
                "Needs Revision" -> Color(0xFFEF4444).copy(alpha = 0.2f)
                else -> Color.Gray.copy(alpha = 0.15f)
            },
            modifier = Modifier.clickable { expanded = true }
        ) {
            Text(
                text = currentStatus,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            statuses.forEach { status ->
                DropdownMenuItem(
                    text = { Text(status) },
                    onClick = {
                        onStatusSelected(status)
                        expanded = false
                    }
                )
            }
        }
    }
}
