package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ImportContacts
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.ExamPrepRepository
import com.example.ui.ExamPrepViewModel
import com.example.ui.ExamPrepViewModelFactory
import com.example.ui.PrepTab
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.PracticeTestsScreen
import com.example.ui.screens.StudyGuideScreen
import com.example.ui.screens.StudyTimerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SurfaceSlate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable Edge-to-Edge display
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val database = AppDatabase.getInstance(context)
                val repository = ExamPrepRepository(database.examPrepDao())

                val viewModel: ExamPrepViewModel = viewModel(
                    factory = ExamPrepViewModelFactory(repository)
                )

                MainScaffold(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(viewModel: ExamPrepViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val isSeeding by viewModel.isSeeding.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "10th GRADE EXAM PREP",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(), // Support Notch Safe Area drawing on gesture screens
                containerColor = SurfaceSlate,
                tonalElevation = 8.dp
            ) {
                // Tab 1: GUIDE
                NavigationBarItem(
                    selected = currentTab == PrepTab.GUIDE,
                    onClick = { viewModel.selectTab(PrepTab.GUIDE) },
                    icon = { Icon(imageVector = Icons.Default.ImportContacts, contentDescription = "Syllabus Notes") },
                    label = { Text("Study Guide") },
                    colors = NavigationBarItemColors(),
                    modifier = Modifier.testTag("nav_tab_guide")
                )

                // Tab 2: FLASHCARDS
                NavigationBarItem(
                    selected = currentTab == PrepTab.FLASHCARDS,
                    onClick = { viewModel.selectTab(PrepTab.FLASHCARDS) },
                    icon = { Icon(imageVector = Icons.Default.Style, contentDescription = "Active Flashcards") },
                    label = { Text("Flashcards") },
                    colors = NavigationBarItemColors(),
                    modifier = Modifier.testTag("nav_tab_flashcards")
                )

                // Tab 3: TESTS
                NavigationBarItem(
                    selected = currentTab == PrepTab.TESTS,
                    onClick = { viewModel.selectTab(PrepTab.TESTS) },
                    icon = { Icon(imageVector = Icons.Default.Quiz, contentDescription = "Practice Examination") },
                    label = { Text("Practice Tests") },
                    colors = NavigationBarItemColors(),
                    modifier = Modifier.testTag("nav_tab_tests")
                )

                // Tab 4: TIMER
                NavigationBarItem(
                    selected = currentTab == PrepTab.TIMER,
                    onClick = { viewModel.selectTab(PrepTab.TIMER) },
                    icon = { Icon(imageVector = Icons.Default.Timer, contentDescription = "Focus Station Timer") },
                    label = { Text("Study Clock") },
                    colors = NavigationBarItemColors(),
                    modifier = Modifier.testTag("nav_tab_timer")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (isSeeding) {
                // Show a clean elegant loader while database is pre-populating on first run
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Loading 10th Grade Study Syllabus...",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            } else {
                // Clean transition anim between views
                Crossfade(
                    targetState = currentTab,
                    animationSpec = tween(durationMillis = 200),
                    label = "Tab Transition"
                ) { tab ->
                    when (tab) {
                        PrepTab.GUIDE -> StudyGuideScreen(viewModel)
                        PrepTab.FLASHCARDS -> FlashcardsScreen(viewModel)
                        PrepTab.TESTS -> PracticeTestsScreen(viewModel)
                        PrepTab.TIMER -> StudyTimerScreen(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun NavigationBarItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
    selectedTextColor = MaterialTheme.colorScheme.primary,
    indicatorColor = MaterialTheme.colorScheme.primary,
    unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
    unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
)
