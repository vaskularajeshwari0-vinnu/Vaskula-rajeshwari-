package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ExamPrepViewModel
import com.example.ui.theme.*

@Composable
fun FlashcardsScreen(
    viewModel: ExamPrepViewModel,
    modifier: Modifier = Modifier
) {
    val cards by viewModel.flashcards.collectAsState()
    val currentIndex by viewModel.currentCardIndex.collectAsState()
    val isFlipped by viewModel.isCardFlipped.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Subtitle instructions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Interactive Memorization",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = VioletBright
                )
            )

            // Add Custom Button
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldAccent,
                    contentColor = IndigoBase
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("add_custom_card_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Card",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Card", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (cards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Style,
                        contentDescription = "No cards",
                        tint = TextSecondary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No flashcards found for this folder.",
                        color = TextSecondary,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Customize and build cards using the 'New Card' option!",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Safe index clamp
            val activeIndex = when {
                currentIndex >= cards.size -> 0
                currentIndex < 0 -> 0
                else -> currentIndex
            }

            val card = cards[activeIndex]

            // Card Tracker indicator
            Text(
                text = "CARD ${activeIndex + 1} OF ${cards.size}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = GoldAccent,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // FLASHCARD FLIP COMPONENT WITH 3D ROTATION ANGLE
            val rotationAngle by animateFloatAsState(
                targetValue = if (isFlipped) 180f else 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "Card Rotation Angle"
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp)
                    .graphicsLayer {
                        rotationY = rotationAngle
                        cameraDistance = 12 * density
                    }
                    .clickable { viewModel.flipCard() }
                    .testTag("flashcard_body"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceSlate
                ),
                border = BorderStroke(1.5.dp, if (isFlipped) VioletBright else BorderIndigo)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    // --- Header: Metadata & Controls (Star / Delete) ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                // Prevent double inversion of graphics when flipped
                                if (rotationAngle > 90f) {
                                    rotationY = 180f
                                }
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Subject Tag
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(VioletBright.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = card.subject.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = VioletBright
                            )
                        }

                        // Star & Delete Buttons
                        Row {
                            IconButton(
                                onClick = { viewModel.toggleFlashcardStarred(card.id, !card.isStarred) },
                                modifier = Modifier.testTag("star_card_button")
                            ) {
                                Icon(
                                    imageVector = if (card.isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "Star card status",
                                    tint = if (card.isStarred) GoldAccent else TextSecondary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            // Only show delete if user-created
                            if (card.isUserCreated) {
                                IconButton(
                                    onClick = { viewModel.deleteCustomFlashcard(card.id) },
                                    modifier = Modifier.testTag("delete_card_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Custom Card",
                                        tint = AccentRed
                                    )
                                }
                            }
                        }
                    }

                    // --- Central Text Section ---
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 40.dp, bottom = 48.dp)
                            .graphicsLayer {
                                if (rotationAngle > 90f) {
                                    rotationY = 180f
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = card.topic.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                letterSpacing = 2.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            if (rotationAngle <= 90f) {
                                // Question (Front)
                                Text(
                                    text = card.front,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center,
                                    color = TextPrimary,
                                    lineHeight = 26.sp
                                )
                            } else {
                                // Answer (Back)
                                Text(
                                    text = card.back,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    color = LavenderSoft,
                                    lineHeight = 24.sp
                                )
                            }
                        }
                    }

                    // --- Bottom instruction cue ---
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .graphicsLayer {
                                if (rotationAngle > 90f) {
                                    rotationY = 180f
                                }
                            }
                    ) {
                        Text(
                            text = if (rotationAngle <= 90f) "Tap Card to Reveal Answer" else "Tap Card to Show Question",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (rotationAngle <= 90f) GoldAccent else VioletBright,
                            letterSpacing = 0.5.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Carousel Navigation Row
            Row(
                modifier = Modifier
                    .fillIsValidWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { viewModel.prevCard(cards.size) },
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("prev_card_button"),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = SurfaceSlate,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Previous Card",
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(BorderIndigo)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "FLIP & PREPARE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                }

                FilledTonalIconButton(
                    onClick = { viewModel.nextCard(cards.size) },
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("next_card_button"),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = SurfaceSlate,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Next Card",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }

    // Modal Create Card Dialog
    if (showAddDialog) {
        AddFlashcardDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { subject, topic, front, back ->
                viewModel.addCustomFlashcard(subject, topic, front, back)
                showAddDialog = false
            }
        )
    }
}

// Utility extension for consistent responsive sizing
@Composable
fun Modifier.fillIsValidWidth(): Modifier = this.widthIn(max = 400.dp).fillMaxWidth()

@Composable
fun AddFlashcardDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var subject by remember { mutableStateOf("Science") }
    var topic by remember { mutableStateOf("") }
    var front by remember { mutableStateOf("") }
    var back by remember { mutableStateOf("") }

    val subjects = listOf("Science", "Mathematics", "Social Science", "English")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Create Study Flashcard",
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Subject Dropdown selection
                Text(
                    text = "Select Subject Folder",
                    fontSize = 11.sp,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subjects.forEach { s ->
                        val isSelected = subject == s
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) GoldAccent else SurfaceSlate)
                                .clickable { subject = s }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (s == "Social Science") "Social" else s,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) IndigoBase else TextSecondary
                            )
                        }
                    }
                }

                // Topic Input
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic name (e.g. Quad Formula)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = BorderIndigo,
                        focusedLabelColor = GoldAccent,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_new_card_topic")
                )

                // Front Input (Question)
                OutlinedTextField(
                    value = front,
                    onValueChange = { front = it },
                    label = { Text("Front Content (Question/Term)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = BorderIndigo,
                        focusedLabelColor = GoldAccent,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("input_new_card_front")
                )

                // Back Input (Answer)
                OutlinedTextField(
                    value = back,
                    onValueChange = { back = it },
                    label = { Text("Back Content (Answer/Definition)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = BorderIndigo,
                        focusedLabelColor = GoldAccent,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("input_new_card_back")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (topic.isNotBlank() && front.isNotBlank() && back.isNotBlank()) {
                        onConfirm(subject, topic, front, back)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldAccent,
                    contentColor = IndigoBase
                ),
                shape = RoundedCornerShape(8.dp),
                enabled = topic.isNotBlank() && front.isNotBlank() && back.isNotBlank(),
                modifier = Modifier.testTag("modal_confirm_add_card")
            ) {
                Text("Insert Card", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
            ) {
                Text("Cancel")
            }
        },
        containerColor = SurfaceSlate,
        shape = RoundedCornerShape(16.dp)
    )
}
