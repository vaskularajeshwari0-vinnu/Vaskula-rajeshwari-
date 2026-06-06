package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TestQuestion
import com.example.ui.ExamPrepViewModel
import com.example.ui.QuizState
import com.example.ui.theme.*

@Composable
fun PracticeTestsScreen(
    viewModel: ExamPrepViewModel,
    modifier: Modifier = Modifier
) {
    val testSubject by viewModel.testSubject.collectAsState()
    val quizState by viewModel.quizState.collectAsState()

    val aiSubject by viewModel.aiSubject.collectAsState()
    val aiQuizState by viewModel.aiQuizState.collectAsState()

    var isAiMode by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        when {
            aiSubject != null && aiQuizState != ExamPrepViewModel.AiQuizState.IDLE -> {
                when (aiQuizState) {
                    ExamPrepViewModel.AiQuizState.LOADING -> {
                        AiQuizLoadingView(viewModel)
                    }
                    ExamPrepViewModel.AiQuizState.RUNNING -> {
                        AiQuizActiveView(viewModel)
                    }
                    ExamPrepViewModel.AiQuizState.COMPLETED -> {
                        AiQuizCompletedView(viewModel)
                    }
                    ExamPrepViewModel.AiQuizState.ERROR -> {
                        AiQuizErrorView(viewModel)
                    }
                    else -> {}
                }
            }
            testSubject != null && quizState != QuizState.IDLE -> {
                when (quizState) {
                    QuizState.RUNNING -> {
                        ActiveQuizView(viewModel)
                    }
                    QuizState.COMPLETED -> {
                        QuizResultReviewView(viewModel)
                    }
                    else -> {}
                }
            }
            else -> {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    ModeTabSelector(
                        isAiMode = isAiMode,
                        onModeSelected = { isAiMode = it }
                    )

                    if (isAiMode) {
                        SubjectSelectionView(
                            title = "Gemini AI Quiz Mode",
                            subtitle = "Let the Google Gemini model generate dynamic study questions for your subject with real-time corrective feedback and revision explanations.",
                            tag = "ai",
                            onSelectSubject = { viewModel.startAiQuiz(it) }
                        )
                    } else {
                        SubjectSelectionView(
                            title = "Grade 10 Syllabus Mock Exams",
                            subtitle = "Generate a standard 10-question practice preparation paper under an official 10-minute countdown timer.",
                            tag = "mock",
                            onSelectSubject = { viewModel.startPracticeTest(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModeTabSelector(
    isAiMode: Boolean,
    onModeSelected: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderIndigo)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { onModeSelected(false) },
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .testTag("standard_mode_tab"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isAiMode) VioletBright else Color.Transparent,
                    contentColor = if (!isAiMode) Color.White else TextSecondary
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Assignment,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Syllabus Papers", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            Button(
                onClick = { onModeSelected(true) },
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .testTag("gemini_mode_tab"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isAiMode) VioletBright else Color.Transparent,
                    contentColor = if (isAiMode) Color.White else TextSecondary
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (isAiMode) Color.White else GoldAccent
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Gemini AI Quiz", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun SubjectSelectionView(
    title: String,
    subtitle: String,
    tag: String,
    onSelectSubject: (String) -> Unit
) {
    val subjects = listOf(
        QuizSubjectItem("Science", Icons.Default.Science, "Physics, Chemistry & Life Sciences", Color(0xFF10B981)),
        QuizSubjectItem("Mathematics", Icons.Default.Functions, "Quadratic Equations & Progressions", Color(0xFFF59E0B)),
        QuizSubjectItem("Social Science", Icons.Default.HistoryEdu, "Nationalist movements & History", Color(0xFF3B82F6)),
        QuizSubjectItem("English", Icons.Default.Translate, "Grammar, Voice & Literature", Color(0xFFEC4899))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = VioletBright
            )
        )
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(subjects.size) { index ->
                val subj = subjects[index]
                Card(
                    onClick = { onSelectSubject(subj.name) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${tag}_subject_card_${subj.name}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    border = BorderStroke(1.dp, BorderIndigo)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(subj.color.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = subj.icon,
                                contentDescription = subj.name,
                                tint = subj.color,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subj.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subj.subLabel,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Start Practice",
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AiQuizLoadingView(viewModel: ExamPrepViewModel) {
    val subject by viewModel.aiSubject.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(VioletBright.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Loading AI Questions",
                tint = GoldAccent,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Consulting Gemini AI...",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Designing custom, high-fidelity Grade 10 $subject questions, multiple choice options, and detailed correction explanations for you.",
            color = TextSecondary,
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(32.dp))
        LinearProgressIndicator(
            modifier = Modifier
                .width(200.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = VioletBright,
            trackColor = SurfaceSlate
        )
    }
}

@Composable
fun AiQuizErrorView(viewModel: ExamPrepViewModel) {
    val errorMessage by viewModel.aiErrorMessage.collectAsState()
    val subject by viewModel.aiSubject.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(85.dp)
                .background(Color.Red.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = "API Error",
                tint = Color.Red,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Gemini Connectivity Issue",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = errorMessage ?: "Unable to contact the Google Generative AI servers. Check your internet connection or API Key.",
            color = TextSecondary,
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { viewModel.startAiQuiz(subject ?: "Science") },
            colors = ButtonDefaults.buttonColors(containerColor = VioletBright),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Retry Connection")
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = { viewModel.startAiQuizFallback() },
            border = BorderStroke(1.dp, BorderIndigo),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = GoldAccent)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Launch High-quality offline AI Set", color = TextPrimary)
        }
        Spacer(modifier = Modifier.height(24.dp))
        TextButton(onClick = { viewModel.exitAiQuiz() }) {
            Text("Back to Mode Selection", color = GoldAccent)
        }
    }
}

@Composable
fun AiQuizActiveView(viewModel: ExamPrepViewModel) {
    val subject by viewModel.aiSubject.collectAsState()
    val questions by viewModel.aiQuestions.collectAsState()
    val currentIndex by viewModel.aiCurrentIndex.collectAsState()
    val selectedAnswers by viewModel.aiSelectedAnswers.collectAsState()
    val explanationRevealed by viewModel.aiExplanationRevealed.collectAsState()
    val isFallback by viewModel.aiIsUsingFallback.collectAsState()

    if (questions.isEmpty()) return
    val currentQuestion = questions[currentIndex]
    val selectedOption = selectedAnswers[currentIndex]
    val isRevealed = explanationRevealed[currentIndex] ?: false

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.exitAiQuiz() }) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit Quiz", tint = TextPrimary)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "AI Quiz: $subject",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = VioletBright
                )
                if (isFallback) {
                    Text(
                        text = "Practice Demo Mode",
                        fontSize = 11.sp,
                        color = GoldAccent,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Text(
                        text = "Gemini Live Generation",
                        fontSize = 11.sp,
                        color = Color(0xFF10B981),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Text(
                text = "${currentIndex + 1}/${questions.size}",
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Progress bar
        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / questions.size },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = VioletBright,
            trackColor = SurfaceSlate
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Question card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
            border = BorderStroke(1.dp, BorderIndigo)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .background(VioletBright.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = currentQuestion.topic,
                        fontSize = 11.sp,
                        color = VioletBright,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = currentQuestion.question,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    lineHeight = 22.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val options = listOf(
            "A" to currentQuestion.optionA,
            "B" to currentQuestion.optionB,
            "C" to currentQuestion.optionC,
            "D" to currentQuestion.optionD
        )

        options.forEach { (letter, optText) ->
            val isSelected = selectedOption == letter
            val isCorrect = currentQuestion.correctOption == letter

            val borderColor = when {
                isRevealed && isCorrect -> Color(0xFF10B981)
                isRevealed && isSelected && !isCorrect -> Color.Red
                isSelected -> VioletBright
                else -> BorderIndigo
            }

            val cardBg = when {
                isRevealed && isCorrect -> Color(0xFF10B981).copy(alpha = 0.08f)
                isRevealed && isSelected && !isCorrect -> Color.Red.copy(alpha = 0.08f)
                isSelected -> VioletBright.copy(alpha = 0.08f)
                else -> SurfaceSlate
            }

            val indicatorColor = when {
                isRevealed && isCorrect -> Color(0xFF10B981)
                isRevealed && isSelected && !isCorrect -> Color.Red
                isSelected -> VioletBright
                else -> TextSecondary
            }

            Card(
                onClick = {
                    if (!isRevealed) {
                        viewModel.selectAiAnswer(currentIndex, letter)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("ai_quiz_option_$letter"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                border = BorderStroke(1.5.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(indicatorColor.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter,
                            fontWeight = FontWeight.Bold,
                            color = indicatorColor,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = optText,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    if (isRevealed) {
                        Spacer(modifier = Modifier.width(8.dp))
                        when {
                            isCorrect -> Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Correct",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(20.dp)
                            )
                            isSelected -> Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = "Incorrect",
                                tint = Color.Red,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isRevealed,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedOption == currentQuestion.correctOption) {
                        Color(0xFF10B981).copy(alpha = 0.05f)
                    } else {
                        Color.Red.copy(alpha = 0.05f)
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (selectedOption == currentQuestion.correctOption) Color(0xFF10B981).copy(alpha = 0.3f) else Color.Red.copy(alpha = 0.3f)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (selectedOption == currentQuestion.correctOption) Icons.Default.CheckCircle else Icons.Default.Info,
                            contentDescription = null,
                            tint = if (selectedOption == currentQuestion.correctOption) Color(0xFF10B981) else Color.Red,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (selectedOption == currentQuestion.correctOption) "Spot On! Correct" else "Incorrect Choice",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selectedOption == currentQuestion.correctOption) Color(0xFF10B981) else Color.Red
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentQuestion.explanation,
                        fontSize = 13.sp,
                        color = TextPrimary,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { viewModel.prevAiQuestion() },
                enabled = currentIndex > 0,
                border = BorderStroke(1.dp, if (currentIndex > 0) BorderIndigo else BorderIndigo.copy(alpha = 0.2f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Back", fontSize = 13.sp)
            }

            Button(
                onClick = { viewModel.nextAiQuestion() },
                enabled = isRevealed,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VioletBright,
                    disabledContainerColor = SurfaceSlate
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (currentIndex == questions.size - 1) "Finish Quiz" else "Next Question",
                    fontSize = 13.sp,
                    color = if (isRevealed) Color.White else TextSecondary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (isRevealed) Color.White else TextSecondary
                )
            }
        }
    }
}

@Composable
fun AiQuizCompletedView(viewModel: ExamPrepViewModel) {
    val subject by viewModel.aiSubject.collectAsState()
    val score = viewModel.getAiScoreCount()
    val questions by viewModel.aiQuestions.collectAsState()
    val total = questions.size

    val percentage = if (total > 0) (score * 100 / total) else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(VioletBright.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Stars,
                contentDescription = "Success",
                tint = GoldAccent,
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "AI Revision Quiz Complete!",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your results for 10th-grade $subject have been assessed.",
            color = TextSecondary,
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
            border = BorderStroke(1.dp, BorderIndigo)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Your Score",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$score / $total",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = VioletBright
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$percentage% Proficiency",
                    fontWeight = FontWeight.SemiBold,
                    color = if (percentage >= 80) Color(0xFF10B981) else if (percentage >= 50) GoldAccent else Color.Red,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { viewModel.exitAiQuiz() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VioletBright),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Done & Return", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

data class QuizSubjectItem(
    val name: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val subLabel: String,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveQuizView(
    viewModel: ExamPrepViewModel
) {
    val subject by viewModel.testSubject.collectAsState()
    val questions by viewModel.activeQuestions.collectAsState()
    val currentIndex by viewModel.activeQuestionIndex.collectAsState()
    val selectedAnswers by viewModel.selectedAnswers.collectAsState()
    val secondsLeft by viewModel.quizSecondsRemaining.collectAsState()

    var showSubmitConfirmation by remember { mutableStateOf(false) }

    if (questions.isEmpty()) return

    val q = questions[currentIndex]
    val selectedOption = selectedAnswers[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // --- 1. COUNTDOWN BAR ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(VioletBright.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = (subject ?: "MOCK").uppercase() + " PAPER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = VioletBright
                )
            }

            // Ticking Clock
            val minutesStr = String.format("%02d", secondsLeft / 60)
            val secondsStr = String.format("%02d", secondsLeft % 60)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = "Time remaining countdown",
                    tint = if (secondsLeft < 60) AccentRed else GoldAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$minutesStr:$secondsStr",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (secondsLeft < 60) AccentRed else GoldAccent
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- 2. PROGRESS ROAD ---
        val progressPercent = (currentIndex + 1).toFloat() / questions.size
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${currentIndex + 1} of ${questions.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${(progressPercent * 100).toInt()}% Done",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progressPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = VioletBright,
                trackColor = BorderIndigo
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 3. QUESTION CARD ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(androidx.compose.foundation.rememberScrollState()),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
            border = BorderStroke(1.dp, BorderIndigo)
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = q.question,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Answer Options List
                val options = listOf(
                    "A" to q.optionA,
                    "B" to q.optionB,
                    "C" to q.optionC,
                    "D" to q.optionD
                )

                options.forEach { (code, text) ->
                    val isChecked = selectedOption == code
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isChecked) GoldAccent.copy(alpha = 0.1f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (isChecked) GoldAccent else BorderIndigo,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { viewModel.selectQuizAnswer(currentIndex, code) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isChecked,
                            onClick = { viewModel.selectQuizAnswer(currentIndex, code) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = GoldAccent,
                                unselectedColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("option_radio_$code")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = text,
                            fontSize = 13.sp,
                            color = if (isChecked) TextPrimary else TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- 4. ENGINE CONTROLS ROW ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Previous Button
            OutlinedButton(
                onClick = { viewModel.prevQuizQuestion() },
                enabled = currentIndex > 0,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextPrimary,
                    disabledContentColor = TextSecondary
                ),
                border = BorderStroke(1.dp, if (currentIndex > 0) BorderIndigo else Color.Transparent),
                modifier = Modifier.testTag("prev_question_button")
            ) {
                Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Prev")
                Text("Prev", fontSize = 12.sp)
            }

            // Close Exam Button
            IconButton(
                onClick = { viewModel.exitQuiz() },
                modifier = Modifier.testTag("exit_quiz_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Cancel,
                    contentDescription = "Exit Exam Sheets",
                    tint = TextSecondary
                )
            }

            // Next / Finish Button
            if (currentIndex == questions.size - 1) {
                Button(
                    onClick = { showSubmitConfirmation = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent,
                        contentColor = IndigoBase
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("submit_quiz_button")
                ) {
                    Text("Finish Paper", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.AssignmentTurnedIn,
                        contentDescription = "Submit Icon",
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Button(
                    onClick = { viewModel.nextQuizQuestion() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BorderIndigo,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("next_question_button")
                ) {
                    Text("Next", fontSize = 12.sp)
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next")
                }
            }
        }
    }

    // Submit confirmation layout dialog
    if (showSubmitConfirmation) {
        AlertDialog(
            onDismissRequest = { showSubmitConfirmation = false },
            title = { Text("Complete Examination Paper?") },
            text = { Text("Are you ready to submit your answers? This will save your practice record history and reveal detailed feedback with key scientific explanations.") },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitConfirmation = false
                        viewModel.submitPracticeTest()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = IndigoBase),
                    modifier = Modifier.testTag("confirm_submit_quiz_button")
                ) {
                    Text("Submit Practice Test", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirmation = false }) {
                    Text("Keep Reviewing", color = TextSecondary)
                }
            },
            containerColor = SurfaceSlate,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary
        )
    }
}

@Composable
fun QuizResultReviewView(
    viewModel: ExamPrepViewModel
) {
    val subject by viewModel.testSubject.collectAsState()
    val questions by viewModel.activeQuestions.collectAsState()
    val answers by viewModel.selectedAnswers.collectAsState()

    val correctCount = viewModel.scoreCalculation()
    val percent = if (questions.isNotEmpty()) (correctCount.toFloat() / questions.size * 100).toInt() else 0

    // Expanded explanations registry state
    var expandedExplanations by remember { mutableStateOf(setOf<Int>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // --- 1. HEADER PROGRESS BANNER ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
            border = BorderStroke(1.dp, BorderIndigo)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = (subject ?: "GENERAL") + " RESULTS REPORT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "$percent%",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (percent >= 70) AccentGreen else if (percent >= 40) GoldAccent else AccentRed
                )

                Text(
                    text = "$correctCount of ${questions.size} Correct answers",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = when {
                        percent >= 80 -> "Excellent prep! You're ready to ace the exam! 🏆"
                        percent >= 60 -> "Strong understanding! Focus on some starred definitions to perfect. 👍"
                        else -> "Requires focus. Try studying notes carefully and attempt the paper again! 📚"
                    },
                    fontSize = 12.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.exitQuiz() },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = IndigoBase),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_results_exit_button")
                ) {
                    Icon(imageVector = Icons.Default.Done, contentDescription = "Exit Results")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Exit Results Summary", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "CORRECTION KEY & EXPLANATIONS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = LavenderSoft,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // --- 2. DETAILED SHEET BREAKDOWN ---
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(questions) { index, q ->
                val userChoice = answers[index]
                val isCorrect = userChoice == q.correctOption
                val isExpanded = expandedExplanations.contains(index)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    border = BorderStroke(1.dp, if (isCorrect) AccentGreen.copy(alpha = 0.5f) else AccentRed.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "QUESTION ${index + 1}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )

                            // Grade chip tag
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isCorrect) AccentGreen.copy(alpha = 0.15f) else AccentRed.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isCorrect) "CORRECT" else "INCORRECT",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) AccentGreen else AccentRed
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = q.question,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Selected vs correction display line
                        val answerText = when (q.correctOption) {
                            "A" -> q.optionA
                            "B" -> q.optionB
                            "C" -> q.optionC
                            else -> q.optionD
                        }

                        val userText = when (userChoice) {
                            "A" -> q.optionA
                            "B" -> q.optionB
                            "C" -> q.optionC
                            "D" -> q.optionD
                            null -> "[NO ANSWER PROVIDED]"
                            else -> ""
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(BorderIndigo.copy(alpha = 0.3f))
                                .padding(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                    contentDescription = "Selection Status Icon",
                                    tint = if (isCorrect) AccentGreen else AccentRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Your Answer: " + (userChoice ?: "None") + ") $userText",
                                    fontSize = 12.sp,
                                    color = if (isCorrect) AccentGreen else AccentRed
                                )
                            }

                            if (!isCorrect) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Correct marker",
                                        tint = AccentGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Correction: ${q.correctOption}) $answerText",
                                        fontSize = 12.sp,
                                        color = AccentGreen,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Toggle Explanations Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedExplanations = if (isExpanded) {
                                        expandedExplanations - index
                                    } else {
                                        expandedExplanations + index
                                    }
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = if (isExpanded) "Hide Scientific Explanation" else "Expand Scientific Explanation",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = VioletBright
                            )
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "Explain Toggle Arrow",
                                tint = VioletBright,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // Collapsible Explanation box
                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .border(BorderStroke(1.dp, BorderIndigo), RoundedCornerShape(8.dp))
                                    .background(BorderIndigo.copy(alpha = 0.2f))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "EXPLANATORY REVISION NOTE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = q.explanation,
                                    fontSize = 12.sp,
                                    color = TextPrimary,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
