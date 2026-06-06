package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ExamPrepViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.flow.collectLatest

@Composable
fun StudyTimerScreen(
    viewModel: ExamPrepViewModel,
    modifier: Modifier = Modifier
) {
    val timerSubject by viewModel.timerSubject.collectAsState()
    val timerRunning by viewModel.timerRunning.collectAsState()
    val secondsLeft by viewModel.timerSecondsLeft.collectAsState()
    val timerMinutes by viewModel.timerMinutes.collectAsState()
    val sessions by viewModel.timerSessions.collectAsState()

    var showCompleteDialog by remember { mutableStateOf(false) }

    // Listen to completion event
    LaunchedEffect(viewModel.timerCompleteAction) {
        viewModel.timerCompleteAction.collectLatest {
            showCompleteDialog = true
        }
    }

    val subjects = listOf("Science", "Mathematics", "Social Science", "English", "General")
    val totalSeconds = timerMinutes * 60
    val progressFraction = if (totalSeconds > 0) secondsLeft.toFloat() / totalSeconds else 0f

    val minutesPart = String.format("%02d", secondsLeft / 60)
    val secondsPart = String.format("%02d", secondsLeft % 60)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Pomodoro Study Clock",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = VioletBright
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        Spacer(modifier = Modifier.height(12.dp))

        // --- 1. WORK SUBJECT BOARD ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderIndigo)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "TARGET SUBJECT FOR STUDY FOCUS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subjects.forEach { subj ->
                        val isSel = timerSubject == subj
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) GoldAccent else BorderIndigo.copy(alpha = 0.5f))
                                .clickable {
                                    if (!timerRunning) viewModel.setTimerSubject(subj)
                                }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (subj == "Social Science") "Social" else subj,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) IndigoBase else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 2. THE CIRCULAR DIAL INNER CANVAS (Atmospheric Visual Arc) ---
        Box(
            modifier = Modifier
                .size(200.dp)
                .testTag("timer_dial_face"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val circleRadius = size.minDimension / 2
                val strokeWidth = 10.dp.toPx()

                // 1. Dark background track ring
                drawCircle(
                    color = BorderIndigo,
                    radius = circleRadius - strokeWidth,
                    style = Stroke(width = strokeWidth)
                )

                // 2. Active countdown remaining tracer arc
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(GoldAccent, VioletBright, GoldAccent)
                    ),
                    startAngle = -90f,
                    sweepAngle = progressFraction * 360f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(strokeWidth, strokeWidth),
                    size = androidx.compose.ui.geometry.Size(
                        size.width - (strokeWidth * 2),
                        size.height - (strokeWidth * 2)
                    ),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            // Central Timer countdown Text display
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$minutesPart:$secondsPart",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = if (timerRunning) "FOCUS SPREE" else "STANDBY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (timerRunning) GoldAccent else TextSecondary,
                    letterSpacing = 1.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 3. DURATION SELECTION QUICK BUTTONS ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val presets = listOf(5, 15, 25, 45)
            presets.forEach { min ->
                val isCurrent = timerMinutes == min
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isCurrent) VioletBright.copy(alpha = 0.2f) else SurfaceSlate)
                        .border(
                            1.dp,
                            if (isCurrent) VioletBright else BorderIndigo,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { if (!timerRunning) viewModel.setTimerDuration(min) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("preset_${min}_min"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${min}m",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCurrent) VioletBright else TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 4. ENGINE TIMER CONTROLS ---
        Row(
            modifier = Modifier.fillIsValidWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reset Button
            FilledTonalIconButton(
                onClick = { viewModel.resetStudyTimer() },
                modifier = Modifier
                    .size(54.dp)
                    .testTag("reset_timer_button"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = SurfaceSlate,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset Clock",
                    modifier = Modifier.size(24.dp)
                )
            }

            // Play / Pause main button
            Button(
                onClick = { viewModel.toggleStudyTimer() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (timerRunning) AccentRed else GoldAccent,
                    contentColor = IndigoBase
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(54.dp)
                    .width(160.dp)
                    .testTag("toggle_timer_button"),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play icon action",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (timerRunning) "Pause Focus" else "Start Focused",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 5. LOG HISTORY CARD ---
        Text(
            text = "FOCUS WORK LOG",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = LavenderSoft,
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (sessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No study logs recorded yet. Begin studying to register hours!",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val dateFormatter = remember { SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()) }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sessions) { s ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderIndigo)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(VioletBright.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DoneOutline,
                                        contentDescription = "Done Focus",
                                        tint = VioletBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = s.subject,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = dateFormatter.format(Date(s.timestamp)),
                                        fontSize = 10.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Text(
                                text = "+${s.minutes} min",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = AccentGreen
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Study completion ring feedback
    if (showCompleteDialog) {
        AlertDialog(
            onDismissRequest = { showCompleteDialog = false },
            title = {
                Text(
                    text = "Focus Complete! 🎉",
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "Outstanding consistency! You completed your $timerMinutes-minute study session successfully. The hours have been added to your revision card.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = { showCompleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = IndigoBase),
                    modifier = Modifier.testTag("dismiss_timer_complete_dialog_button")
                ) {
                    Text("Excellent!", fontWeight = FontWeight.Bold)
                }
            },
            containerColor = SurfaceSlate
        )
    }
}
