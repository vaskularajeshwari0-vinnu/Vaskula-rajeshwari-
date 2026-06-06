package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class PrepTab {
    GUIDE,
    FLASHCARDS,
    TESTS,
    TIMER
}

enum class QuizState {
    IDLE,
    RUNNING,
    COMPLETED
}

class ExamPrepViewModel(private val repository: ExamPrepRepository) : ViewModel() {

    // Active Navigation
    private val _currentTab = MutableStateFlow(PrepTab.GUIDE)
    val currentTab: StateFlow<PrepTab> = _currentTab.asStateFlow()

    fun selectTab(tab: PrepTab) {
        _currentTab.value = tab
    }

    // Database Initialization state
    private val _isSeeding = MutableStateFlow(true)
    val isSeeding: StateFlow<Boolean> = _isSeeding.asStateFlow()

    init {
        viewModelScope.launch {
            _isSeeding.value = true
            DatabaseSeeder.seedDatabaseIfEmpty(repository)
            _isSeeding.value = false
        }
    }

    // Active Filter
    private val _selectedSubject = MutableStateFlow("All")
    val selectedSubject: StateFlow<String> = _selectedSubject.asStateFlow()

    fun selectSubject(subject: String) {
        _selectedSubject.value = subject
    }

    // --- Core Data Flows ---
    val studyNotes: StateFlow<List<StudyNote>> = _selectedSubject
        .flatMapLatest { subject ->
            if (subject == "All") repository.allNotes else repository.getNotesBySubject(subject)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val flashcards: StateFlow<List<Flashcard>> = _selectedSubject
        .flatMapLatest { subject ->
            if (subject == "All") repository.allFlashcards else repository.getFlashcardsBySubject(subject)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timerSessions: StateFlow<List<TimerSession>> = repository.allTimerSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val testResults: StateFlow<List<TestResult>> = repository.allTestResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- Note Details Screen ---
    private val _activeNoteDetails = MutableStateFlow<StudyNote?>(null)
    val activeNoteDetails: StateFlow<StudyNote?> = _activeNoteDetails.asStateFlow()

    fun viewNoteDetails(note: StudyNote?) {
        _activeNoteDetails.value = note
    }

    fun toggleNoteCompleted(noteId: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateNoteCompleted(noteId, isCompleted)
            // Sync details if viewing active
            val active = _activeNoteDetails.value
            if (active != null && active.id == noteId) {
                _activeNoteDetails.value = active.copy(isCompleted = isCompleted)
            }
        }
    }


    // --- Flashcards Carousel state ---
    private val _currentCardIndex = MutableStateFlow(0)
    val currentCardIndex: StateFlow<Int> = _currentCardIndex.asStateFlow()

    private val _isCardFlipped = MutableStateFlow(false)
    val isCardFlipped: StateFlow<Boolean> = _isCardFlipped.asStateFlow()

    fun flipCard() {
        _isCardFlipped.value = !_isCardFlipped.value
    }

    fun nextCard(cardsSize: Int) {
        if (cardsSize > 0) {
            _currentCardIndex.value = (_currentCardIndex.value + 1) % cardsSize
            _isCardFlipped.value = false
        }
    }

    fun prevCard(cardsSize: Int) {
        if (cardsSize > 0) {
            _currentCardIndex.value = (cardsSize + _currentCardIndex.value - 1) % cardsSize
            _isCardFlipped.value = false
        }
    }

    fun toggleFlashcardStarred(cardId: Int, isStarred: Boolean) {
        viewModelScope.launch {
            repository.updateFlashcardStarred(cardId, isStarred)
        }
    }

    fun addCustomFlashcard(subject: String, topic: String, front: String, back: String) {
        viewModelScope.launch {
            val newCard = Flashcard(
                subject = subject,
                topic = topic,
                front = front,
                back = back,
                isUserCreated = true
            )
            repository.insertFlashcard(newCard)
            _currentCardIndex.value = 0
            _isCardFlipped.value = false
        }
    }

    fun deleteCustomFlashcard(cardId: Int) {
        viewModelScope.launch {
            repository.deleteFlashcard(cardId)
            _currentCardIndex.value = 0
            _isCardFlipped.value = false
        }
    }


    // --- Practice Quiz (Exam Engine) state ---
    private val _testSubject = MutableStateFlow<String?>(null)
    val testSubject: StateFlow<String?> = _testSubject.asStateFlow()

    private val _quizState = MutableStateFlow(QuizState.IDLE)
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()

    private val _activeQuestions = MutableStateFlow<List<TestQuestion>>(emptyList())
    val activeQuestions: StateFlow<List<TestQuestion>> = _activeQuestions.asStateFlow()

    private val _activeQuestionIndex = MutableStateFlow(0)
    val activeQuestionIndex: StateFlow<Int> = _activeQuestionIndex.asStateFlow()

    private val _selectedAnswers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val selectedAnswers: StateFlow<Map<Int, String>> = _selectedAnswers.asStateFlow()

    private val _quizSecondsRemaining = MutableStateFlow(600) // 10 minutes standard
    val quizSecondsRemaining: StateFlow<Int> = _quizSecondsRemaining.asStateFlow()

    private var quizTimerJob: Job? = null

    fun startPracticeTest(subject: String) {
        viewModelScope.launch {
            val loadedQuestions = repository.getQuestionsBySubjectOnce(subject)
            if (loadedQuestions.isNotEmpty()) {
                _testSubject.value = subject
                _activeQuestions.value = loadedQuestions.take(10) // Limit to 10 questions per test
                _activeQuestionIndex.value = 0
                _selectedAnswers.value = emptyMap()
                _quizSecondsRemaining.value = 600
                _quizState.value = QuizState.RUNNING
                startQuizCountdown()
            }
        }
    }

    private fun startQuizCountdown() {
        quizTimerJob?.cancel()
        quizTimerJob = viewModelScope.launch {
            while (_quizSecondsRemaining.value > 0 && _quizState.value == QuizState.RUNNING) {
                delay(1000)
                _quizSecondsRemaining.value -= 1
            }
            if (_quizSecondsRemaining.value == 0 && _quizState.value == QuizState.RUNNING) {
                submitPracticeTest()
            }
        }
    }

    fun selectQuizAnswer(questionIndex: Int, option: String) {
        val current = _selectedAnswers.value.toMutableMap()
        current[questionIndex] = option
        _selectedAnswers.value = current
    }

    fun nextQuizQuestion() {
        if (_activeQuestionIndex.value < _activeQuestions.value.size - 1) {
            _activeQuestionIndex.value += 1
        }
    }

    fun prevQuizQuestion() {
        if (_activeQuestionIndex.value > 0) {
            _activeQuestionIndex.value -= 1
        }
    }

    fun scoreCalculation(): Int {
        var correctCount = 0
        val questions = _activeQuestions.value
        val answers = _selectedAnswers.value
        for (i in questions.indices) {
            if (answers[i] == questions[i].correctOption) {
                correctCount++
            }
        }
        return correctCount
    }

    fun submitPracticeTest() {
        quizTimerJob?.cancel()
        _quizState.value = QuizState.COMPLETED
        val subject = _testSubject.value ?: "General"
        val score = scoreCalculation()
        val total = _activeQuestions.value.size
        viewModelScope.launch {
            repository.insertTestResult(
                TestResult(
                    subject = subject,
                    score = score,
                    totalQuestions = total
                )
            )
        }
    }

    fun exitQuiz() {
        quizTimerJob?.cancel()
        _quizState.value = QuizState.IDLE
        _testSubject.value = null
        _activeQuestions.value = emptyList()
        _activeQuestionIndex.value = 0
        _selectedAnswers.value = emptyMap()
    }


    // --- Gemini AI Quiz (Generative Engine) state ---
    enum class AiQuizState {
        IDLE,
        LOADING,
        RUNNING,
        COMPLETED,
        ERROR
    }

    private val _aiSubject = MutableStateFlow<String?>(null)
    val aiSubject: StateFlow<String?> = _aiSubject.asStateFlow()

    private val _aiQuizState = MutableStateFlow(AiQuizState.IDLE)
    val aiQuizState: StateFlow<AiQuizState> = _aiQuizState.asStateFlow()

    private val _aiQuestions = MutableStateFlow<List<TestQuestion>>(emptyList())
    val aiQuestions: StateFlow<List<TestQuestion>> = _aiQuestions.asStateFlow()

    private val _aiCurrentIndex = MutableStateFlow(0)
    val aiCurrentIndex: StateFlow<Int> = _aiCurrentIndex.asStateFlow()

    private val _aiSelectedAnswers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val aiSelectedAnswers: StateFlow<Map<Int, String>> = _aiSelectedAnswers.asStateFlow()

    private val _aiExplanationRevealed = MutableStateFlow<Map<Int, Boolean>>(emptyMap())
    val aiExplanationRevealed: StateFlow<Map<Int, Boolean>> = _aiExplanationRevealed.asStateFlow()

    private val _aiIsUsingFallback = MutableStateFlow(false)
    val aiIsUsingFallback: StateFlow<Boolean> = _aiIsUsingFallback.asStateFlow()

    private val _aiErrorMessage = MutableStateFlow<String?>(null)
    val aiErrorMessage: StateFlow<String?> = _aiErrorMessage.asStateFlow()

    // Support offline fallback sets
    private val fallbackQuestionsMap = mapOf(
        "Science" to listOf(
            TestQuestion(
                id = 3001,
                subject = "Science",
                topic = "Acids, Bases & Salts",
                question = "What is the color of phenolphthalein indicator in an acidic solution?",
                optionA = "Pink",
                optionB = "Red",
                optionC = "Colorless",
                optionD = "Yellow",
                correctOption = "C",
                explanation = "Phenolphthalein remains colorless in acidic or neutral solutions and turns light pink in basic solutions (pH > 8.2)."
            ),
            TestQuestion(
                id = 3002,
                subject = "Science",
                topic = "Electricity",
                question = "Resistance of a cylindrical conductor is directly proportional to its:",
                optionA = "Cross-sectional area",
                optionB = "Length",
                optionC = "Square of diameter",
                optionD = "Temperature difference",
                correctOption = "B",
                explanation = "Resistance R is governed by the formula R = ρ * L / A. It is directly proportional to its length (L) and inversely proportional to its area (A)."
            ),
            TestQuestion(
                id = 3003,
                subject = "Science",
                topic = "Life Processes",
                question = "Which of the following blood vessels carries oxygenated blood from the lungs to the heart?",
                optionA = "Pulmonary Artery",
                optionB = "Pulmonary Vein",
                optionC = "Aorta",
                optionD = "Vena Cava",
                correctOption = "B",
                explanation = "The Pulmonary Vein is the unique vein that carries oxygenated blood from the lungs back to the left atrium of the heart."
            )
        ),
        "Mathematics" to listOf(
            TestQuestion(
                id = 3011,
                subject = "Mathematics",
                topic = "Arithmetic Progressions",
                question = "If the 1st term of an AP is 5 and the common difference is 4, what is the sum of the first 10 terms?",
                optionA = "230",
                optionB = "240",
                optionC = "210",
                optionD = "250",
                correctOption = "A",
                explanation = "S_n = (n/2) * [2a + (n-1)d] => S_10 = 5 * [2(5) + 9(4)] = 5 * [10 + 36] = 5 * 46 = 230."
            ),
            TestQuestion(
                id = 3012,
                subject = "Mathematics",
                topic = "Coordinate Geometry",
                question = "The coordinates of the midpoint of a line segment joining points A(2, -3) and B(6, 5) are:",
                optionA = "(4, 1)",
                optionB = "(4, 2)",
                optionC = "(8, 2)",
                optionD = "(3, 1)",
                correctOption = "A",
                explanation = "Midpoint Formula is x = (x₁ + x₂)/2 & y = (y₁ + y₂)/2. So x = (2+6)/2 = 4 and y = (-3+5)/2 = 1. Therefore, the point is (4, 1)."
            ),
            TestQuestion(
                id = 3013,
                subject = "Mathematics",
                topic = "Trigonometry",
                question = "If sin(θ) = 4/5, what is the value of tan(θ) where θ is an acute angle?",
                optionA = "3/4",
                optionB = "4/3",
                optionC = "3/5",
                optionD = "5/3",
                correctOption = "B",
                explanation = "Since sin(θ) = Opposite/Hypotenuse = 4/5, the Adjacent side of the right triangle is √(5² - 4²) = 3. tan(θ) = Opposite/Adjacent = 4/3."
            )
        ),
        "Social Science" to listOf(
            TestQuestion(
                id = 3021,
                subject = "Social Science",
                topic = "Rise of Nationalism in Europe",
                question = "Who was referred to as the 'Sword of Italian Unification'?",
                optionA = "Giuseppe Garibaldi",
                optionB = "Giuseppe Mazzini",
                optionC = "Count Cavour",
                optionD = "Victor Emmanuel II",
                correctOption = "A",
                explanation = "Giuseppe Garibaldi is dubbed the 'Sword of Italian Unification' due to his military leadership of the Redshirts, while Mazzini was the philosopher and Cavour was the brain/diplomat."
            ),
            TestQuestion(
                id = 3022,
                subject = "Social Science",
                topic = "Sectors of Indian Economy",
                question = "Which sector of the economy is also known as the Primary Sector?",
                optionA = "Agriculture & Allied Sector",
                optionB = "Manufacturing Sector",
                optionC = "Service Sector",
                optionD = "Information Technology Sector",
                correctOption = "A",
                explanation = "The Primary sector involves direct exploitation of natural resources. Examples include agriculture, forestry, mining, and fishing."
            ),
            TestQuestion(
                id = 3023,
                subject = "Social Science",
                topic = "Federalism",
                question = "Which system of government divides power between a central authority and various constituent units?",
                optionA = "Unitary System",
                optionB = "Federalism",
                optionC = "Monarchy",
                optionD = "Anarchy",
                correctOption = "B",
                explanation = "Federalism is a system of government in which sovereignty is constitutionally divided between a central governing authority and constituent political units, like states or provinces."
            )
        ),
        "English" to listOf(
            TestQuestion(
                id = 3031,
                subject = "English",
                topic = "Grammar: Modals",
                question = "Identify the correct modal: 'You ________ drive carefully in standard heavy rainfall.'",
                optionA = "may",
                optionB = "must",
                optionC = "will",
                optionD = "can",
                correctOption = "B",
                explanation = "'Must' represents an absolute necessity or strong obligation, which matches the critical safety caution of driving in heavy rain."
            ),
            TestQuestion(
                id = 3032,
                subject = "English",
                topic = "Indirect Speech",
                question = "What is the correct indirect transformation of: She said, 'I am writing an email.'?",
                optionA = "She said that she is writing an email.",
                optionB = "She said that she was writing an email.",
                optionC = "She said that she wrote an email.",
                optionD = "She says she writing an email.",
                correctOption = "B",
                explanation = "In indirect speech, the present continuous tense ('am writing') changes to past continuous ('was writing') when the reporting verb is in the past tense ('said')."
            ),
            TestQuestion(
                id = 3033,
                subject = "English",
                topic = "Vocabulary/Idioms",
                question = "What is the meaning of the idiom 'To burn the midnight oil'?",
                optionA = "To waste fuel",
                optionB = "To study or work late into the night",
                optionC = "To sleep soundly",
                optionD = "To sleep soundly",
                correctOption = "B",
                explanation = "'To burn the midnight oil' is a classic English idiom meaning to stay up late studying, researching, or working."
            )
        )
    )

    fun startAiQuiz(subject: String) {
        _aiSubject.value = subject
        _aiQuizState.value = AiQuizState.LOADING
        _aiCurrentIndex.value = 0
        _aiSelectedAnswers.value = emptyMap()
        _aiExplanationRevealed.value = emptyMap()
        _aiIsUsingFallback.value = false
        _aiErrorMessage.value = null

        viewModelScope.launch {
            try {
                val questions = repository.fetchQuestionsBySubjectFromGemini(subject)
                _aiQuestions.value = questions
                _aiQuizState.value = AiQuizState.RUNNING
            } catch (e: IllegalArgumentException) {
                // Key missing or placeholder error: fall back to cached demo mode
                val fallbackList = fallbackQuestionsMap[subject] ?: emptyList()
                _aiQuestions.value = fallbackList
                _aiIsUsingFallback.value = true
                _aiQuizState.value = AiQuizState.RUNNING
            } catch (e: Exception) {
                // Other networking errors: inform the user and give them a transition option
                _aiErrorMessage.value = e.localizedMessage ?: "Network connection timeout."
                _aiQuizState.value = AiQuizState.ERROR
            }
        }
    }

    fun startAiQuizFallback() {
        val subject = _aiSubject.value ?: "Science"
        val fallbackList = fallbackQuestionsMap[subject] ?: fallbackQuestionsMap["Science"] ?: emptyList()
        _aiQuestions.value = fallbackList
        _aiIsUsingFallback.value = true
        _aiQuizState.value = AiQuizState.RUNNING
    }

    fun selectAiAnswer(questionIndex: Int, option: String) {
        val revealed = _aiExplanationRevealed.value.toMutableMap()
        if (revealed[questionIndex] == true) return // Lock selection on first attempt

        val answers = _aiSelectedAnswers.value.toMutableMap()
        answers[questionIndex] = option
        _aiSelectedAnswers.value = answers

        revealed[questionIndex] = true
        _aiExplanationRevealed.value = revealed
    }

    fun nextAiQuestion() {
        if (_aiCurrentIndex.value < _aiQuestions.value.size - 1) {
            _aiCurrentIndex.value += 1
        } else {
            // Completed! Commit the score to standard test results as an AI challenge score
            _aiQuizState.value = AiQuizState.COMPLETED
            val subject = _aiSubject.value ?: "General"
            val score = getAiScoreCount()
            val total = _aiQuestions.value.size
            viewModelScope.launch {
                repository.insertTestResult(
                    TestResult(
                        subject = "AI $subject",
                        score = score,
                        totalQuestions = total
                    )
                )
            }
        }
    }

    fun prevAiQuestion() {
        if (_aiCurrentIndex.value > 0) {
            _aiCurrentIndex.value -= 1
        }
    }

    fun exitAiQuiz() {
        _aiQuizState.value = AiQuizState.IDLE
        _aiSubject.value = null
        _aiQuestions.value = emptyList()
        _aiCurrentIndex.value = 0
        _aiSelectedAnswers.value = emptyMap()
        _aiExplanationRevealed.value = emptyMap()
    }

    fun getAiScoreCount(): Int {
        var correct = 0
        val questions = _aiQuestions.value
        val answers = _aiSelectedAnswers.value
        for (i in questions.indices) {
            if (answers[i] == questions[i].correctOption) {
                correct++
            }
        }
        return correct
    }


    // --- Study Timer (Pomodoro Tracker) state ---
    private val _timerSubject = MutableStateFlow("General")
    val timerSubject: StateFlow<String> = _timerSubject.asStateFlow()

    private val _timerMinutes = MutableStateFlow(25) // Default 25 min
    val timerMinutes: StateFlow<Int> = _timerMinutes.asStateFlow()

    private val _timerSecondsLeft = MutableStateFlow(25 * 60)
    val timerSecondsLeft: StateFlow<Int> = _timerSecondsLeft.asStateFlow()

    private val _timerRunning = MutableStateFlow(false)
    val timerRunning: StateFlow<Boolean> = _timerRunning.asStateFlow()

    private val _timerCompleteAction = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val timerCompleteAction: SharedFlow<Unit> = _timerCompleteAction.asSharedFlow()

    private var countdownTimerJob: Job? = null

    fun setTimerDuration(minutes: Int) {
        countdownTimerJob?.cancel()
        _timerRunning.value = false
        _timerMinutes.value = minutes
        _timerSecondsLeft.value = minutes * 60
    }

    fun setTimerSubject(subject: String) {
        _timerSubject.value = subject
    }

    fun toggleStudyTimer() {
        if (_timerRunning.value) {
            pauseStudyTimer()
        } else {
            startStudyTimer()
        }
    }

    private fun startStudyTimer() {
        _timerRunning.value = true
        countdownTimerJob?.cancel()
        countdownTimerJob = viewModelScope.launch {
            while (_timerSecondsLeft.value > 0) {
                delay(1000)
                _timerSecondsLeft.value -= 1
            }
            _timerRunning.value = false
            onStudyTimerComplete()
        }
    }

    fun pauseStudyTimer() {
        _timerRunning.value = false
        countdownTimerJob?.cancel()
    }

    fun resetStudyTimer() {
        countdownTimerJob?.cancel()
        _timerRunning.value = false
        _timerSecondsLeft.value = _timerMinutes.value * 60
    }

    private suspend fun onStudyTimerComplete() {
        val focusMin = _timerMinutes.value
        val subject = _timerSubject.value
        // Save focus record to DB
        repository.insertTimerSession(
            TimerSession(
                minutes = focusMin,
                subject = subject
            )
        )
        _timerCompleteAction.emit(Unit)
        // Reset timer
        _timerSecondsLeft.value = _timerMinutes.value * 60
    }

    override fun onCleared() {
        super.onCleared()
        countdownTimerJob?.cancel()
        quizTimerJob?.cancel()
    }
}

class ExamPrepViewModelFactory(private val repository: ExamPrepRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExamPrepViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExamPrepViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
