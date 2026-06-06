package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudyNote
import com.example.ui.ExamPrepViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyGuideScreen(
    viewModel: ExamPrepViewModel,
    modifier: Modifier = Modifier
) {
    val notes by viewModel.studyNotes.collectAsState()
    val selectedSubject by viewModel.selectedSubject.collectAsState()
    val timerSessions by viewModel.timerSessions.collectAsState()
    val testResults by viewModel.testResults.collectAsState()
    val activeNoteDetails by viewModel.activeNoteDetails.collectAsState()

    // Subjects list
    val subjects = listOf("All", "Science", "Mathematics", "Social Science", "English")

    // Stats calculations
    val totalFocusMinutes = timerSessions.sumOf { it.minutes }
    val totalQuizAttempts = testResults.size
    val averageScore = if (totalQuizAttempts > 0) {
        val totalScorePercent = testResults.sumOf { (it.score.toDouble() / it.totalQuestions) * 100 }
        (totalScorePercent / totalQuizAttempts).toInt()
    } else 0
    val finishedNotesCount = notes.count { it.isCompleted }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Welcoming Subtitle
        Text(
            text = "Your 10th Grade Study Hub",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = VioletBright
            ),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 1. STATS BANNER (Visual Richness with gradients)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SurfaceSlate, SurfaceSlate.copy(alpha = 0.8f))
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EXAM PREP MONITOR",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        letterSpacing = 1.sp
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Circle,
                            contentDescription = "Active Status",
                            tint = AccentGreen,
                            modifier = Modifier.size(8.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "STATUS: PREPARING",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Modern 3-stat Dashboard Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Stat 1: Study hours
                    StatItem(
                        icon = Icons.Default.Timer,
                        label = "Study Time",
                        value = "${totalFocusMinutes}m",
                        color = VioletBright
                    )

                    // Stat 2: Quizzes solved
                    StatItem(
                        icon = Icons.Default.Quiz,
                        label = "Practices",
                        value = "$totalQuizAttempts",
                        color = GoldAccent
                    )

                    // Stat 3: Avg Score
                    StatItem(
                        icon = Icons.Default.Star,
                        label = "Avg Score",
                        value = "$averageScore%",
                        color = AccentGreen
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar of Study Notes Finished
                val notesProgress = if (notes.isNotEmpty()) finishedNotesCount.toFloat() / notes.size else 0f
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Topics Covered Complete",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "$finishedNotesCount / ${notes.size}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { notesProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = GoldAccent,
                        trackColor = BorderIndigo
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. SUBJECT SELECTION BAR (Chip styled)
        Text(
            text = "SUBJECT FOLDERS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = LavenderSoft,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            subjects.forEach { subject ->
                val isSelected = selectedSubject == subject
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectSubject(subject) },
                    label = {
                        Text(
                            text = subject,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        selectedContainerColor = GoldAccent.copy(alpha = 0.2f),
                        selectedLabelColor = GoldAccent,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = BorderIndigo,
                        selectedBorderColor = GoldAccent,
                        borderWidth = 1.dp,
                        selectedBorderWidth = 1.5.dp
                    ),
                    modifier = Modifier.testTag("subject_chip_$subject")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. STUDY SHEETS LIST
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "REVISION TOPIC GUIDES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = LavenderSoft,
                letterSpacing = 1.sp
            )
            Text(
                text = "Tap to study",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (notes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "No Notes",
                        tint = TextSecondary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No study notes found in this subject folder.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notes, key = { it.id }) { note ->
                    StudyNoteCard(
                        note = note,
                        onClick = { viewModel.viewNoteDetails(note) },
                        onCompleteToggle = { isChecked ->
                            viewModel.toggleNoteCompleted(note.id, isChecked)
                        }
                    )
                }
            }
        }
    }

    // Modal Study sheet detail overlay
    activeNoteDetails?.let { note ->
        RevisionDetailsModal(
            note = note,
            onClose = { viewModel.viewNoteDetails(null) },
            onToggleCompleted = { isChecked ->
                viewModel.toggleNoteCompleted(note.id, isChecked)
            }
        )
    }
}

@Composable
fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                fontSize = 10.sp,
                color = TextSecondary,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                fontSize = 14.sp,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun StudyNoteCard(
    note: StudyNote,
    onClick: () -> Unit,
    onCompleteToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("note_card_${note.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceSlate
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderIndigo)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox completion
            IconButton(
                onClick = { onCompleteToggle(!note.isCompleted) },
                modifier = Modifier.size(32.dp).testTag("note_checkbox_${note.id}")
            ) {
                Icon(
                    imageVector = if (note.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Complete Thread Indicator",
                    tint = if (note.isCompleted) AccentGreen else TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Topic tag
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when (note.subject) {
                                    "Science" -> Color(0xFF10B981).copy(alpha = 0.15f)
                                    "Mathematics" -> Color(0xFFF59E0B).copy(alpha = 0.15f)
                                    "Social Science" -> Color(0xFF3B82F6).copy(alpha = 0.15f)
                                    else -> Color(0xFFEC4899).copy(alpha = 0.15f)
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = note.subject,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (note.subject) {
                                "Science" -> Color(0xFF34D399)
                                "Mathematics" -> Color(0xFFFBBF24)
                                "Social Science" -> Color(0xFF60A5FA)
                                else -> Color(0xFFF472B6)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = note.topic,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = note.summary,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open Details",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun RevisionDetailsModal(
    note: StudyNote,
    onClose: () -> Unit,
    onToggleCompleted: (Boolean) -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(GoldAccent.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = note.subject.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }

                    IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Sheet",
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = note.topic,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Divider(color = BorderIndigo, thickness = 1.dp)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "SYLLABUS NOTE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = VioletBright,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = note.details,
                    fontSize = 14.sp,
                    color = TextPrimary,
                    lineHeight = 22.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onToggleCompleted(!note.isCompleted)
                    onClose()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (note.isCompleted) BorderIndigo else GoldAccent,
                    contentColor = if (note.isCompleted) TextPrimary else IndigoBase
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("modal_complete_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (note.isCompleted) Icons.Default.Check else Icons.Default.Bookmark,
                        contentDescription = "Completion icon status"
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (note.isCompleted) "Completed! Mark Unfinished" else "Mark Topic as Prepared",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        },
        containerColor = SurfaceSlate,
        shape = RoundedCornerShape(16.dp),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    )
}
