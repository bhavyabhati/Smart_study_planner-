package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    subjects: List<SyllabusSubject>,
    units: List<SyllabusUnit>,
    notes: List<StudyNote>,
    pyqs: List<PyqItem>,
    onSelectScreen: (AppScreen) -> Unit
) {
    if (!isOpen) return

    var query by remember { mutableStateOf("") }

    val matchedSubjects = if (query.isNotBlank()) {
        subjects.filter {
            it.subjectName.contains(query, ignoreCase = true) ||
            it.subjectCode.contains(query, ignoreCase = true)
        }
    } else emptyList()

    val matchedUnits = if (query.isNotBlank()) {
        units.filter {
            it.unitTitle.contains(query, ignoreCase = true) ||
            it.topics.contains(query, ignoreCase = true)
        }
    } else emptyList()

    val matchedNotes = if (query.isNotBlank()) {
        notes.filter {
            it.title.contains(query, ignoreCase = true) ||
            it.content.contains(query, ignoreCase = true)
        }
    } else emptyList()

    val matchedPyqs = if (query.isNotBlank()) {
        pyqs.filter {
            it.questionText.contains(query, ignoreCase = true) ||
            it.subjectCode.contains(query, ignoreCase = true)
        }
    } else emptyList()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Global AKTU Search", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search syllabus, notes, PYQs...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    modifier = Modifier.fillMaxWidth().testTag("global_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                if (query.isBlank()) {
                    Text(
                        text = "Enter a keyword like 'Normalization', 'Master Theorem', 'Banker', 'Compiler', or 'KCS-501'.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Subjects
                        if (matchedSubjects.isNotEmpty()) {
                            item {
                                Text("Subjects (${matchedSubjects.size})", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                            items(matchedSubjects) { s ->
                                SearchResultItem(
                                    tag = s.subjectCode,
                                    title = s.subjectName,
                                    subtitle = "${s.credits} Credits • ${s.category}",
                                    onClick = {
                                        onSelectScreen(AppScreen.SYLLABUS)
                                        onDismiss()
                                    }
                                )
                            }
                        }

                        // Units
                        if (matchedUnits.isNotEmpty()) {
                            item {
                                Text("Syllabus Units (${matchedUnits.size})", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                            items(matchedUnits) { u ->
                                SearchResultItem(
                                    tag = "${u.subjectCode} U${u.unitNumber}",
                                    title = u.unitTitle,
                                    subtitle = u.topics.take(60) + "...",
                                    onClick = {
                                        onSelectScreen(AppScreen.SYLLABUS)
                                        onDismiss()
                                    }
                                )
                            }
                        }

                        // Notes
                        if (matchedNotes.isNotEmpty()) {
                            item {
                                Text("Study Notes (${matchedNotes.size})", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                            items(matchedNotes) { n ->
                                SearchResultItem(
                                    tag = n.noteType,
                                    title = n.title,
                                    subtitle = n.summary.take(60) + "...",
                                    onClick = {
                                        onSelectScreen(AppScreen.NOTES)
                                        onDismiss()
                                    }
                                )
                            }
                        }

                        // PYQs
                        if (matchedPyqs.isNotEmpty()) {
                            item {
                                Text("Exam PYQs (${matchedPyqs.size})", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                            items(matchedPyqs) { p ->
                                SearchResultItem(
                                    tag = "${p.year} (${p.marks}M)",
                                    title = p.questionText.take(70) + "...",
                                    subtitle = p.frequencyNote,
                                    onClick = {
                                        onSelectScreen(AppScreen.PYQS)
                                        onDismiss()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun SearchResultItem(
    tag: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), maxLines = 1)
                Surface(shape = RoundedCornerShape(4.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(text = tag, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                }
            }
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant), maxLines = 1)
        }
    }
}
