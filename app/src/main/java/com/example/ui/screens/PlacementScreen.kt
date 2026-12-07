package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlacementProblem
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacementScreen(
    problems: List<PlacementProblem>,
    onUpdateStatus: (PlacementProblem, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("DSA Problems", "Core CS Topics", "Aptitude", "Company Guides")

    val solvedCount = problems.count { it.status == "Solved" }
    val totalCount = problems.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("placement_screen")
    ) {
        // Tab row
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 16.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    // DSA Tab
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "DSA Coding Tracker",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "Top asked LeetCode & GFG interview problems",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primary) {
                                    Text(
                                        text = "$solvedCount / $totalCount Solved",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    items(problems.filter { it.category == "DSA" }) { problem ->
                        ProblemCard(problem = problem, onUpdateStatus = onUpdateStatus, onOpenLink = { url ->
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        })
                    }
                }

                1 -> {
                    // Core Subjects
                    item {
                        Text(
                            text = "Core Technical Interview High-Yield Concepts",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    items(problems.filter { it.category == "Core Subject" }) { problem ->
                        ProblemCard(problem = problem, onUpdateStatus = onUpdateStatus, onOpenLink = { url ->
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        })
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Key Core Subjects to Master:", fontWeight = FontWeight.Bold)
                                Text("• DBMS: ACID, Normalization, SQL Joins, B+ Trees, Indexing", style = MaterialTheme.typography.bodySmall)
                                Text("• OS: Process vs Thread, Deadlocks, Paging, Virtual Memory", style = MaterialTheme.typography.bodySmall)
                                Text("• CN: TCP 3-Way Handshake, OSI Layers, DNS, HTTP vs HTTPS", style = MaterialTheme.typography.bodySmall)
                                Text("• OOP: Polymorphism, Inheritance, Encapsulation, Abstraction", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                2 -> {
                    // Aptitude
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Campus Placement Aptitude Roadmap", fontWeight = FontWeight.Bold)
                                Text("Covers Quantitative, Logical Reasoning, and Verbal Ability tested in TCS NQT, Infosys, Capgemini, and Cognizant.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    items(problems.filter { it.category == "Aptitude" }) { problem ->
                        ProblemCard(problem = problem, onUpdateStatus = onUpdateStatus, onOpenLink = { url ->
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        })
                    }
                }

                3 -> {
                    // Company Guides
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            CompanyPrepCard(
                                company = "TCS (Digital / Prime / Ninja)",
                                rounds = "Online Test (Quant, Verbal, Logic, Advanced Coding) -> Technical & HR Interview",
                                keyTopics = "Arrays, Strings, Dynamic Programming, SQL, Cloud Basics"
                            )
                            CompanyPrepCard(
                                company = "Infosys (Specialist Programmer / DSE)",
                                rounds = "Coding Assessment (HackWithInfy) -> Technical Viva",
                                keyTopics = "Graphs, Greedy Algorithms, Trie, OOP Design"
                            )
                            CompanyPrepCard(
                                company = "Amazon / Product Companies (SDE-1)",
                                rounds = "Online Assessment (2 DSA + Work Style) -> 3 Technical Rounds",
                                keyTopics = "Trees, Dynamic Programming, System Design basics, Leadership Principles"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProblemCard(
    problem: PlacementProblem,
    onUpdateStatus: (PlacementProblem, String) -> Unit,
    onOpenLink: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth().testTag("placement_item_${problem.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = when (problem.difficulty) {
                        "Easy" -> SuccessGreenContainer
                        "Hard" -> Color(0xFFFEE2E2)
                        else -> Color(0xFFFEF3C7)
                    }
                ) {
                    Text(
                        text = "${problem.difficulty} • ${problem.subCategory}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                ProblemStatusDropdown(currentStatus = problem.status) { newStatus ->
                    onUpdateStatus(problem, newStatus)
                }
            }

            Text(
                text = problem.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
            )

            if (problem.notes.isNotBlank()) {
                Text(
                    text = "💡 ${problem.notes}",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = { onOpenLink(problem.url) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.OpenInNew, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Practice on LeetCode/GFG", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun ProblemStatusDropdown(
    currentStatus: String,
    onStatusSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val statuses = listOf("To Do", "In Progress", "Solved")

    Box {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (currentStatus == "Solved") SuccessGreenContainer else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.clickable { expanded = true }
        ) {
            Text(
                text = currentStatus,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (currentStatus == "Solved") SuccessGreen else MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            statuses.forEach { st ->
                DropdownMenuItem(
                    text = { Text(st) },
                    onClick = {
                        onStatusSelected(st)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CompanyPrepCard(company: String, rounds: String, keyTopics: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = company, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = IndigoPrimary))
            Text(text = "Rounds: $rounds", style = MaterialTheme.typography.bodySmall)
            Text(text = "Key Focus: $keyTopics", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium))
        }
    }
}
