package com.example.data.model

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class QuizTopicPack(
    val id: String,
    val subject: String,
    val title: String,
    val level: EducationLevel,
    val questions: List<QuizQuestion>,
    val curriculumTag: String = "General",
    val learningObjective: String = ""
)

data class WalkthroughStep(
    val title: String,
    val body: String,
    val tip: String
)

data class WalkthroughLesson(
    val id: String,
    val subject: String,
    val title: String,
    val level: EducationLevel,
    val videoSearchQuery: String,
    val steps: List<WalkthroughStep>
)

object BlokysCurriculum {

    fun starterDecksFor(level: EducationLevel): List<Triple<String, String, List<String>>> = baseStarterDecksFor(level)

    private fun baseStarterDecksFor(level: EducationLevel): List<Triple<String, String, List<String>>> = when (level) {
        EducationLevel.TK -> listOf(
            Triple(
                "Math",
                "Counting & Shapes",
                listOf(
                    "Triangle||A shape with 3 straight sides and 3 corners",
                    "Circle||A round shape with no corners at all",
                    "Square||4 equal sides and 4 corners",
                    "5 + 2||Count 5 fingers then 2 more: 7!"
                )
            ),
            Triple(
                "English",
                "First Words & Colors",
                listOf(
                    "Elephant||A big gentle animal with a long trunk",
                    "Blue||The color of a clear daytime sky",
                    "Apple||A crunchy red or green fruit",
                    "Sun||The bright yellow star in our sky"
                )
            )
        )
        EducationLevel.SD -> listOf(
            Triple(
                "Math",
                "Fractions & Multiplication",
                listOf(
                    "1/2 + 1/4||Convert 1/2 to 2/4, then 2/4 + 1/4 = 3/4",
                    "7 x 8||56 (Think: 5-6 = 7 x 8!)",
                    "Perimeter of a Square||4 x side length",
                    "Area of a Rectangle||Length x Width"
                )
            ),
            Triple(
                "Science",
                "Solar System & Matter",
                listOf(
                    "Photosynthesis||How green plants make food using sunlight, water, and CO2",
                    "Evaporation||When liquid water warms up and turns into water vapor",
                    "Mercury||The smallest planet and closest to the Sun",
                    "Herbivore||An animal that eats only plants"
                )
            )
        )
        EducationLevel.SMP -> listOf(
            Triple(
                "Math",
                "Linear Equations & Geometry",
                listOf(
                    "Pythagorean Theorem||a² + b² = c² for right-angled triangles",
                    "Slope (m)||(y₂ - y₁) / (x₂ - x₁)",
                    "Linear Equation||An equation of the form ax + b = c",
                    "Sum of Triangle Angles||Always equals 180 degrees"
                )
            ),
            Triple(
                "Geography",
                "Earth Layers & Climate",
                listOf(
                    "Lithosphere||The rigid outer crust and upper mantle of Earth",
                    "Equator||0° latitude line dividing Northern and Southern hemispheres",
                    "Monsoon||Seasonal wind pattern bringing wet and dry seasons",
                    "Archipelago||A group or chain of islands (like Indonesia!)"
                )
            )
        )
        EducationLevel.SMA -> listOf(
            Triple(
                "Math",
                "Functions & Calculus Intro",
                listOf(
                    "Derivative of xⁿ||n · x^(n-1) (Power Rule)",
                    "Logarithm Identity||log_a(x · y) = log_a(x) + log_a(y)",
                    "Quadratic Formula||x = (-b ± √(b² - 4ac)) / 2a",
                    "sin²θ + cos²θ||Always equals 1"
                )
            ),
            Triple(
                "Science",
                "Cell Biology & Kinematics",
                listOf(
                    "Newton's Second Law||Force equals mass times acceleration (F = m · a)",
                    "Mitochondria||Organelle that produces ATP energy via cellular respiration",
                    "Ohm's Law||Voltage = Current x Resistance (V = I · R)",
                    "Mitosis||Cell division producing two genetically identical daughter cells"
                )
            )
        )
    } + BlokysNewSubjectsCurriculum.starterDecksFor(level)

    fun quizzesFor(
        level: EducationLevel,
        curriculum: String? = null,
        grade: String? = null,
        preferredSubjects: List<String> = emptyList()
    ): List<QuizTopicPack> {
        val track = CurriculumTrack.fromRaw(curriculum)
        val trackPacks = BlokysCurriculumTrackPacks.packsFor(level, track, grade)
        val allPacks = (
            trackPacks +
                baseQuizzesFor(level) +
                BlokysNewSubjectsCurriculum.quizzesFor(level) +
                BlokysExtendedQuizzes.additionalSubjectPacksFor(level)
            )
            .distinctBy { it.id }
            .map { BlokysExtendedQuizzes.enrichPack(it, track, grade) }

        val preferredSet = preferredSubjects.map { it.trim().lowercase() }.toSet()
        return allPacks.sortedWith(
            compareByDescending<QuizTopicPack> {
                it.id.startsWith("km_") ||
                    it.id.startsWith("cam_") ||
                    it.id.startsWith("edexcel_") ||
                    it.id.startsWith("k13_") ||
                    it.id.startsWith("ib_")
            }.thenByDescending { pack ->
                pack.subject.lowercase() in preferredSet
            }
        )
    }

    private fun baseQuizzesFor(level: EducationLevel): List<QuizTopicPack> = when (level) {
        EducationLevel.TK -> listOf(
            QuizTopicPack(
                id = "tk_math_1",
                subject = "Math",
                title = "Fun Counting & Shapes",
                level = EducationLevel.TK,
                questions = listOf(
                    QuizQuestion("How many sides does a triangle have?", listOf("2", "3", "4", "5"), 1, "Tri means 3! A triangle has 3 sides."),
                    QuizQuestion("If Acil has 3 apples and gets 2 more, how many apples are there?", listOf("4", "5", "6", "3"), 1, "3 + 2 = 5 apples."),
                    QuizQuestion("Which shape is round like a ball?", listOf("Square", "Circle", "Triangle", "Star"), 1, "A circle is completely round with no corners.")
                )
            ),
            QuizTopicPack(
                id = "tk_eng_1",
                subject = "English",
                title = "Animal & Sky Words",
                level = EducationLevel.TK,
                questions = listOf(
                    QuizQuestion("What color is the sky on a sunny day?", listOf("Green", "Blue", "Purple", "Black"), 1, "A sunny daytime sky is blue!"),
                    QuizQuestion("Which word starts with the letter E?", listOf("Cat", "Dog", "Elephant", "Ball"), 2, "Elephant starts with E!"),
                    QuizQuestion("What do we see shining in the sky during the day?", listOf("Sun", "Pillow", "Shoe", "Spoon"), 0, "The Sun shines brightly during the day.")
                )
            )
        )
        EducationLevel.SD -> listOf(
            QuizTopicPack(
                id = "sd_math_1",
                subject = "Math",
                title = "Fractions & Times Tables",
                level = EducationLevel.SD,
                questions = listOf(
                    QuizQuestion("What is 1/2 + 1/4?", listOf("2/6", "3/4", "1/4", "2/4"), 1, "1/2 is equal to 2/4, and 2/4 + 1/4 = 3/4."),
                    QuizQuestion("What is 8 × 7?", listOf("54", "56", "48", "63"), 1, "8 multiplied by 7 equals 56."),
                    QuizQuestion("A square has sides of 5 cm. What is its perimeter?", listOf("10 cm", "20 cm", "25 cm", "15 cm"), 1, "Perimeter = 4 × 5 cm = 20 cm.")
                )
            ),
            QuizTopicPack(
                id = "sd_sci_1",
                subject = "Science",
                title = "Plants & Water Cycle",
                level = EducationLevel.SD,
                questions = listOf(
                    QuizQuestion("What gas do plants take in during photosynthesis?", listOf("Oxygen", "Carbon Dioxide", "Nitrogen", "Helium"), 1, "Plants absorb carbon dioxide and release oxygen."),
                    QuizQuestion("What happens when liquid water heats up and rises as vapor?", listOf("Freezing", "Evaporation", "Melting", "Condensation"), 1, "Evaporation turns liquid water into water vapor."),
                    QuizQuestion("Which planet is known as the Red Planet?", listOf("Venus", "Mars", "Saturn", "Neptune"), 1, "Mars looks red because of iron oxide dust on its surface.")
                )
            )
        )
        EducationLevel.SMP -> listOf(
            QuizTopicPack(
                id = "smp_math_1",
                subject = "Math",
                title = "Algebra & Right Triangles",
                level = EducationLevel.SMP,
                questions = listOf(
                    QuizQuestion("Solve for x: 3x + 5 = 20", listOf("3", "5", "7", "15"), 1, "Subtract 5 to get 3x = 15, then divide by 3: x = 5."),
                    QuizQuestion("A right triangle has legs 6 cm and 8 cm. What is the hypotenuse?", listOf("10 cm", "12 cm", "14 cm", "9 cm"), 0, "√(6² + 8²) = √(36 + 64) = √100 = 10 cm."),
                    QuizQuestion("What is the slope of the line y = -2x + 7?", listOf("7", "2", "-2", "-7"), 2, "In y = mx + b, m is the slope, so m = -2.")
                )
            ),
            QuizTopicPack(
                id = "smp_geo_1",
                subject = "Geography",
                title = "Earth & Climate Zones",
                level = EducationLevel.SMP,
                questions = listOf(
                    QuizQuestion("Which imaginary line sits at 0° latitude?", listOf("Prime Meridian", "Equator", "Tropic of Cancer", "Arctic Circle"), 1, "The Equator is at 0° latitude."),
                    QuizQuestion("What type of plate boundary creates deep ocean trenches?", listOf("Divergent", "Convergent", "Transform", "Static"), 1, "Convergent subduction zones pull one plate beneath another."),
                    QuizQuestion("Which wind system drives seasonal wet and dry periods in Southeast Asia?", listOf("Trade Winds", "Monsoon", "Jet Stream", "Polar Easterlies"), 1, "Monsoon winds reverse direction seasonally.")
                )
            )
        )
        EducationLevel.SMA -> listOf(
            QuizTopicPack(
                id = "sma_math_1",
                subject = "Math",
                title = "Quadratics & Derivatives",
                level = EducationLevel.SMA,
                questions = listOf(
                    QuizQuestion("What is the derivative of f(x) = 4x³ - 2x?", listOf("12x² - 2", "4x² - 2", "12x³ - 2", "8x²"), 0, "Using the power rule: 3·4x² - 2 = 12x² - 2."),
                    QuizQuestion("What is the value of log₂(32)?", listOf("4", "5", "6", "16"), 1, "Because 2⁵ = 32, log₂(32) = 5."),
                    QuizQuestion("If sin²θ = 0.36, what is cos²θ?", listOf("0.36", "0.64", "0.80", "1.36"), 1, "sin²θ + cos²θ = 1, so cos²θ = 1 - 0.36 = 0.64.")
                )
            ),
            QuizTopicPack(
                id = "sma_sci_1",
                subject = "Science",
                title = "Mechanics & Cell Energy",
                level = EducationLevel.SMA,
                questions = listOf(
                    QuizQuestion("A 4 kg block accelerates at 3 m/s². What is the net force?", listOf("1.33 N", "7 N", "12 N", "24 N"), 2, "By Newton's Second Law: F = m·a = 4 × 3 = 12 N."),
                    QuizQuestion("Which molecule is the primary energy currency produced in mitochondria?", listOf("DNA", "ATP", "Glucose", "NADPH"), 1, "Mitochondria synthesize ATP during cellular respiration."),
                    QuizQuestion("If V = 12V and R = 4Ω, what is the circuit current?", listOf("3 A", "48 A", "8 A", "0.33 A"), 0, "Using Ohm's Law I = V / R = 12 / 4 = 3 A.")
                )
            )
        )
    }

    fun walkthroughsFor(level: EducationLevel): List<WalkthroughLesson> =
        baseWalkthroughsFor(level) + BlokysNewSubjectsCurriculum.walkthroughsFor(level)

    private fun baseWalkthroughsFor(level: EducationLevel): List<WalkthroughLesson> = when (level) {
        EducationLevel.TK -> listOf(
            WalkthroughLesson(
                id = "wt_tk_1",
                subject = "Math",
                title = "Count with Acil's Blocks",
                level = EducationLevel.TK,
                videoSearchQuery = "counting numbers 1 to 10 shapes kids educational",
                steps = listOf(
                    WalkthroughStep("Step 1: Look at the Blocks", "Count out loud slowly while pointing at each block: 1, 2, 3!", "Say each number clearly as you tap."),
                    WalkthroughStep("Step 2: Put Groups Together", "If you have 2 red blocks and 1 blue block, count them all together: 1, 2, 3!", "Adding means putting groups together."),
                    WalkthroughStep("Step 3: Spot Shapes Around You", "Windows are often rectangles, and wheels are circles!", "Look around your room for 1 circle.")
                )
            )
        )
        EducationLevel.SD -> listOf(
            WalkthroughLesson(
                id = "wt_sd_1",
                subject = "Math",
                title = "Mastering Fractions Step-by-Step",
                level = EducationLevel.SD,
                videoSearchQuery = "adding fractions with unlike denominators elementary math",
                steps = listOf(
                    WalkthroughStep("Step 1: Understand Numerator & Denominator", "The bottom number (denominator) shows total equal slices of a pizza. The top number (numerator) shows how many slices you have.", "Picture a pizza cut into 4 equal slices."),
                    WalkthroughStep("Step 2: Match the Bottom Numbers", "To add 1/2 + 1/4, turn 1/2 into 2/4 so both fractions have 4 on the bottom.", "Multiply top and bottom by the same number!"),
                    WalkthroughStep("Step 3: Add the Tops Only", "Now add 2/4 + 1/4 = 3/4. Keep the denominator 4 the same.", "Never add denominators together!")
                )
            ),
            WalkthroughLesson(
                id = "wt_sd_2",
                subject = "Science",
                title = "How the Water Cycle Works",
                level = EducationLevel.SD,
                videoSearchQuery = "water cycle evaporation condensation precipitation kids science",
                steps = listOf(
                    WalkthroughStep("Step 1: Evaporation", "Sun warmth turns river and ocean water into invisible water vapor rising into the sky.", "Think of steam rising from warm water."),
                    WalkthroughStep("Step 2: Condensation", "High in the cool sky, vapor cools into tiny droplets and forms fluffy clouds!", "Clouds are made of millions of tiny droplets."),
                    WalkthroughStep("Step 3: Precipitation", "When droplets grow heavy, they fall back to Earth as rain or snow.", "Water cycles around forever!")
                )
            )
        )
        EducationLevel.SMP -> listOf(
            WalkthroughLesson(
                id = "wt_smp_1",
                subject = "Math",
                title = "Solving Two-Step Linear Equations",
                level = EducationLevel.SMP,
                videoSearchQuery = "solving two step linear equations algebra middle school",
                steps = listOf(
                    WalkthroughStep("Step 1: Goal of Isolation", "We want x alone on one side of the equals sign, like x = 5.", "Treat the equation like a balanced scale."),
                    WalkthroughStep("Step 2: Undo Addition/Subtraction First", "In 2x + 4 = 14, subtract 4 from BOTH sides to get 2x = 10.", "Whatever you do to one side, do to the other."),
                    WalkthroughStep("Step 3: Undo Multiplication/Division", "Divide both sides by 2 to find x = 5. Check: 2(5) + 4 = 14!", "Always plug your answer back in to verify.")
                )
            )
        )
        EducationLevel.SMA -> listOf(
            WalkthroughLesson(
                id = "wt_sma_1",
                subject = "Math",
                title = "Understanding Derivatives Visually",
                level = EducationLevel.SMA,
                videoSearchQuery = "introduction to derivatives power rule high school calculus",
                steps = listOf(
                    WalkthroughStep("Step 1: Rate of Change", "A derivative measures the instantaneous slope of a curve at any single point x.", "Think of a car's speedometer reading right now."),
                    WalkthroughStep("Step 2: The Power Rule", "For f(x) = xⁿ, bring the exponent n to the front and subtract 1 from the exponent: f'(x) = n·x^(n-1).", "For x³, bring down 3 -> 3x²."),
                    WalkthroughStep("Step 3: Constants Disappear", "The slope of a flat constant like +7 is always 0, so its derivative is 0.", "Try finding the derivative of x² + 5x - 3!")
                )
            )
        )
    }
}
