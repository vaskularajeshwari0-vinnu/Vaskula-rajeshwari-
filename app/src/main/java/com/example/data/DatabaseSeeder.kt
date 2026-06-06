package com.example.data

import kotlinx.coroutines.flow.first

object DatabaseSeeder {

    suspend fun seedDatabaseIfEmpty(repository: ExamPrepRepository) {
        // Check if DB is already seeded by counting study notes
        val existingNotes = repository.allNotes.first()
        if (existingNotes.isNotEmpty()) {
            return
        }

        // --- 1. SEED STUDY NOTES ---
        val notes = listOf(
            StudyNote(
                subject = "Science",
                topic = "Chemical Reactions & Equations",
                summary = "Balancing equations, types of reactions (combination, decomposition, oxidation, etc.) and basic chemical laws.",
                details = "• Chemical Equation: Symbolic representation of a reaction using chemical formulae.\n" +
                        "• Law of Conservation of Mass: Matter/mass cannot be created or destroyed. Hence, both sides of an equation must have equal atoms of each element.\n" +
                        "• Combination Reaction: Two / more reactants combine to form a single product. (e.g., Burning of coal: C + O₂ → CO₂).\n" +
                        "• Decomposition Reaction: Single reactant breaks down to give simpler products. Requires Energy in the form of Heat (Thermal), Light (Photolytic), or Electricity (Electrolytic).\n" +
                        "• Displacement & Double Displacement: More reactive element displaces a less reactive element. Double displacement involves an exchange of ions.\n" +
                        "• Oxidation: Addition of oxygen or loss of hydrogen.\n" +
                        "• Reduction: Loss of oxygen or gain of hydrogen."
            ),
            StudyNote(
                subject = "Science",
                topic = "Carbon & Its Compounds",
                summary = "Covalent bonding in carbon compounds, versatile nature of carbon, homologous series, and functional groups.",
                details = "• Covalent Bond: Interatomic bond formed by sharing of valence electrons between atoms.\n" +
                        "• Versatility of Carbon:\n" +
                        "  1. Catenation: The unique ability to form long carbon-carbon covalent bonds, chains, or structures.\n" +
                        "  2. Tetravalency: Valency of 4 allows bonding with hydrogen, oxygen, nitrogen, and halogens.\n" +
                        "• Saturated Hydrocarbons: Single covalent bonds (Alkanes: C_n H_{2n+2}).\n" +
                        "• Unsaturated Hydrocarbons: Double bonds (Alkenes: C_n H_{2n}) or triple bonds (Alkynes: C_n H_{2n-2}).\n" +
                        "• Homologous Series: A series of compounds with same functional group, where successive members differ by a -CH₂ group (~14 u mass difference)."
            ),
            StudyNote(
                subject = "Mathematics",
                topic = "Quadratic Equations",
                summary = "Solving ax² + bx + c = 0, using factorization, quadratic formula, and analyzing the discriminant.",
                details = "• Standard Form: ax² + bx + c = 0, where a, b, c are real numbers and a ≠ 0.\n" +
                        "• Quadratic Formula: x = [-b ± √(b² - 4ac)] / 2a\n" +
                        "• Discriminant (D): D = b² - 4ac\n" +
                        "  - If D > 0: Two distinct real roots.\n" +
                        "  - If D = 0: Two equal real roots (roots are -b / 2a).\n" +
                        "  - If D < 0: No real roots (roots are complex).\n" +
                        "• Factorization Method: Splitting the middle term bx into two terms whose product is equal to (a · c)x²."
            ),
            StudyNote(
                subject = "Mathematics",
                topic = "Arithmetic Progressions",
                summary = "Understanding sequences where consecutive terms differ by a common value. n-th term and sum formulas.",
                details = "• Standard Form of AP: a, a+d, a+2d, a+3d, ... where 'a' is first term & 'd' is common difference.\n" +
                        "• n-th Term (a_n): a_n = a + (n - 1)d\n" +
                        "• Sum of First n Terms (S_n):\n" +
                        "  - S_n = (n/2) · [2a + (n - 1)d]\n" +
                        "  - S_n = (n/2) · [a + l], where 'l' is the last term (a_n).\n" +
                        "• Finding Common Difference: d = a_k - a_{k-1}. It can be positive, negative, or zero."
            ),
            StudyNote(
                subject = "Social Science",
                topic = "Nationalism in India",
                summary = "Satyagraha, Jallianwala Bagh, Non-Cooperation and Civil Disobedience movements, and the salt march.",
                details = "• Satyagraha: Truth-force based on non-violence advocated by Mahatma Gandhi. Strategic early Satyagrahas: Champaran (1917), Kheda (1917), Ahmedabad (1918).\n" +
                        "• Rowlatt Act (1919): Gave massive power to arrest people for up to 2 years without trial. Induced nationwide Mahatma Gandhi hartal from April 6, 1919.\n" +
                        "• Jallianwala Bagh Massacre: On April 13, 1919, General Dyer opened fire on a peaceful crowd assembled for Baisakhi, killing hundreds.\n" +
                        "• Non-Cooperation Movement (1920-1922): Encouraged boycotting of foreign products, schools, and offices. Halted after the violent Chauri Chaura police station burn incident (1922).\n" +
                        "• Salt March & Civil Disobedience (1930): Gandhiji marched 240 miles from Sabarmati to Dandi to break the British salt monopoly, starting a massive resistance."
            ),
            StudyNote(
                subject = "English",
                topic = "Active & Passive Voice",
                summary = "Core sentence transformation rules to shift focus between the action doer and the receiver.",
                details = "• Active Voice: Subject is the actor. Format: [Subject] + [Verb] + [Object]. (e.g., 'The student wrote an essay.')\n" +
                        "• Passive Voice: Object is acted upon. Format: [Object] + [Auxiliary Verb (appropriate form of be)] + [V3 (Past Participle)] + [by] + [Subject]. (e.g., 'An essay was written by the student.')\n" +
                        "• Tense Shifts in Passive Voice:\n" +
                        "  - Simple Present: is/are/am + V3\n" +
                        "  - Simple Past: was/were + V3\n" +
                        "  - Present Continuous: is/are being + V3\n" +
                        "  - Present Perfect: has/have been + V3\n" +
                        "• Note: Intransitive verbs (verbs without direct objects, like 'sleep', 'go') cannot be transformed into the passive voice."
            )
        )

        for (note in notes) {
            repository.insertNote(note)
        }

        // --- 2. SEED FLASHCARDS ---
        val flashcards = listOf(
            // Science Cards
            Flashcard(
                subject = "Science",
                topic = "Chemical Reactions",
                front = "What is a catalyst?",
                back = "A catalyst is a chemical substance that increases the rate of chemical reaction without itself undergoing any permanent chemical change."
            ),
            Flashcard(
                subject = "Science",
                topic = "Chemical Reactions",
                front = "What color does white Silver Chloride turn when exposed to sunlight?",
                back = "It turns grey due to decomposition under sunlight (photolysis) breaking down into silver metal and chlorine gas (2AgCl → 2Ag + Cl₂)."
            ),
            Flashcard(
                subject = "Science",
                topic = "Carbon Compounds",
                front = "What is a Homologous Series?",
                back = "A family of organic compounds having the same functional group and chemical properties, where successive members differ by a -CH₂ group and 14 atomic mass units."
            ),
            Flashcard(
                subject = "Science",
                topic = "Carbon Compounds",
                front = "Why doesn't carbon form ionic bonds easily?",
                back = "Carbon has 4 electrons in its outer shell. It cannot lose 4 electrons (requires too much energy) or gain 4 electrons (carbon nucleus with 6 protons cannot hold 10 electrons). Hence, it shares electrons instead."
            ),

            // Math Cards
            Flashcard(
                subject = "Mathematics",
                topic = "Quadratic Equations",
                front = "What does a negative discriminant tell you about the roots of a quadratic equation?",
                back = "A negative discriminant (D < 0) indicates that the quadratic equation has NO real roots—its roots are complex/imaginary numeric conjugates."
            ),
            Flashcard(
                subject = "Mathematics",
                topic = "Quadratic Equations",
                front = "What is the relation between the coefficients and the sum of roots in ax² + bx + c = 0?",
                back = "The sum of roots (α + β) is equal to -b / a (minus coefficient of x divided by coefficient of x²)."
            ),
            Flashcard(
                subject = "Mathematics",
                topic = "Arithmetic Progressions",
                front = "If consecutive terms are a, b, and c in an Arithmetic Progression, what is b?",
                back = "b is the arithmetic mean of a and c: b = (a + c) / 2."
            ),
            Flashcard(
                subject = "Mathematics",
                topic = "Arithmetic Progressions",
                front = "What is the common difference if the n-th term of an AP is given by a_n = 3n + 5?",
                back = "The common difference d is 3 (for successive terms, a₁=8, a₂=11, a₃=14; d = 11-8 = 3)."
            ),

            // Social Science Cards
            Flashcard(
                subject = "Social Science",
                topic = "Nationalism in India",
                front = "Who was the author of the famous book 'Hind Swaraj'?",
                back = "Mahatma Gandhi, published in 1909, discussing the principles of passive resistance and self-governance."
            ),
            Flashcard(
                subject = "Social Science",
                topic = "Nationalism in India",
                front = "What was the significance of the Poona Pact of September 1932?",
                back = "It resolved differences between Mahatma Gandhi and Dr. B.R. Ambedkar by granting reserved seats to depressed classes in provincial/central legislatures instead of separate electorates."
            ),

            // English Cards
            Flashcard(
                subject = "English",
                topic = "Grammar",
                front = "Convert Active to Passive: 'People speak English all over the world.'",
                back = "Passive: 'English is spoken all over the world.'"
            ),
            Flashcard(
                subject = "English",
                topic = "Grammar",
                front = "Can you make passive transition for: 'He went to school.'?",
                back = "No! 'Went' is an intransitive verb (does not have a direct object), so it cannot be converted into the passive voice."
            )
        )

        for (fc in flashcards) {
            repository.insertFlashcard(fc)
        }

        // --- 3. SEED PRACTICE QUESTIONS ---
        val questions = listOf(
            // Science Questions
            TestQuestion(
                subject = "Science",
                topic = "Chemical Reactions",
                question = "When zinc reacts with dilute sulfuric acid, which gas is evolved with a clean pop sound?",
                optionA = "Oxygen",
                optionB = "Carbon Dioxide",
                optionC = "Hydrogen",
                optionD = "Nitrogen",
                correctOption = "C",
                explanation = "Zinc metal displaces hydrogen from sulfuric acid: Zn + H₂SO₄ → ZnSO₄ + H₂. Hydrogen burns with a characteristic pop sound when tested."
            ),
            TestQuestion(
                subject = "Science",
                topic = "Chemical Reactions",
                question = "What type of chemical reaction is the respiration process?",
                optionA = "Endothermic Reaction",
                optionB = "Exothermic Reaction",
                optionC = "Combination Reaction",
                optionD = "Reduction Reaction",
                correctOption = "B",
                explanation = "Respiration is an exothermic reaction because glucose combines with oxygen inside our cells, releasing mechanical and thermal energy (ATP) into our body."
            ),
            TestQuestion(
                subject = "Science",
                topic = "Carbon Compounds",
                question = "Which hydrocarbon family is represented by the formula C_n H_{2n-2}?",
                optionA = "Alkanes",
                optionB = "Alkenes",
                optionC = "Alkynes",
                optionD = "Alcohols",
                correctOption = "C",
                explanation = "Alkynes contain at least one triple covalent bond between carbon atoms and obey the general formula C_n H_{2n-2}."
            ),
            TestQuestion(
                subject = "Science",
                topic = "Carbon Compounds",
                question = "What functional group is present in CH₃COCH₃ (Acetone / Propanone)?",
                optionA = "Aldehyde",
                optionB = "Ketone",
                optionC = "Carboxylic Acid",
                optionD = "Ether",
                correctOption = "B",
                explanation = "The presence of standard (>C=O) double-bonded carbon and oxygen between two carbon groups denotes a Ketone family."
            ),

            // Math Questions
            TestQuestion(
                subject = "Mathematics",
                topic = "Quadratic Equations",
                question = "What is the discriminant of the quadratic equation: x² - 5x + 6 = 0?",
                optionA = "12",
                optionB = "1",
                optionC = "5",
                optionD = "0",
                correctOption = "B",
                explanation = "D = b² - 4ac = (-5)² - 4(1)(6) = 25 - 24 = 1. Since D = 1, there are two distinct real roots."
            ),
            TestQuestion(
                subject = "Mathematics",
                topic = "Quadratic Equations",
                question = "If the roots of the equation kx² + 4x + 1 = 0 are real and equal, find the value of k.",
                optionA = "2",
                optionB = "1",
                optionC = "4",
                optionD = "8",
                correctOption = "C",
                explanation = "For equal roots, D = 0 => b² - 4ac = 0 => 4² - 4(k)(1) = 0 => 16 - 4k = 0 => k = 4."
            ),
            TestQuestion(
                subject = "Mathematics",
                topic = "Arithmetic Progressions",
                question = "Find the sum of the first 20 terms of the AP: 2, 7, 12, 17, ...",
                optionA = "990",
                optionB = "1020",
                optionC = "1100",
                optionD = "950",
                correctOption = "A",
                explanation = "Here a=2, d=5, n=20. S_20 = (20/2) * [2(2) + (19)(5)] = 10 * [4 + 95] = 10 * 99 = 990."
            ),
            TestQuestion(
                subject = "Mathematics",
                topic = "Arithmetic Progressions",
                question = "Which term of the AP: 21, 18, 15, ... is -81?",
                optionA = "28th term",
                optionB = "35th term",
                optionC = "34th term",
                optionD = "30th term",
                correctOption = "B",
                explanation = "a=21, d=-3. a_n = a + (n-1)d => -81 = 21 + (n-1)(-3) => -102 = (n-1)(-3) => 34 = n-1 => n = 35."
            ),

            // Social Science Questions
            TestQuestion(
                subject = "Social Science",
                topic = "Nationalism in India",
                question = "Why did Gandhiji launch a nationwide Satyagraha against the Rowlatt Act in 1919?",
                optionA = "It taxed salt heavily.",
                optionB = "It allowed detention of political prisoners without trial for 2 years.",
                optionC = "It banned cotton cultivation.",
                optionD = "It restricted religious freedom.",
                correctOption = "B",
                explanation = "The Rowlatt Act authorized the imperial government to arrest and imprison anyone suspected of revolutionary activity without habeas corpus or formal trial for up to 2 years."
            ),
            TestQuestion(
                subject = "Social Science",
                topic = "Nationalism in India",
                question = "By what incident was Mahatma Gandhi's Non-Cooperation Movement abruptly called off in 1922?",
                optionA = "Dandi Salt March",
                optionB = "Rowlatt Satygraha",
                optionC = "Chauri Chaura Violence",
                optionD = "Jallianwala Bagh Row",
                correctOption = "C",
                explanation = "In February 1922, a clash at Chauri Chaura (Gorakhpur) erupted into violence where protestors burned a police station with 22 policemen inside. Committed to non-violence, Gandhiji immediately suspended the movement."
            ),

            // English Questions
            TestQuestion(
                subject = "English",
                topic = "Grammar",
                question = "Identify the passive conversion of: 'The carpenter is repairing the chair.'",
                optionA = "The chair was being repaired by the carpenter.",
                optionB = "The chair is repaired by the carpenter.",
                optionC = "The chair is being repaired by the carpenter.",
                optionD = "The chair has been repaired by the carpenter.",
                correctOption = "C",
                explanation = "The active voice is 'is repairing' (Present Continuous). The correct passive auxiliary construct is 'is being repaired' + past participle."
            ),
            TestQuestion(
                subject = "English",
                topic = "Grammar",
                question = "Convert to passive: 'Did you complete your homework?'",
                optionA = "Is your homework completed by you?",
                optionB = "Was your homework completed by you?",
                optionC = "Had your homework been completed with you?",
                optionD = "Your homework was completed by you?",
                correctOption = "B",
                explanation = "Active 'Did you complete' is Simple Past. The passive interrogative helper is 'Was [object] + V3' which transforms it into 'Was your homework completed by you?'"
            )
        )

        for (q in questions) {
            repository.insertQuestion(q)
        }
    }
}
