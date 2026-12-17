package com.example.data.model

/**
 * Supplemental questions expanding every BLOKYS quiz pack to 6+ questions with rich explanations,
 * plus additional packs covering English, History, Coding, and Geography across levels.
 */
internal object BlokysExtendedQuizzes {

    fun enrichPack(pack: QuizTopicPack, track: CurriculumTrack, grade: String?): QuizTopicPack {
        val extras = extraQuestionsByPackId[pack.id].orEmpty()
        val combined = (pack.questions + extras).distinctBy { it.question }
        val resolvedTag = if (pack.curriculumTag == "General" && track != CurriculumTrack.GENERAL) {
            when (track) {
                CurriculumTrack.KURIKULUM_MERDEKA -> "Kurikulum Merdeka (${CurriculumTrack.faseLabel(pack.level, grade)})"
                else -> track.shortTag
            }
        } else {
            pack.curriculumTag
        }
        val objective = pack.learningObjective.ifBlank {
            "Aligned with ${track.displayName} • ${pack.level.code} (${grade ?: pack.level.grades.first()})"
        }
        return pack.copy(
            questions = combined,
            curriculumTag = resolvedTag,
            learningObjective = objective
        )
    }

    fun additionalSubjectPacksFor(level: EducationLevel): List<QuizTopicPack> = when (level) {
        EducationLevel.TK -> listOf(
            QuizTopicPack(
                "tk_sci_1", "Science", "Weather, Senses & Nature", level,
                listOf(
                    QuizQuestion("Which body part helps us hear music and birds?", listOf("Nose", "Ears", "Elbows", "Knees"), 1, "Our ears collect sound waves so we can listen!"),
                    QuizQuestion("What falls from gray rain clouds when it is wet outside?", listOf("Sand", "Raindrops", "Leaves", "Feathers"), 1, "Rain clouds hold tiny water droplets that fall as rain."),
                    QuizQuestion("Which season is warm and bright for growing flowers?", listOf("Blizzard", "Sunny Spring", "Midnight", "Storm"), 1, "Warm sunshine and gentle rain help flowers bloom."),
                    QuizQuestion("What does a magnet stick to?", listOf("A wooden spoon", "A metal paperclip", "A pillow", "A rubber ball"), 1, "Magnets attract magnetic metals like iron and steel."),
                    QuizQuestion("Which sense tells us if cocoa is sweet?", listOf("Taste on our tongue", "Hearing", "Blinking", "Clapping"), 0, "Taste buds on our tongue detect sweet, salty, sour, and bitter flavors."),
                    QuizQuestion("What happens to an ice cube in warm sunshine?", listOf("It grows bigger", "It melts into liquid water", "It turns into wood", "It bounces"), 1, "Heat melts solid ice back into liquid water.")
                ),
                curriculumTag = "General",
                learningObjective = "Explore 5 senses, weather patterns, and everyday materials."
            ),
            QuizTopicPack(
                "tk_coding_1", "Coding", "Robot Directions & Logic", level,
                listOf(
                    QuizQuestion("If Acil Robot wants to walk forward, which arrow should we press?", listOf("Up / Forward arrow", "Sleep button", "Backward arrow", "Eraser"), 0, "A forward command moves the robot one step ahead."),
                    QuizQuestion("What should you do if a robot walks into a wall?", listOf("Check and fix the steps (debug)", "Hide the tablet", "Throw away the blocks", "Close your eyes"), 0, "Fixing mistakes in steps is called debugging!"),
                    QuizQuestion("Complete the beat pattern: Clap, Jump, Clap, Jump, Clap, ___", listOf("Sit", "Jump", "Spin", "Wave"), 1, "Repeating loops follow the exact alternating order: Jump comes next."),
                    QuizQuestion("Why do coders put steps in order?", listOf("So computers know what to do first, next, and last", "To make colors darker", "To turn off the screen", "To lose points"), 0, "Computers follow sequential instructions step by step."),
                    QuizQuestion("Which block repeats an action 3 times automatically?", listOf("A Loop block", "A Stop sign", "A Paint brush", "A Speaker"), 0, "A Loop repeats the same instructions without rewriting them."),
                    QuizQuestion("If left turns west and right turns east, which way turns toward the right hand?", listOf("Right turn", "Backward hop", "Stop", "Shrink"), 0, "Right-turn blocks rotate the sprite 90° clockwise.")
                ),
                curriculumTag = "General",
                learningObjective = "Early sequencing, loops, and playful debugging."
            )
        )
        EducationLevel.SD -> listOf(
            QuizTopicPack(
                "sd_eng_1", "English", "Grammar, Tenses & Reading", level,
                listOf(
                    QuizQuestion("Choose the correct verb: 'She ___ to school every morning.'", listOf("walk", "walks", "walking", "walked"), 1, "With singular subject 'She' in simple present tense, add -s: walks."),
                    QuizQuestion("Which word is an adjective (describing word)?", listOf("Quickly", "Bright", "Run", "Classroom"), 1, "'Bright' describes a noun (e.g. a bright star)."),
                    QuizQuestion("What is the past tense of the verb 'go'?", listOf("goed", "going", "went", "goes"), 2, "'Go' is an irregular verb; its past form is 'went'."),
                    QuizQuestion("Choose the correct plural noun for 'child':", listOf("childs", "children", "childes", "childrens"), 1, "'Children' is the irregular plural form of 'child'."),
                    QuizQuestion("Which punctuation mark ends a question?", listOf("Period (.)", "Question mark (?)", "Comma (,)", "Apostrophe (')"), 1, "Questions always end with a question mark (?)."),
                    QuizQuestion("Read: 'Dina studied hard, so she felt confident.' Why did Dina feel confident?", listOf("She forgot her bag", "She studied hard", "She skipped lunch", "It rained outside"), 1, "The word 'so' connects cause (studied hard) to effect (felt confident).")
                ),
                curriculumTag = "General",
                learningObjective = "Master present/past tenses, parts of speech, and reading cause-effect."
            ),
            QuizTopicPack(
                "sd_hist_1", "History", "Indonesian Heroes & Early Kingdoms", level,
                listOf(
                    QuizQuestion("Who proclaimed Indonesian independence on August 17, 1945?", listOf("Soekarno and Mohammad Hatta", "Diponegoro", "Gajah Mada", "R.A. Kartini"), 0, "Ir. Soekarno and Drs. Mohammad Hatta proclaimed independence in Jakarta."),
                    QuizQuestion("Which historical heroine championed education for Indonesian women?", listOf("Cut Nyak Dien", "R.A. Kartini", "Dewi Sartika only", "Martha Tiahahu"), 1, "R.A. Kartini's letters inspired equal education opportunities for girls."),
                    QuizQuestion("Borobudur Temple was built in Central Java during which dynasty?", listOf("Majapahit", "Syailendra", "Kutai", "Mataram Islam"), 1, "The Syailendra Dynasty constructed the great Buddhist monument Borobudur."),
                    QuizQuestion("Which famous vow did Mahapatih Gajah Mada make to unite the archipelago?", listOf("Sumpah Palapa", "Sumpah Pemuda", "Bandung Lautan Api", "Rengasdengklok"), 0, "Gajah Mada pledged the Palapa Oath under the Majapahit Kingdom."),
                    QuizQuestion("When do Indonesians commemorate Youth Pledge Day (Hari Sumpah Pemuda)?", listOf("May 20", "October 28", "November 10", "August 17"), 1, "On October 28, 1928, Indonesian youth united behind one homeland, nation, and language."),
                    QuizQuestion("Why do we preserve historical museums and monuments?", listOf("To remember lessons and sacrifices of past generations", "Only for decoration", "To hide old maps", "To erase dates"), 0, "Historical sites help us learn from heritage and national identity.")
                ),
                curriculumTag = "General",
                learningObjective = "Understand key Indonesian kingdoms and national independence milestones."
            )
        )
        EducationLevel.SMP -> listOf(
            QuizTopicPack(
                "smp_eng_1", "English", "Narrative, Recount & Passive Voice", level,
                listOf(
                    QuizQuestion("Which tense is most commonly used in a Recount Text about yesterday's trip?", listOf("Future Continuous", "Simple Past Tense", "Present Perfect Continuous", "Simple Future"), 1, "Recount texts retell completed past events using Simple Past Tense."),
                    QuizQuestion("Convert to passive voice: 'The students cleaned the lab.'", listOf("The lab was cleaned by the students.", "The lab is cleaning the students.", "The students were cleaned.", "The lab cleans itself."), 0, "Simple past passive uses was/were + past participle: 'was cleaned'."),
                    QuizQuestion("Which sentence uses 'although' correctly?", listOf("Although it rained, the match continued.", "Although raining, so they stayed.", "It rained although because cold.", "Although and therefore sunny."), 0, "'Although' introduces a contrast clause before the main outcome."),
                    QuizQuestion("What is the purpose of the 'Resolution' in a Narrative story?", listOf("Introduce characters", "Show how the main conflict is solved", "List ingredients", "Summarize bibliography"), 1, "After Orientation and Complication, Resolution wraps up the conflict."),
                    QuizQuestion("Choose the correct comparative: 'This puzzle is ___ than the first one.'", listOf("more challenging", "most challenging", "challenginger", "challengingest"), 0, "Multi-syllable adjectives use 'more ... than' for comparisons."),
                    QuizQuestion("In a Procedural Text, imperative verbs such as 'Stir' and 'Pour' mean...", listOf("Past wishes", "Direct step-by-step commands", "Questions for a survey", "Opinions"), 1, "Imperatives tell the reader clearly what action to take next.")
                ),
                curriculumTag = "General",
                learningObjective = "Apply Simple Past, Passive Voice, and Narrative/Recount text structures."
            ),
            QuizTopicPack(
                "smp_coding_1", "Coding", "Conditionals, Loops & Variables", level,
                listOf(
                    QuizQuestion("What does a variable store in a program?", listOf("A named value in memory that can change", "Only monitor resolution", "A broken wire", "Printer ink"), 0, "Variables hold data such as scores, names, or counters."),
                    QuizQuestion("What prints from: if (score >= 80) \"Pass\" else \"Try Again\" when score = 85?", listOf("Try Again", "Pass", "85", "Nothing"), 1, "Because 85 >= 80 is true, the 'if' branch runs and outputs Pass."),
                    QuizQuestion("How many times does a loop run for i = 1 to 5?", listOf("4 times", "5 times", "6 times", "1 time"), 1, "Counting 1, 2, 3, 4, 5 executes 5 iterations."),
                    QuizQuestion("What is a Boolean value?", listOf("Either true or false", "Only decimal fractions", "A 3D picture", "An audio file"), 0, "Booleans represent logical truth values: true or false."),
                    QuizQuestion("Why break a large game into small functions?", listOf("Easier to reuse, test, and read", "Uses more bugs on purpose", "Deletes user saves", "Prevents variables from working"), 0, "Modular functions organize code cleanly and avoid repetition."),
                    QuizQuestion("Which operator checks if two numbers are equal in Kotlin?", listOf("=", "==", "+=", "!="), 1, "'==' compares equality, while single '=' assigns a value.")
                ),
                curriculumTag = "General",
                learningObjective = "Understand variables, conditionals, loops, and functions."
            )
        )
        EducationLevel.SMA -> listOf(
            QuizTopicPack(
                "sma_eng_1", "English", "Analytical Exposition & Academic Reading", level,
                listOf(
                    QuizQuestion("Which section of an Analytical Exposition restates the writer's position at the end?", listOf("Reiteration", "Orientation", "Abstract", "Complication"), 0, "Analytical exposition follows Thesis -> Arguments -> Reiteration."),
                    QuizQuestion("Choose the correct Third Conditional sentence:", listOf("If she had studied earlier, she would have passed easily.", "If she studies, she would passed.", "If she studied, she will have pass.", "If she has studied, she passed."), 0, "Third conditional (past unreal): If + Past Perfect, would have + V3."),
                    QuizQuestion("Which linking phrase signals a logical consequence?", listOf("Consequently", "On the contrary", "Meanwhile", "For instance"), 0, "'Consequently' shows cause-and-effect results in academic writing."),
                    QuizQuestion("What does 'coherence' mean in an essay paragraph?", listOf("Ideas connect smoothly in logical order", "Using the longest possible words", "Writing without periods", "Repeating the same sentence"), 0, "Coherence ensures every sentence supports the central point clearly."),
                    QuizQuestion("Identify the passive modal form: 'Renewable energy ___ adopted globally.'", listOf("must be", "must being", "must been", "is must"), 0, "Passive modals use modal + be + past participle ('must be adopted')."),
                    QuizQuestion("When skimming an academic article for its main claim, read first:", listOf("Only the bibliography numbers", "Title, abstract, and topic sentences", "Every footnote number", "Page margins"), 1, "Topic sentences and abstracts quickly reveal the thesis and structure.")
                ),
                curriculumTag = "General",
                learningObjective = "Analyze exposition texts, conditionals, and academic coherence."
            ),
            QuizTopicPack(
                "sma_hist_1", "History", "Modern World & Indonesian Reform", level,
                listOf(
                    QuizQuestion("What major global event triggered rapid decolonization in Asia and Africa after 1945?", listOf("World War I start", "End of World War II", "Industrial Steam Engine", "Magna Carta"), 1, "Weakened colonial powers after WWII paved the way for national independence movements."),
                    QuizQuestion("Which 1955 conference in Indonesia united newly independent Asian and African nations?", listOf("Bandung Conference (KAA)", "Treaty of Versailles", "Congress of Vienna", "Yalta Summit"), 0, "The Asia-Africa Conference in Bandung inspired the Non-Aligned Movement."),
                    QuizQuestion("In 1998, Indonesia entered which era emphasizing press freedom, decentralization, and democratic elections?", listOf("Reformasi", "Cultuurstelsel", "Mercantilism", "Feudalism"), 0, "The 1998 Reformasi movement ushered in direct elections and regional autonomy."),
                    QuizQuestion("Which invention catalyzed mass production and urbanization in the First Industrial Revolution?", listOf("Steam engine", "Quantum computer", "Solar satellite", "MRI scanner"), 0, "James Watt's improved steam engine powered factories, mines, and railways."),
                    QuizQuestion("What was the primary purpose of the United Nations founded in 1945?", listOf("Prevent global war and promote international cooperation", "Control global sports leagues", "Abolish all trade", "Standardize phone chargers"), 0, "The UN promotes peace, security, human rights, and multilateral diplomacy."),
                    QuizQuestion("Why do historians cross-check primary and secondary sources?", listOf("To verify reliability and reduce bias", "To avoid reading dates", "To make books heavier", "Only to count pages"), 0, "Corroborating sources distinguishes eyewitness evidence from later interpretation.")
                ),
                curriculumTag = "General",
                learningObjective = "Synthesize decolonization, KAA 1955, Reformasi, and historical source analysis."
            )
        )
    }

    private val extraQuestionsByPackId: Map<String, List<QuizQuestion>> = mapOf(
        // Base TK, SD, SMP, SMA packs expanded from 3 -> 6 questions
        "tk_math_1" to listOf(
            QuizQuestion("How many corners does a square have?", listOf("2", "3", "4", "6"), 2, "A square has 4 equal sides and 4 square corners!"),
            QuizQuestion("Which number comes right after 9 when counting up?", listOf("8", "10", "7", "12"), 1, "Counting up: 7, 8, 9, 10!"),
            QuizQuestion("Acil has 6 blocks and gives 2 to a friend. How many blocks are left?", listOf("4", "8", "3", "5"), 0, "Take away 2 from 6: 6 - 2 = 4 blocks left.")
        ),
        "tk_eng_1" to listOf(
            QuizQuestion("Which animal says 'Moo' on a farm?", listOf("Duck", "Cow", "Cat", "Frog"), 1, "Cows say 'Moo' on the farm!"),
            QuizQuestion("What is the opposite of 'BIG'?", listOf("Tall", "Small", "Loud", "Fast"), 1, "'Small' is the opposite of 'Big'."),
            QuizQuestion("Which word rhymes with 'CAT'?", listOf("Dog", "Hat", "Sun", "Cup"), 1, "Cat and Hat both end with the '-at' sound!")
        ),
        "sd_math_1" to listOf(
            QuizQuestion("What is 3/5 expressed as a decimal?", listOf("0.35", "0.6", "0.5", "0.75"), 1, "3/5 = 6/10 = 0.6."),
            QuizQuestion("A rectangle is 9 cm long and 4 cm wide. What is its area?", listOf("13 cm²", "26 cm²", "36 cm²", "18 cm²"), 2, "Area = Length × Width = 9 × 4 = 36 cm²."),
            QuizQuestion("What is the greatest common factor (FPB) of 12 and 18?", listOf("3", "6", "9", "36"), 1, "Both 12 and 18 divide evenly by 6, their largest shared factor.")
        ),
        "sd_sci_1" to listOf(
            QuizQuestion("Why do shadows change length during the day?", listOf("Clouds paint them", "Earth rotates, changing the Sun's angle", "Trees grow faster at noon", "Wind blows shadows"), 1, "As Earth spins, sunlight hits objects from different angles."),
            QuizQuestion("Which state of matter has a definite volume but takes its container's shape?", listOf("Solid", "Liquid", "Gas", "Rock"), 1, "Liquids like water flow to match their container's shape."),
            QuizQuestion("Which human organ pumps blood throughout the body?", listOf("Stomach", "Heart", "Lungs", "Kidneys"), 1, "The muscular heart pumps oxygen-rich blood around the body.")
        ),
        "smp_math_1" to listOf(
            QuizQuestion("Expand and simplify: 2(x + 4) - 3x", listOf("5x + 8", "-x + 8", "x + 4", "-x + 4"), 1, "2x + 8 - 3x = -x + 8."),
            QuizQuestion("What is the circumference of a circle with radius 7 cm (use π ≈ 22/7)?", listOf("22 cm", "44 cm", "154 cm", "14 cm"), 1, "C = 2·π·r = 2 × (22/7) × 7 = 44 cm."),
            QuizQuestion("If the ratio of boys to girls is 3:5 and there are 40 students total, how many girls?", listOf("15", "20", "25", "30"), 2, "5 / (3 + 5) × 40 = 5/8 × 40 = 25 girls.")
        ),
        "smp_geo_1" to listOf(
            QuizQuestion("Why does Indonesia experience frequent volcanic activity?", listOf("It sits inside the Arctic Circle", "Three tectonic plates collide along the Ring of Fire", "It has no oceans", "Its elevation is below sea level"), 1, "Eurasian, Indo-Australian, and Pacific plates meet around Indonesia."),
            QuizQuestion("Which layer of Earth's atmosphere contains weather and clouds?", listOf("Troposphere", "Stratosphere", "Mesosphere", "Exosphere"), 0, "The lowest layer, the troposphere, holds water vapor and weather systems."),
            QuizQuestion("What map element explains symbols and colors used on the map?", listOf("Compass rose", "Legend", "Grid line", "Scale bar"), 1, "The legend (key) translates every map symbol and color.")
        ),
        "sma_math_1" to listOf(
            QuizQuestion("Find the roots of x² - 5x + 6 = 0.", listOf("x = 2, 3", "x = -2, -3", "x = 1, 6", "x = -1, 6"), 0, "Factoring gives (x - 2)(x - 3) = 0, so x = 2 or x = 3."),
            QuizQuestion("What is the integral ∫ 3x² dx?", listOf("x³ + C", "6x + C", "3x³ + C", "x² + C"), 0, "Increase exponent by 1 and divide: 3x³/3 + C = x³ + C."),
            QuizQuestion("In an arithmetic sequence with a₁ = 4 and d = 3, what is the 10th term?", listOf("30", "31", "34", "27"), 1, "a₁₀ = a₁ + (10 - 1)·d = 4 + 9×3 = 31.")
        ),
        "sma_sci_1" to listOf(
            QuizQuestion("A spring has constant k = 200 N/m and stretches 0.1 m. What elastic potential energy is stored?", listOf("1 J", "2 J", "10 J", "20 J"), 0, "Ep = 1/2·k·x² = 0.5 × 200 × (0.1)² = 1 J."),
            QuizQuestion("During aerobic respiration, glycolysis takes place in which cell region?", listOf("Cytoplasm", "Nucleolus", "Lysosome", "Chloroplast stroma"), 0, "Glycolysis splits glucose into pyruvate inside the cytoplasm."),
            QuizQuestion("Two resistors 6Ω and 3Ω are wired in parallel. What is equivalent resistance?", listOf("9 Ω", "2 Ω", "4.5 Ω", "18 Ω"), 1, "1/Rp = 1/6 + 1/3 = 3/6 = 1/2, so Rp = 2 Ω.")
        ),

        // 6 new subjects across TK, SD, SMP, SMA (3 -> 6 questions each)
        "tk_bio_1" to listOf(
            QuizQuestion("Which animal lives in water and breathes with gills?", listOf("Rabbit", "Goldfish", "Sparrow", "Elephant"), 1, "Fish use gills to breathe oxygen dissolved in water."),
            QuizQuestion("Which part of a tree holds leaves and fruit high toward the sun?", listOf("Trunk and branches", "Pebbles", "Shoes", "Waves"), 0, "The sturdy trunk supports branches and leaves."),
            QuizQuestion("What do bees carry from flower to flower?", listOf("Pollen", "Snowballs", "Pencils", "Sand"), 0, "Bees help flowers make seeds by moving pollen!")
        ),
        "tk_phy_1" to listOf(
            QuizQuestion("Which action uses a PULL force?", listOf("Tugging a wagon toward you", "Kicking a ball forward", "Pushing a swing away", "Throwing a beanbag"), 0, "Pulling brings an object closer to you."),
            QuizQuestion("Why does a ball roll faster down a steep slide than flat grass?", listOf("Gravity pulls it downhill with less grass friction", "It shrinks", "It floats up", "Light pushes it"), 0, "Steeper slopes and smooth surfaces let gravity speed objects up."),
            QuizQuestion("Which item gives off its own light at night?", listOf("A flashlight", "A wooden chair", "A wool sock", "A rubber eraser"), 0, "Flashlights emit light beams; chairs only reflect light.")
        ),
        "tk_comp_1" to listOf(
            QuizQuestion("If a story picture is scrambled, what helps us understand it?", listOf("Put Beginning, Middle, End in order", "Erase every picture", "Hide the last card", "Mix more cards"), 0, "Sequencing events in order makes stories and algorithms clear."),
            QuizQuestion("What icon usually means 'Play' a video or song?", listOf("A sideways triangle ▶", "A trash can", "A cloud", "A thermometer"), 0, "The ▶ symbol starts playback across apps and devices."),
            QuizQuestion("Who should help before downloading a new game on a tablet?", listOf("A parent or teacher", "Nobody", "A stranger in chat", "A pet dog"), 0, "Always ask a trusted adult before installing apps.")
        ),
        "tk_bindo_1" to listOf(
            QuizQuestion("Kata ajaib apa yang diucapkan saat ingin meminta bantuan teman?", listOf("Tolong", "Diam", "Pergi", "Cepat"), 0, "'Tolong' membuat permintaan terdengar sopan dan ramah."),
            QuizQuestion("Huruf pertama pada kata 'GAJAH' adalah...", listOf("B", "G", "K", "M"), 1, "Kata G-A-J-A-H diawali huruf G!"),
            QuizQuestion("Jika teman memberi ucapan selamat, jawaban yang santun adalah...", listOf("Terima kasih!", "Tidak mau", "Sudahlah", "Lupa"), 0, "Membalas pujian atau hadiah dengan 'Terima kasih' sangat baik.")
        ),
        "tk_ips_1" to listOf(
            QuizQuestion("Saat melihat teman terjatuh di taman bermain, sikap yang baik adalah...", listOf("Menolongnya berdiri dengan ramah", "Menertawakannya", "Lari pergi", "Menyembunyikan sepatunya"), 0, "Saling menolong menciptakan lingkungan bermain yang hangat."),
            QuizQuestion("Profesi siapa yang membantu mengobati orang sakit di klinik atau rumah sakit?", listOf("Dokter dan perawat", "Nelayan", "Pelukis", "Pemain bola"), 0, "Dokter dan perawat merawat kesehatan masyarakat."),
            QuizQuestion("Mengapa kita antre dengan tertib saat membeli makanan di kantin?", listOf("Agar semua mendapat giliran dengan adil dan aman", "Supaya terlambat", "Karena lupa jalan", "Agar ribut"), 0, "Budaya antre melatih kesabaran dan keadilan.")
        ),
        "tk_pnc_1" to listOf(
            QuizQuestion("Berdoa sebelum makan dan belajar adalah pengamalan sila ke-...", listOf("1", "3", "4", "5"), 0, "Sila Pertama (Bintang) mengajarkan rasa syukur kepada Tuhan."),
            QuizQuestion("Lambang Padi dan Kapas pada Garuda melambangkan...", listOf("Keadilan sosial (pangan dan sandang)", "Kecepatan mobil", "Warna pelangi", "Nama bulan"), 0, "Padi (makanan) dan kapas (pakaian) melambangkan kesejahteraan adil."),
            QuizQuestion("Bermain rukun tanpa memilih-milih teman mencerminkan sila...", listOf("Persatuan Indonesia", "Kemarahan", "Kesombongan", "Perpecahan"), 0, "Rukun bersama semua teman menjaga persatuan Indonesia.")
        ),
        "sd_bio_1" to listOf(
            QuizQuestion("Why do frogs undergo metamorphosis?", listOf("Tadpoles breathe with gills in water before growing lungs and legs for land", "They change colors like screens", "They shrink into seeds", "Only birds breathe air"), 0, "Metamorphosis adapts each life stage to its habitat."),
            QuizQuestion("Which part of a flower produces seeds after pollination?", listOf("Ovary/pistil center", "Stem bark", "Root hairs", "Dead leaves"), 0, "Pollination fertilizes ovules inside the flower to form seeds and fruit."),
            QuizQuestion("What happens if all plants disappear from a forest food chain?", listOf("Herbivores and carnivores lose their energy source", "Rocks turn green", "Rain stops forever", "Fish fly in clouds"), 0, "Producers capture solar energy that feeds the entire ecosystem.")
        ),
        "sd_phy_1" to listOf(
            QuizQuestion("Why do bicycle brakes create heat when stopping a wheel?", listOf("Friction converts motion energy into thermal heat", "Magnets freeze the tire", "Gravity disappears", "Air turns solid"), 0, "Friction opposes motion and warms the rubbing surfaces."),
            QuizQuestion("In a simple flashlight circuit, what happens when the switch opens?", listOf("The circuit breaks and the bulb turns off", "Electricity speeds up", "The battery doubles", "The bulb turns blue"), 0, "Electric current only flows through a closed loop."),
            QuizQuestion("Why does a spoon feel hot in warm soup?", listOf("Heat moves by conduction from soup into the spoon", "Cold freezes the spoon", "Sound waves push the spoon", "Light melts water"), 0, "Thermal conduction transfers heat through direct contact.")
        ),
        "sd_comp_1" to listOf(
            QuizQuestion("Which device is an OUTPUT device showing images from the computer?", listOf("Monitor / Screen", "Microphone", "Mouse", "Scanner"), 0, "Monitors display visual output processed by the computer."),
            QuizQuestion("What is 'debugging' in coding?", listOf("Finding and fixing errors in your steps", "Cleaning dust with water", "Deleting every file", "Turning off Wi-Fi"), 0, "Debugging traces why a program misbehaved and corrects the logic."),
            QuizQuestion("Which password is strongest?", listOf("123456", "password", "GajahBiru#49!", "qwerty"), 2, "Mixing uppercase, lowercase, numbers, and symbols resists guessing.")
        ),
        "sd_bindo_1" to listOf(
            QuizQuestion("Kalimat 'Adi membawa payung karena langit mendung' menggunakan kata hubung...", listOf("Sebab-akibat ('karena')", "Pertentangan ('tetapi')", "Pilihan ('atau')", "Perbandingan ('seperti')"), 0, "Kata 'karena' menjelaskan alasan Adi membawa payung."),
            QuizQuestion("Tanda baca yang tepat di akhir kalimat perintah adalah...", listOf("Tanda seru (!)", "Tanda tanya (?)", "Koma (,)", "Tanda petik"), 0, "Kalimat perintah atau ajakan umumnya diakhiri tanda seru (!)."),
            QuizQuestion("Kalimat tanya 'Di mana kamu tinggal?' menanyakan tentang...", listOf("Tempat / lokasi", "Waktu", "Cara kerja", "Jumlah benda"), 0, "Kata tanya 'di mana' digunakan untuk menanyakan tempat.")
        ),
        "sd_ips_1" to listOf(
            QuizQuestion("Mengapa Indonesia dikenal sebagai negara maritim?", listOf("Memiliki wilayah laut sangat luas dan ribuan pulau", "Tidak memiliki sungai", "Seluruh daratannya salju", "Hanya terdiri atas satu gunung"), 0, "Sebagian besar wilayah Nusantara berupa perairan yang menghubungkan ribuan pulau."),
            QuizQuestion("Kegiatan menyalurkan barang dari pabrik ke toko-toko disebut...", listOf("Distribusi", "Produksi", "Konsumsi", "Reboisasi"), 0, "Distribusi mengantarkan barang dari produsen ke konsumen."),
            QuizQuestion("Contoh sikap menghargai keragaman budaya teman di sekolah adalah...", listOf("Mempelajari tarian atau makanan daerah dengan antusias", "Mengejek logat daerah", "Menolak kerja kelompok", "Melarang bahasa daerah"), 0, "Rasa hormat dan ingin tahu positif mempererat persatuan.")
        ),
        "sd_pnc_1" to listOf(
            QuizQuestion("Membantu korban banjir dengan menyumbangkan buku dan makanan mencerminkan Sila ke-...", listOf("2 (Kemanusiaan yang Adil dan Beradab)", "1", "3", "4"), 0, "Kepedulian kemanusiaan tanpa membedakan sesama adalah nilai Sila ke-2."),
            QuizQuestion("Menggunakan produk buatan pengrajin lokal Indonesia ikut menumbuhkan nilai...", listOf("Persatuan dan cinta tanah air (Sila ke-3)", "Sikap boros", "Individualisme", "Ketergantungan"), 0, "Bangga memakai karya bangsa memperkuat persatuan nasional."),
            QuizQuestion("Apa arti 'mufakat' dalam musyawarah?", listOf("Kesepakatan bersama yang diterima dengan lapang dada", "Keputusan satu orang secara paksa", "Voting rahasia tanpa diskusi", "Menunda semua tugas"), 0, "Mufakat lahir dari dialog terbuka yang mengutamakan kepentingan bersama.")
        ),
        "smp_bio_1" to listOf(
            QuizQuestion("Which organelle contains chlorophyll and performs photosynthesis in plant cells?", listOf("Mitochondrion", "Chloroplast", "Lysosome", "Centriole"), 1, "Chloroplasts convert light energy into glucose in plant cells."),
            QuizQuestion("In human digestion, where are most nutrients absorbed into the bloodstream?", listOf("Esophagus", "Small intestine", "Trachea", "Large intestine only"), 1, "Villi lining the small intestine maximize surface area for nutrient absorption."),
            QuizQuestion("Why do arteries have thicker muscular walls than veins?", listOf("Blood in arteries is under higher pressure pumped from the heart", "Arteries hold air", "Veins pump faster", "Arteries store bones"), 0, "Thick elastic walls withstand high ventricular pumping pressure.")
        ),
        "smp_phy_1" to listOf(
            QuizQuestion("A light ray hits a flat mirror at a 35° angle of incidence. What is the angle of reflection?", listOf("55°", "35°", "70°", "90°"), 1, "Law of Reflection: angle of incidence equals angle of reflection (35°)."),
            QuizQuestion("Which type of simple machine is a ramp used to lift a heavy wheelchair?", listOf("Inclined plane", "Pulley", "Lever", "Wedge"), 0, "An inclined plane spreads lifting work over a longer gentler slope."),
            QuizQuestion("What happens to wave speed v if frequency doubles while wavelength stays half as long?", listOf("v stays the same (v = f·λ)", "v quadruples", "v drops to zero", "v becomes negative"), 0, "2f × (λ/2) = f·λ, so wave speed stays unchanged.")
        ),
        "smp_comp_1" to listOf(
            QuizQuestion("Convert decimal 13 into 4-bit binary.", listOf("1011", "1101", "1110", "1001"), 1, "8 + 4 + 0 + 1 = 13 -> 1101₂."),
            QuizQuestion("What does HTTPS protect when you browse a website?", listOf("Encrypts data sent between your device and the server", "Doubles screen brightness", "Installs offline games", "Changes CPU clock"), 0, "TLS encryption in HTTPS prevents eavesdropping and tampering."),
            QuizQuestion("Which logic gate outputs TRUE only when BOTH inputs are TRUE?", listOf("OR", "AND", "NOT", "XOR"), 1, "An AND gate requires A = 1 and B = 1 to output 1.")
        ),
        "smp_bindo_1" to listOf(
            QuizQuestion("Struktur teks berita yang memuat inti 5W+1H secara ringkas berada pada bagian...", listOf("Kepala berita (Lead)", "Ekor berita", "Daftar isi", "Lampiran"), 0, "Kepala berita menyajikan informasi paling penting di paragraf awal."),
            QuizQuestion("Kata hubung 'namun' dan 'akan tetapi' menunjukkan hubungan...", listOf("Pertentangan", "Penyebaban", "Kronologis waktu", "Syarat"), 0, "Konjungsi antarkalimat seperti 'namun' menandai kontras ide."),
            QuizQuestion("Kalimat aktif yang benar di bawah ini adalah...", listOf("Surat itu ditulis oleh Raka.", "Raka menulis laporan praktikum IPA.", "Buku dipinjam adik kemarin.", "Pintu dibuka petugas."), 1, "Kalimat aktif berpola S-P-O dengan subjek pelaku berawalan me-.")
        ),
        "smp_ips_1" to listOf(
            QuizQuestion("Apa faktor utama pendorong perdagangan antarnegara?", listOf("Perbedaan sumber daya alam, teknologi, dan efisiensi produksi", "Kesamaan seluruh barang tanpa selisih biaya", "Larangan ekspor total", "Jarak bulan"), 0, "Keunggulan komparatif membuat pertukaran antarnegara saling menguntungkan."),
            QuizQuestion("Mobilitas penduduk dari desa ke kota untuk mencari pekerjaan disebut...", listOf("Urbanisasi", "Transmigrasi", "Emigrasi", "Imigrasi"), 0, "Urbanisasi meningkatkan proporsi penduduk yang tinggal di wilayah perkotaan."),
            QuizQuestion("Mengapa bonus demografi perlu diimbangi peningkatan kualitas pendidikan?", listOf("Agar penduduk usia produktif menjadi tenaga kerja terampil dan inovatif", "Supaya sekolah tutup lebih cepat", "Agar konsumsi energi nol", "Untuk menghapus industri"), 0, "Pendidikan menentukan apakah usia produktif mendorong pertumbuhan ekonomi.")
        ),
        "smp_pnc_1" to listOf(
            QuizQuestion("Mengapa aturan lalu lintas termasuk norma hukum?", listOf("Dibuat oleh negara dengan sanksi denda/tilang yang tegas", "Hanya saran teman", "Berlaku saat hujan saja", "Tidak tertulis"), 0, "Norma hukum bersifat mengikat bagi seluruh warga negara."),
            QuizQuestion("Semangat kebangkitan nasional 1908 melalui Boedi Oetomo mengajarkan...", listOf("Perjuangan terorganisasi berbasis pendidikan dan persatuan modern", "Perang saudara antardaerah", "Penutupan surat kabar", "Isolasi total"), 0, "Kebangkitan Nasional memadukan kesadaran intelektual dan persatuan bangsa."),
            QuizQuestion("Dalam hierarki perundang-undangan Indonesia, peraturan tertinggi adalah...", listOf("UUD NRI Tahun 1945", "Peraturan Daerah", "Peraturan RT", "Tata tertib kelas"), 0, "UUD 1945 menempati puncak hierarki hukum positif Indonesia.")
        ),
        "sma_bio_1" to listOf(
            QuizQuestion("What bond links amino acids together inside a growing polypeptide chain?", listOf("Peptide bond", "Ionic crystal bond", "Hydrogen-only lock", "Ester ring"), 0, "Ribosomes catalyze dehydration synthesis forming covalent peptide bonds."),
            QuizQuestion("During meiosis, what process creates new allele combinations on homologous chromosomes?", listOf("Crossing over in Prophase I", "Binary fission", "Cytokinesis only", "Osmosis"), 0, "Crossing over exchanges segments between non-sister chromatids."),
            QuizQuestion("Why does oxygen act as the final electron acceptor in aerobic respiration?", listOf("It captures electrons and protons to form H2O, keeping the electron transport chain running", "It blocks ATP synthase", "It converts pyruvate to ethanol", "It turns chloroplasts blue"), 0, "Without O2, the electron transport chain stalls and ATP output plunges.")
        ),
        "sma_phy_1" to listOf(
            QuizQuestion("In an isothermal ideal gas expansion, internal energy ΔU = 0. What equals the heat Q absorbed?", listOf("Work W done by the gas", "Zero", "Negative pressure", "Half the mass"), 0, "From the First Law ΔU = Q - W: since ΔU = 0, Q = W."),
            QuizQuestion("Which phenomenon demonstrates that light behaves as a wave?", listOf("Double-slit interference fringes", "Free fall in vacuum", "Magnetic attraction", "Thermal expansion"), 0, "Constructive and destructive interference bands require wave superposition."),
            QuizQuestion("What is the relativistic effect on a fast-moving clock observed from rest?", listOf("Time dilation (runs slower)", "Length expansion", "Mass vanishes", "Charge reverses"), 0, "Special relativity predicts Δt = γ·Δt₀, so moving clocks tick slower.")
        ),
        "sma_comp_1" to listOf(
            QuizQuestion("Which traversal visits a Binary Search Tree's nodes in sorted ascending order?", listOf("In-order (Left, Root, Right)", "Post-order", "Random walk", "Level-order reverse"), 0, "In a BST, Left < Root < Right, so In-order yields sorted values."),
            QuizQuestion("What is the average time complexity of Hash Table key lookup?", listOf("O(1)", "O(n²)", "O(2ⁿ)", "O(n log n)"), 0, "A good hash function maps keys directly to buckets in constant average time."),
            QuizQuestion("Why normalize a relational database into 3NF?", listOf("Reduce duplicate data and prevent update anomalies", "Double table size intentionally", "Disable primary keys", "Convert integers to images"), 0, "Normalization keeps facts stored in one place for consistency.")
        ),
        "sma_bindo_1" to listOf(
            QuizQuestion("Perbedaan utama antara fakta dan opini dalam tajuk rencana adalah...", listOf("Fakta dapat diverifikasi secara objektif; opini berupa penilaian atau sikap penulis", "Opini selalu berupa angka", "Fakta tidak pernah memiliki bukti", "Keduanya identik"), 0, "Membedakan data terverifikasi dan sudut pandang penting untuk literasi kritis."),
            QuizQuestion("Unsur 'sistematis dan objektif' dalam karya ilmiah berarti...", listOf("Disusun runtut sesuai metode ilmiah dan berdasar data nyata tanpa prasangka pribadi", "Ditulis seperti puisi bebas", "Hanya berisi cerita fiksi", "Mengabaikan kutipan"), 0, "Karya tulis ilmiah menuntut kejelasan metode, bukti, dan penalaran."),
            QuizQuestion("Kalimat efektif menghindari pleonasme. Manakah contoh kalimat efektif?", listOf("Para hadirin semuanya naik ke atas.", "Hadirin dimohon berdiri.", "Agar supaya berhasil kita belajar.", "Banyak siswa-siswa datang."), 1, "'Hadirin dimohon berdiri' ringkas tanpa pengulangan kata bermakna ganda.")
        ),
        "sma_ips_1" to listOf(
            QuizQuestion("Kebijakan bank sentral menaikkan suku bunga acuan bertujuan untuk...", listOf("Menekan laju inflasi dengan mengurangi jumlah uang beredar", "Mencetak uang tanpa batas", "Menghapus ekspor", "Menurunkan seluruh pajak bumi"), 0, "Suku bunga lebih tinggi mendorong menabung dan mendinginkan permintaan agregat."),
            QuizQuestion("Dalam sosiologi, proses penyesuaian dua kelompok berbeda tanpa menghilangkan budaya asli masing-masing disebut...", listOf("Akulturasi", "Konflik terbuka", "Disintegrasi", "Isolasi"), 0, "Akulturasi memadukan unsur budaya baru secara harmonis tanpa menghapus identitas lama."),
            QuizQuestion("Apa fungsi kurva Lorenz dan Koefisien Gini?", listOf("Mengukur tingkat ketimpangan distribusi pendapatan masyarakat", "Menghitung luas sawah", "Mengukur curah hujan", "Menentukan nilai tukar emas saja"), 0, "Semakin mendekati 1 nilai Gini, semakin tinggi ketimpangan pendapatan.")
        ),
        "sma_pnc_1" to listOf(
            QuizQuestion("Dimensi 'realistis' pada Pancasila sebagai ideologi terbuka berarti...", listOf("Mampu mencerminkan kenyataan dan kebutuhan hidup nyata masyarakat yang terus berkembang", "Hanya berupa teori utopis", "Berlaku di luar negeri saja", "Tidak boleh diamalkan"), 0, "Ideologi harus membumi sekaligus menuntun arah kemajuan bangsa."),
            QuizQuestion("Apa makna pembatasan kekuasaan melalui sistem checks and balances?", listOf("Lembaga negara saling mengawasi agar tidak terjadi penyalahgunaan wewenang", "Satu lembaga menguasai segalanya", "Warga tidak ikut pemilu", "Hukum hanya berlaku sementara"), 0, "Pembagian kekuasaan menjaga konstitusionalisme dan akuntabilitas publik."),
            QuizQuestion("Wawasan Nusantara memandang wilayah Indonesia sebagai satu kesatuan di bidang...", listOf("Politik, ekonomi, sosial budaya, serta pertahanan dan keamanan", "Olahraga semata", "Pariwisata pantai saja", "Perdagangan kayu saja"), 0, "Kesatuan menyeluruh menjamin keutuhan NKRI dari Sabang sampai Merauke.")
        )
    )
}
