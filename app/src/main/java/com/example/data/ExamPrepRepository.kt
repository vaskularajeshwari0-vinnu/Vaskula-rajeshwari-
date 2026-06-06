package com.example.data

import kotlinx.coroutines.flow.Flow

class ExamPrepRepository(private val dao: ExamPrepDao) {
    // Notes
    val allNotes: Flow<List<StudyNote>> = dao.getAllNotes()
    fun getNotesBySubject(subject: String): Flow<List<StudyNote>> = dao.getNotesBySubject(subject)
    suspend fun insertNote(note: StudyNote) = dao.insertNote(note)
    suspend fun updateNoteCompleted(id: Int, isCompleted: Boolean) = dao.updateNoteCompleted(id, isCompleted)

    // Flashcards
    val allFlashcards: Flow<List<Flashcard>> = dao.getAllFlashcards()
    fun getFlashcardsBySubject(subject: String): Flow<List<Flashcard>> = dao.getFlashcardsBySubject(subject)
    suspend fun insertFlashcard(flashcard: Flashcard) = dao.insertFlashcard(flashcard)
    suspend fun updateFlashcardStarred(id: Int, isStarred: Boolean) = dao.updateFlashcardStarred(id, isStarred)
    suspend fun deleteFlashcard(id: Int) = dao.deleteFlashcard(id)

    // Questions
    val allQuestions: Flow<List<TestQuestion>> = dao.getAllQuestions()
    fun getQuestionsBySubjectFlow(subject: String): Flow<List<TestQuestion>> = dao.getQuestionsBySubjectFlow(subject)
    suspend fun getQuestionsBySubjectOnce(subject: String): List<TestQuestion> = dao.getQuestionsBySubjectOnce(subject)
    suspend fun insertQuestion(question: TestQuestion) = dao.insertQuestion(question)

    // Gemini API Questions Fetching
    suspend fun fetchQuestionsBySubjectFromGemini(subject: String): List<TestQuestion> {
        val apiKey = com.example.BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalArgumentException("API Key is missing or default. Add your GEMINI_API_KEY in the AI Studio Secrets panel!")
        }

        val schema = ResponseSchema(
            type = "OBJECT",
            properties = mapOf(
                "questions" to ResponseSchema(
                    type = "ARRAY",
                    items = ResponseSchema(
                        type = "OBJECT",
                        properties = mapOf(
                            "question" to ResponseSchema(type = "STRING", description = "Clear multiple-choice question on $subject appropriate for 10th-grade level."),
                            "optionA" to ResponseSchema(type = "STRING", description = "Option A."),
                            "optionB" to ResponseSchema(type = "STRING", description = "Option B."),
                            "optionC" to ResponseSchema(type = "STRING", description = "Option C."),
                            "optionD" to ResponseSchema(type = "STRING", description = "Option D."),
                            "correctOption" to ResponseSchema(type = "STRING", description = "Correct option code: must be 'A', 'B', 'C', or 'D'."),
                            "explanation" to ResponseSchema(type = "STRING", description = "Scientific, logical description of the correct answer.")
                        ),
                        required = listOf("question", "optionA", "optionB", "optionC", "optionD", "correctOption", "explanation")
                    )
                )
            ),
            required = listOf("questions")
        )

        val prompt = """
            You are an expert Grade 10 CBSE/high-school educator.
            Generate exactly 5 outstanding, high-fidelity multiple-choice questions for the 10th-grade syllabus subject: $subject.
            Topics to cover:
            - If Science: Chemical reactions, life processes, electric current, carbon valencies.
            - If Mathematics: Quadratics, Arithmetic Progressions, Trigonometry ratios.
            - If Social Science: History of Nationalism, sectors of Indian economy, resource geography.
            - If English: Grammar correctness, active/passive voice, direct/indirect transform.

            Make sure questions are academically sound, challenging, and clear.
            Provide four distinct option answers (A, B, C, D) and specify the single true option.
            Return strictly a JSON object matching the requested schema.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(prompt)))),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                responseSchema = schema,
                temperature = 0.7f
            )
        )

        val response = GeminiClient.apiService.generateContent(apiKey, request)
        val textResponse = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw IllegalStateException("Model returned empty or null content response.")

        val geminiQuestions = GeminiClient.parseQuizResponse(textResponse)
            ?: throw IllegalStateException("Failed to parse Gemini JSON output schema.")

        return geminiQuestions.mapIndexed { idx, q ->
            TestQuestion(
                id = 2000 + idx, // Ensure temporary custom ID space
                subject = subject,
                topic = "AI Revision Module",
                question = q.question,
                optionA = q.optionA,
                optionB = q.optionB,
                optionC = q.optionC,
                optionD = q.optionD,
                correctOption = q.correctOption,
                explanation = q.explanation
            )
        }
    }

    // Timer Sessions
    val allTimerSessions: Flow<List<TimerSession>> = dao.getAllSessions()
    suspend fun insertTimerSession(session: TimerSession) = dao.insertTimerSession(session)

    // Test Results
    val allTestResults: Flow<List<TestResult>> = dao.getAllResults()
    suspend fun insertTestResult(result: TestResult) = dao.insertTestResult(result)
}
