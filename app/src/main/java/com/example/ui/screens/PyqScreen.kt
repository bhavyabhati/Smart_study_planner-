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
import com.example.data.model.PyqItem
import com.example.data.model.SyllabusSubject
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PyqScreen(
    pyqs: List<PyqItem>,
    subjects: List<SyllabusSubject>,
    onRecordAttempt: (Long, Int) -> Unit,
    onAddPyq: (PyqItem) -> Unit
) {
    val context = LocalContext.current
    var selectedSubjectCode by remember { mutableStateOf<String?>(null) }
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var selectedUnit by remember { mutableStateOf<Int?>(null) }
    var selectedMarks by remember { mutableStateOf<Int?>(null) }
    var expandedSolutionId by remember { mutableStateOf<Long?>(null) }

    // Mock Practice Mode State
    var isPracticeMode by remember { mutableStateOf(false) }
    var practiceTimeRemaining by remember { mutableStateOf(600) } // 10 minutes
    var practiceQuestionIndex by remember { mutableStateOf(0) }
    var userPracticeAnswer by remember { mutableStateOf("") }
    var isPracticeCompleted by remember { mutableStateOf(false) }
    var showAddPyqDialog by remember { mutableStateOf(false) }

    val filteredPyqs = pyqs.filter { q ->
        (selectedSubjectCode == null || q.subjectCode == selectedSubjectCode) &&
        (selectedYear == null || q.year == selectedYear) &&
        (selectedUnit == null || q.unitNumber == selectedUnit) &&
        (selectedMarks == null || q.marks == selectedMarks)
    }

    // Practice timer tick
    LaunchedEffect(isPracticeMode, practiceTimeRemaining) {
        if (isPracticeMode && practiceTimeRemaining > 0 && !isPracticeCompleted) {
            delay(1000)
            practiceTimeRemaining -= 1
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (!isPracticeMode) {
                        isPracticeMode = true
                        practiceQuestionIndex = 0
                        practiceTimeRemaining = 600
                        isPracticeCompleted = false
                    } else {
                        isPracticeMode = false
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (isPracticeMode) Icons.Default.Close else Icons.Default.Timer,
                        contentDescription = "Practice"
                    )
                },
                text = { Text(if (isPracticeMode) "Exit Practice" else "Start Mock Test") },
                containerColor = if (isPracticeMode) Color(0xFFEF4444) else IndigoPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("practice_mode_fab")
            )
        }
    ) { padding ->
        if (isPracticeMode && filteredPyqs.isNotEmpty()) {
            // Mock Test Screen
            val currentQ = filteredPyqs.getOrNull(practiceQuestionIndex) ?: filteredPyqs.first()
            val mins = practiceTimeRemaining / 60
            val secs = practiceTimeRemaining % 60

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
                    .testTag("practice_mode_view"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "⏱️ Timed AKTU Mock Practice",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Question ${practiceQuestionIndex + 1} of ${filteredPyqs.size}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (practiceTimeRemaining < 120) Color(0xFFEF4444) else IndigoPrimary
                        ) {
                            Text(
                                text = String.format("%02d:%02d", mins, secs),
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                                Text(
                                    text = "${currentQ.subjectCode} • ${currentQ.section}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${currentQ.marks} Marks",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            )
                        }

                        Text(
                            text = currentQ.questionText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, lineHeight = 24.sp)
                        )

                        HorizontalDivider()

                        Text(
                            text = "Write your answer / solution steps:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        OutlinedTextField(
                            value = userPracticeAnswer,
                            onValueChange = { userPracticeAnswer = it },
                            placeholder = { Text("Write formulas, steps, or algorithm here...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .testTag("practice_answer_input"),
                            maxLines = 8
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (practiceQuestionIndex > 0) {
                                        practiceQuestionIndex -= 1
                                        userPracticeAnswer = ""
                                    }
                                },
                                enabled = practiceQuestionIndex > 0
                            ) {
                                Text("Previous")
                            }

                            Button(
                                onClick = {
                                    onRecordAttempt(currentQ.id, currentQ.marks)
                                    if (practiceQuestionIndex < filteredPyqs.size - 1) {
                                        practiceQuestionIndex += 1
                                        userPracticeAnswer = ""
                                    } else {
                                        isPracticeCompleted = true
                                    }
                                }
                            ) {
                                Text(if (practiceQuestionIndex == filteredPyqs.size - 1) "Finish Test" else "Submit & Next")
                            }
                        }

                        if (isPracticeCompleted) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SuccessGreenContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "🎉 Mock Test Complete!",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = SuccessGreen)
                                    )
                                    Text(
                                        text = "Your response has been saved. Review official step-by-step solutions below.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Standard PYQ Bank List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .testTag("pyq_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header with Add button
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "AKTU Previous Year Papers",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Verified papers from 2021 to 2025 examination sessions",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }

                        IconButton(onClick = { showAddPyqDialog = true }) {
                            Icon(Icons.Default.AddCircleOutline, contentDescription = "Add Question", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                // Filter Row 1: Subject
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Subject", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedSubjectCode == null,
                                    onClick = { selectedSubjectCode = null },
                                    label = { Text("All Subjects") }
                                )
                            }
                            items(subjects) { s ->
                                FilterChip(
                                    selected = selectedSubjectCode == s.subjectCode,
                                    onClick = { selectedSubjectCode = if (selectedSubjectCode == s.subjectCode) null else s.subjectCode },
                                    label = { Text(s.subjectCode) }
                                )
                            }
                        }
                    }
                }

                // Filter Row 2: Year & Marks
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Exam Year", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(2025, 2024, 2023, 2022).forEach { yr ->
                                    item {
                                        FilterChip(
                                            selected = selectedYear == yr,
                                            onClick = { selectedYear = if (selectedYear == yr) null else yr },
                                            label = { Text("$yr") }
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("Question Marks", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(2, 7, 10).forEach { m ->
                                    item {
                                        FilterChip(
                                            selected = selectedMarks == m,
                                            onClick = { selectedMarks = if (selectedMarks == m) null else m },
                                            label = { Text("${m}M") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // PYQ items
                if (filteredPyqs.isEmpty()) {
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
                                Icon(Icons.Default.Quiz, null, tint = IndigoPrimary, modifier = Modifier.size(36.dp))
                                Text("No PYQ Papers Uploaded Yet", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text("Faculty / Admin has not uploaded question papers yet. Papers will appear here with question paper and solution PDFs.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(filteredPyqs) { pyq ->
                        val isSolutionVisible = expandedSolutionId == pyq.id

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pyq_item_${pyq.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "${pyq.subjectCode} • ${pyq.year}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                ),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = "Unit ${pyq.unitNumber} • ${pyq.marks} Marks",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    if (pyq.isAttempted) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = SuccessGreenContainer) {
                                            Text(
                                                text = "Attempted ✓",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = SuccessGreen,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = pyq.questionText,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 22.sp
                                    )
                                )

                                // PDF Question Paper & Solution PDF buttons
                                if (pyq.pdfUrl.isNotBlank() || pyq.solutionPdfUrl.isNotBlank()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (pyq.pdfUrl.isNotBlank()) {
                                            FilledTonalButton(
                                                onClick = {
                                                    try {
                                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pyq.pdfUrl)))
                                                    } catch (_: Exception) {}
                                                },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Question Paper PDF", fontSize = 11.sp)
                                            }
                                        }
                                        if (pyq.solutionPdfUrl.isNotBlank()) {
                                            FilledTonalButton(
                                                onClick = {
                                                    try {
                                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pyq.solutionPdfUrl)))
                                                    } catch (_: Exception) {}
                                                },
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

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFFEF3C7)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.TrendingUp,
                                            contentDescription = "Repeated",
                                            tint = Color(0xFFD97706),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = pyq.frequencyNote,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = Color(0xFF92400E),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = {
                                            expandedSolutionId = if (isSolutionVisible) null else pyq.id
                                        }
                                    ) {
                                        Text(if (isSolutionVisible) "Hide Solution" else "View Model Solution →")
                                    }

                                    OutlinedButton(
                                        onClick = { onRecordAttempt(pyq.id, pyq.marks) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Mark Solved", fontSize = 11.sp)
                                    }
                                }

                                AnimatedVisibility(visible = isSolutionVisible) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "💡 Official Model Answer & Marking Points:",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            )
                                            Text(
                                                text = pyq.solution,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    lineHeight = 20.sp
                                                )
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
    }

    if (showAddPyqDialog) {
        var qText by remember { mutableStateOf("") }
        var qSolution by remember { mutableStateOf("") }
        var qMarks by remember { mutableStateOf(7) }
        var qYear by remember { mutableStateOf(2025) }
        var qUnit by remember { mutableStateOf(1) }
        var qSubj by remember { mutableStateOf(subjects.firstOrNull()?.subjectCode ?: "KCS-501") }

        AlertDialog(
            onDismissRequest = { showAddPyqDialog = false },
            title = { Text("Add Verified AKTU PYQ") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = qSubj,
                        onValueChange = { qSubj = it },
                        label = { Text("Subject Code") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = qYear.toString(),
                            onValueChange = { qYear = it.toIntOrNull() ?: 2025 },
                            label = { Text("Year") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = qMarks.toString(),
                            onValueChange = { qMarks = it.toIntOrNull() ?: 7 },
                            label = { Text("Marks") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = qText,
                        onValueChange = { qText = it },
                        label = { Text("Question Text") },
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                    )

                    OutlinedTextField(
                        value = qSolution,
                        onValueChange = { qSolution = it },
                        label = { Text("Model Solution & Marking Steps") },
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (qText.isNotBlank()) {
                            onAddPyq(
                                PyqItem(
                                    subjectCode = qSubj,
                                    subjectName = subjects.find { it.subjectCode == qSubj }?.subjectName ?: qSubj,
                                    semester = 5,
                                    year = qYear,
                                    examSession = "Regular End Sem",
                                    unitNumber = qUnit,
                                    section = if (qMarks == 2) "Section A (2 Marks)" else "Section B (7 Marks)",
                                    questionText = qText,
                                    marks = qMarks,
                                    difficulty = "Medium",
                                    solution = qSolution,
                                    frequencyNote = "AKTU Verified Question ($qYear)",
                                    isAttempted = false,
                                    userScore = 0,
                                    isBookmarked = false
                                )
                            )
                            showAddPyqDialog = false
                        }
                    }
                ) {
                    Text("Add PYQ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPyqDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
