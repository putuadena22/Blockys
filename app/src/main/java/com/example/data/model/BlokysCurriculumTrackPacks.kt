package com.example.data.model

/**
 * Generates curriculum-specific quiz materials aligned to the learner's chosen curriculum
 * (Kurikulum Merdeka, Cambridge International, Kurikulum 2013 / K-13, or IB).
 */
internal object BlokysCurriculumTrackPacks {

    fun packsFor(
        level: EducationLevel,
        track: CurriculumTrack,
        grade: String?
    ): List<QuizTopicPack> = when (track) {
        CurriculumTrack.KURIKULUM_MERDEKA -> kurmerPacksFor(level, grade)
        CurriculumTrack.CAMBRIDGE -> cambridgePacksFor(level)
        CurriculumTrack.PEARSON_EDEXCEL -> pearsonEdexcelPacksFor(level)
        CurriculumTrack.K13 -> k13PacksFor(level)
        CurriculumTrack.IB -> ibPacksFor(level)
        CurriculumTrack.GENERAL -> emptyList()
    }

    private fun kurmerPacksFor(level: EducationLevel, grade: String?): List<QuizTopicPack> {
        val fase = CurriculumTrack.faseLabel(level, grade)
        val tag = "Kurikulum Merdeka ($fase)"
        return when (level) {
            EducationLevel.TK -> listOf(
                QuizTopicPack(
                    id = "km_tk_fondasi",
                    subject = "Pancasila",
                    title = "Kurikulum Merdeka: Proyek Profil Pelajar ($fase)",
                    level = level,
                    curriculumTag = tag,
                    learningObjective = "Capaian Pembelajaran $fase: Karakter, literasi awal & numerasi main.",
                    questions = listOf(
                        QuizQuestion("Dalam proyek Profil Pelajar Pancasila, berdoa bersama sebelum bermain menunjukkan dimensi...", listOf("Beriman dan bertakwa kepada Tuhan YME", "Suka menang sendiri", "Menolak teman", "Berlari cepat"), 0, "Dimensi pertama Profil Pelajar Pancasila adalah beriman, bertakwa, dan berakhlak mulia."),
                        QuizQuestion("Saat merapikan mainan balok bersama teman sekelas, kita melatih sikap...", listOf("Bergotong royong", "Menyembunyikan mainan", "Marah-marah", "Tidur"), 0, "Gotong royong membangun kepedulian dan kolaborasi sejak dini."),
                        QuizQuestion("Jika ada 4 balok merah dan 3 balok kuning, jumlah seluruh balok adalah...", listOf("5", "6", "7", "8"), 2, "Hitung bersama: 4 + 3 = 7 balok!"),
                        QuizQuestion("Menanyakan 'Mengapa daun berubah layu jika lupa disiram?' melatih kemampuan...", listOf("Bernalar kritis dan rasa ingin tahu", "Menghafal tanpa paham", "Takut mencoba", "Berdiam diri"), 0, "Kurikulum Merdeka mendorong anak berani bertanya dan bereksplorasi."),
                        QuizQuestion("Membuat kolase bunga dari daun kering melatih dimensi...", listOf("Kreatif", "Malas", "Cemas", "Kasar"), 0, "Memanfaatkan bahan alam secara baru mengembangkan daya cipta dan kreativitas."),
                        QuizQuestion("Memakai sepatu dan merapikan tas sendiri sebelum pulang melatih karakter...", listOf("Mandiri", "Bergantung selalu", "Lupa barang", "Terburu-buru"), 0, "Kemandirian menumbuhkan kepercayaan diri anak sejak usia dini.")
                    )
                )
            )
            EducationLevel.SD -> listOf(
                QuizTopicPack(
                    id = "km_sd_ipas",
                    subject = "Science",
                    title = "Kurikulum Merdeka: IPAS $fase (Energi & Ekosistem)",
                    level = level,
                    curriculumTag = tag,
                    learningObjective = "CP IPAS $fase: Transformasi energi dan hubungan makhluk hidup.",
                    questions = listOf(
                        QuizQuestion("Pada panel surya di atap sekolah, energi cahaya matahari diubah menjadi energi...", listOf("Listrik", "Bunyi saja", "Kimia batu bara", "Nuklir"), 0, "Sel surya (fotovoltaik) mengubah energi cahaya menjadi energi listrik bersih."),
                        QuizQuestion("Dalam rantai makanan sawah: Padi → Tikus → Ular → Elang. Organisme yang berperan sebagai produsen adalah...", listOf("Tikus", "Padi", "Ular", "Elang"), 1, "Padi menghasilkan makanan sendiri lewat fotosintesis sehingga menjadi produsen."),
                        QuizQuestion("Mengapa menghemat air bersih termasuk tanggung jawab warga sekolah?", listOf("Ketersediaan air bersih terbatas dan perlu dijaga bagi seluruh makhluk hidup", "Air laut tidak asin", "Air bisa hilang jika tidak dipakai", "Hanya untuk dekorasi"), 0, "Konservasi sumber daya alam adalah praktik nyata Projek Penguatan Profil Pelajar Pancasila (P5)."),
                        QuizQuestion("Perubahan wujud dari uap air dingin menjadi titik embun pagi pada daun disebut...", listOf("Mengembun (Kondensasi)", "Mencair", "Menyublim", "Membeku"), 0, "Kondensasi mengubah gas uap air menjadi tetesan cair saat suhu mendingin."),
                        QuizQuestion("Gaya gesek pada ban sepeda beralur membantu pengendara saat...", listOf("Mengerem agar tidak tergelincir di jalan licin", "Terbang ke awan", "Mengubah arah magnet", "Menambah panas matahari"), 0, "Alur ban memperbesar gesekan yang aman antara roda dan aspal."),
                        QuizQuestion("Dalam kegiatan Proyek P5 bertema Gaya Hidup Berkelanjutan, langkah terbaik mengelola sampah plastik kelas adalah...", listOf("Memilah dan mendaur ulang menjadi karya berguna (reduce-reuse-recycle)", "Membakarnya di halaman", "Membuang ke selokan", "Menimbun di meja"), 0, "Prinsip 3R mengurangi polusi plastik jangka panjang.")
                    )
                )
            )
            EducationLevel.SMP -> listOf(
                QuizTopicPack(
                    id = "km_smp_informatika",
                    subject = "Computing",
                    title = "Kurikulum Merdeka: Informatika & Berpikir Komputasional ($fase)",
                    level = level,
                    curriculumTag = tag,
                    learningObjective = "CP Informatika $fase: Dekomposisi, pengenalan pola, abstraksi, & algoritma.",
                    questions = listOf(
                        QuizQuestion("Memecah masalah besar membuat aplikasi jadwal belajar menjadi bagian kecil (login, daftar tugas, pengingat) disebut...", listOf("Dekomposisi", "Duplikasi", "Kompresi audio", "Enkripsi"), 0, "Dekomposisi adalah pilar pertama berpikir komputasional untuk menyederhanakan masalah kompleks."),
                        QuizQuestion("Mengabaikan warna baju siswa saat hanya menghitung total tinggi badan rata-rata kelas adalah contoh...", listOf("Abstraksi", "Algoritma acak", "Debugging perangkat keras", "Loop tak terbatas"), 0, "Abstraksi memfokuskan perhatian pada detail penting dan menyaring hal yang tidak relevan."),
                        QuizQuestion("Dalam Kurikulum Merdeka Informatika, struktur data tumpukan piring di kantin meniru konsep...", listOf("Stack (LIFO)", "Queue (FIFO)", "Binary Tree", "Graf berarah"), 0, "Piring paling atas yang terakhir ditaruh akan pertama diambil (Last-In, First-Out)."),
                        QuizQuestion("Bilangan desimal 19 jika dikonversi ke biner adalah...", listOf("10011", "10101", "11001", "10010"), 0, "16 + 0 + 0 + 2 + 1 = 19, sehingga binernya 10011."),
                        QuizQuestion("Sebelum mengunggah foto teman kelas ke media sosial, etika digital menurut Profil Pelajar Pancasila menuntut kita untuk...", listOf("Meminta izin teman yang bersangkutan terlebih dahulu", "Langsung mengunggah tanpa izin", "Menambahkan lokasi rumah lengkap", "Mengubah identitas teman"), 0, "Menghormati privasi orang lain adalah fondasi warga digital berakhlak."),
                        QuizQuestion("Diagram alir (flowchart) menggunakan simbol belah ketupat untuk menyatakan...", listOf("Keputusan / percabangan kondisi (Ya/Tidak)", "Awal program", "Cetak kertas", "Penyimpanan awan"), 0, "Belah ketupat (diamond) merepresentasikan pengecekan kondisi if/else.")
                    )
                )
            )
            EducationLevel.SMA -> listOf(
                QuizTopicPack(
                    id = "km_sma_terpadu",
                    subject = "Physics",
                    title = "Kurikulum Merdeka: Sains Analitik & P5 ($fase)",
                    level = level,
                    curriculumTag = tag,
                    learningObjective = "CP $fase: Energi terbarukan, analisis kuantitatif, & riset ilmiah.",
                    questions = listOf(
                        QuizQuestion("Turbin angin berkapasitas 500 kW beroperasi selama 4 jam penuh. Berapa energi listrik yang dihasilkan?", listOf("125 kWh", "504 kWh", "2000 kWh", "1000 kWh"), 2, "Energi = Daya × Waktu = 500 kW × 4 jam = 2000 kWh."),
                        QuizQuestion("Mengapa transisi ke energi terbarukan menjadi fokus utama projek SMA Fase E/F?", listOf("Mengurangi emisi gas rumah kaca dan menjaga ketahanan energi berkelanjutan", "Menambah polusi udara", "Mempercepat penipisan batu bara", "Menghapus efisiensi"), 0, "Energi surya, angin, dan panas bumi mendukung target dekarbonisasi."),
                        QuizQuestion("Sebuah benda bermassa 3 kg diangkat setinggi 5 meter (g = 10 m/s²). Perubahan energi potensialnya adalah...", listOf("15 J", "50 J", "150 J", "300 J"), 2, "ΔEp = m · g · h = 3 × 10 × 5 = 150 Joule."),
                        QuizQuestion("Dalam riset ilmiah Kurikulum Merdeka, variabel yang sengaja diubah oleh peneliti untuk diamati pengaruhnya disebut...", listOf("Variabel bebas (independen)", "Variabel kontrol", "Variabel acak murni", "Konstanta gravitasi"), 0, "Variabel bebas dimanipulasi untuk mengukur dampaknya pada variabel terikat."),
                        QuizQuestion("Jika efisiensi mesin kalor hanya 40% dan energi masuk 1000 J, berapa usaha berguna yang dihasilkan?", listOf("250 J", "400 J", "600 J", "1400 J"), 1, "Usaha berguna = 40% × 1000 J = 400 J (sisanya terbuang sebagai kalor)."),
                        QuizQuestion("Mengapa uji replikasi eksperimen oleh tim lain penting dalam sains?", listOf("Memastikan hasil pengukuran konsisten, valid, dan bebas kesalahan kebetulan", "Memperlambat publikasi", "Menghindari penggunaan data", "Mengganti satuan SI"), 0, "Reproducibility membuktikan temuan ilmiah benar-benar dapat dipercaya.")
                    )
                )
            )
        }
    }

    private fun cambridgePacksFor(level: EducationLevel): List<QuizTopicPack> = when (level) {
        EducationLevel.TK -> listOf(
            QuizTopicPack(
                "cam_tk_1", "English", "Cambridge Early Years: Phonics & Inquiry", level,
                listOf(
                    QuizQuestion("Which word begins with the /s/ sound?", listOf("Sun", "Ball", "Dog", "Hat"), 0, "'Sun' begins with the crisp /s/ phoneme."),
                    QuizQuestion("Blend the sounds /c/ - /a/ - /t/. What word do you hear?", listOf("Cup", "Cat", "Car", "Cot"), 1, "Blending c-a-t forms 'Cat'!"),
                    QuizQuestion("If we test whether a plastic toy floats in water, what are we doing?", listOf("Observing an experiment", "Hiding books", "Sleeping", "Drawing letters"), 0, "Cambridge Early Years fosters learning by asking questions and observing."),
                    QuizQuestion("Which group has MORE stars: 5 stars or 3 stars?", listOf("3 stars", "5 stars", "They are zero", "Same"), 1, "5 is 2 more than 3."),
                    QuizQuestion("Count forward from 6: 6, 7, ___, 9", listOf("5", "8", "10", "4"), 1, "8 fits right between 7 and 9."),
                    QuizQuestion("Which feeling matches helping a classmate pick up dropped crayons?", listOf("Kindness", "Anger", "Fear", "Boredom"), 0, "Helping friends builds caring classroom communities.")
                ),
                curriculumTag = "Cambridge Early Years",
                learningObjective = "Phonics blending, counting comparison, and early scientific curiosity."
            )
        )
        EducationLevel.SD -> listOf(
            QuizTopicPack(
                "cam_sd_sci", "Science", "Cambridge Primary: Scientific Enquiry & Fair Tests", level,
                listOf(
                    QuizQuestion("In a fair test checking which soil grows beans fastest, what MUST stay the same for every pot?", listOf("Amount of water and sunlight", "Nothing at all", "Different seeds in each pot", "Measuring one pot in cm and one in kg"), 0, "A fair test changes only ONE independent variable (soil type) while controlling water and light."),
                    QuizQuestion("What is a prediction (hypothesis) before starting an investigation?", listOf("A reasoned guess based on science knowledge", "A random number after the test", "Cleaning the glassware", "Writing the date only"), 0, "Cambridge Scientific Enquiry teaches learners to make evidence-based predictions."),
                    QuizQuestion("Why do we repeat a measurement 3 times?", listOf("To improve reliability and spot unusual outliers", "To waste notebook paper", "To change the answer", "To skip making a table"), 0, "Repeated trials reduce measurement error."),
                    QuizQuestion("Which graph best compares rainfall across 5 different cities?", listOf("Bar chart", "Alphabet soup", "Clock face", "Number line of 1 number"), 0, "Bar charts compare discrete categories clearly."),
                    QuizQuestion("When dissolving sugar in warm water vs. cold water, why does warm water dissolve faster?", listOf("Warmer particles move faster and collide more often", "Cold water has no molecules", "Sugar turns into metal", "Gravity turns off"), 0, "Higher kinetic energy speeds up particle mixing."),
                    QuizQuestion("How should a Cambridge young scientist record unexpected results?", listOf("Record honestly and discuss possible reasons", "Erase the number to look 'right'", "Blame the ruler without checking", "Stop observing"), 0, "Scientific integrity values honest data and thoughtful evaluation.")
                ),
                curriculumTag = "Cambridge Primary",
                learningObjective = "Master Fair Testing, controlled variables, and evidence-based conclusions."
            )
        )
        EducationLevel.SMP -> listOf(
            QuizTopicPack(
                "cam_smp_1", "Math", "Cambridge Lower Secondary: Ratio, Indices & Data", level,
                listOf(
                    QuizQuestion("Simplify the index expression: 3⁴ × 3²", listOf("3⁶", "3⁸", "9⁶", "3²"), 0, "When multiplying equal bases, add exponents: 3^(4+2) = 3⁶."),
                    QuizQuestion("A map scale is 1 : 50,000. How many kilometers is 4 cm on the map?", listOf("0.2 km", "2 km", "20 km", "5 km"), 1, "4 × 50,000 cm = 200,000 cm = 2,000 m = 2 km."),
                    QuizQuestion("Find the median of the dataset: 12, 7, 19, 10, 15", listOf("10", "12", "15", "12.6"), 1, "Ordered: 7, 10, 12, 15, 19 -> the middle value is 12."),
                    QuizQuestion("A jacket costs $80 and is discounted by 15%. What is the sale price?", listOf("$65", "$68", "$72", "$12"), 1, "15% of 80 is $12; $80 - $12 = $68."),
                    QuizQuestion("Which inequality represents 'x is at least 12'?", listOf("x < 12", "x > 12", "x ≥ 12", "x ≤ 12"), 2, "'At least 12' includes 12 and anything greater: x ≥ 12."),
                    QuizQuestion("What is the exterior angle sum of any convex polygon?", listOf("180°", "360°", "540°", "720°"), 1, "Walking all the way around any convex polygon turns a full 360°.")
                ),
                curriculumTag = "Cambridge Lower Secondary",
                learningObjective = "Apply laws of indices, scale ratios, averages, and geometric reasoning."
            )
        )
        EducationLevel.SMA -> listOf(
            QuizTopicPack(
                "cam_sma_igcse", "Computing", "Cambridge IGCSE/A-Level: Logic, Security & Complexity", level,
                listOf(
                    QuizQuestion("Convert hexadecimal 2F into denary (decimal).", listOf("31", "47", "45", "52"), 1, "2×16 + 15×1 = 32 + 15 = 47."),
                    QuizQuestion("Which validation check ensures a student's age is between 5 and 19?", listOf("Range check", "Format check only", "Parity bit", "Checksum hash"), 0, "A range check verifies numeric input lies within valid lower and upper bounds."),
                    QuizQuestion("In packet switching, why does each packet carry a sequence number?", listOf("So the receiver can reassemble out-of-order packets accurately", "To double cable length", "To turn Wi-Fi off", "To compress JPEGs"), 0, "Packets may take different network routes and arrive out of order."),
                    QuizQuestion("What distinguishes Lossless from Lossy compression for program source code?", listOf("Code must use Lossless compression so every exact character is preserved", "Lossy makes code run faster by dropping keywords", "Both delete comments randomly", "Code cannot be compressed"), 0, "Losing even one symbol in code breaks compilation."),
                    QuizQuestion("What is the purpose of an Automated Checksum during file download?", listOf("Detect whether bits were corrupted during transmission", "Encrypt user passwords", "Increase monitor refresh rate", "Print the file"), 0, "Comparing transmitted and computed checksums flags transmission corruption."),
                    QuizQuestion("In Boolean algebra, simplify (A AND B) OR (A AND NOT B).", listOf("A", "B", "NOT A", "0"), 0, "Factor A: A AND (B OR NOT B) = A AND 1 = A.")
                ),
                curriculumTag = "Cambridge IGCSE / AS-Level",
                learningObjective = "Hexadecimal conversion, data validation, networking packets, and Boolean logic."
            )
        )
    }

    private fun k13PacksFor(level: EducationLevel): List<QuizTopicPack> = listOf(
        QuizTopicPack(
            id = "k13_${level.code.lowercase()}_tematik",
            subject = if (level == EducationLevel.TK || level == EducationLevel.SD) "Bahasa Indonesia" else "IPS",
            title = "Kurikulum 2013 (K-13): Latihan Kompetensi Dasar (${level.code})",
            level = level,
            curriculumTag = "Kurikulum 2013 (K-13)",
            learningObjective = "Penguatan KI-3 (Pengetahuan) & KI-4 (Keterampilan) sesuai K-13.",
            questions = listOf(
                QuizQuestion("Dalam pendekatan saintifik 5M pada Kurikulum 2013, langkah pertama saat mempelajari topik baru adalah...", listOf("Mengamati (Observing)", "Menghafal jawaban ujian", "Menyimpulkan tanpa data", "Mengabaikan pertanyaan"), 0, "Pendekatan 5M K-13 dimulai dari Mengamati, Menanya, Mengumpulkan informasi, Menalar, dan Mengomunikasikan."),
                QuizQuestion("Setelah mengamati peristiwa atau teks bacaan, langkah kedua dalam 5M adalah...", listOf("Menanya (merumuskan pertanyaan kritis)", "Menutup buku", "Mengganti topik lain", "Berhenti belajar"), 0, "Menanya melatih rasa ingin tahu aktif terhadap fenomena yang diamati."),
                QuizQuestion("Penilaian KI-1 dan KI-2 dalam K-13 menekankan pada...", listOf("Sikap spiritual dan sikap sosial (jujur, disiplin, peduli)", "Kecepatan mengetik saja", "Nilai ulangan hafalan semata", "Tinggi badan"), 0, "K-13 menyeimbangkan sikap (KI-1/KI-2), pengetahuan (KI-3), dan keterampilan (KI-4)."),
                QuizQuestion("Ketika siswa mempresentasikan hasil laporan percobaan di depan kelas, mereka sedang melatih langkah 5M ke-5 yaitu...", listOf("Mengomunikasikan", "Mengamati diam-diam", "Menyembunyikan grafik", "Mengulang soal"), 0, "Menyajikan hasil secara lisan atau tertulis melatih keterampilan komunikasi ilmiah."),
                QuizQuestion("Contoh pengintegrasian tematik antara IPS dan Bahasa Indonesia adalah...", listOf("Menulis teks laporan hasil wawancara pelaku usaha ekonomi lokal", "Menghitung akar kuadrat tanpa bacaan", "Menggambar tanpa keterangan", "Menghafal angka acak"), 0, "Pembelajaran tematik menghubungkan konsep antarmata pelajaran dalam konteks nyata."),
                QuizQuestion("Mengapa kejujuran saat mengerjakan kuis merupakan bagian penting dari evaluasi diri?", listOf("Agar guru dan siswa tahu bagian mana yang masih perlu diperkuat", "Agar terlihat sibuk", "Supaya tidak perlu belajar lagi", "Hanya formalitas"), 0, "Evaluasi jujur menghasilkan umpan balik akurat untuk perbaikan belajar.")
            )
        )
    )

    private fun ibPacksFor(level: EducationLevel): List<QuizTopicPack> = listOf(
        QuizTopicPack(
            id = "ib_${level.code.lowercase()}_inquiry",
            subject = if (level == EducationLevel.TK || level == EducationLevel.SD) "Science" else "History",
            title = "IB Learner Profile: Inquiry & Global Context (${level.code})",
            level = level,
            curriculumTag = "IB (${if (level == EducationLevel.TK || level == EducationLevel.SD) "PYP" else if (level == EducationLevel.SMP) "MYP" else "DP"})",
            learningObjective = "IB Approaches to Learning: Critical inquiry, reflection & evidence.",
            questions = listOf(
                QuizQuestion("Which IB Learner Profile trait describes checking multiple viewpoints before forming a conclusion?", listOf("Open-minded & Inquirer", "Impulsive guesser", "Unreflective", "Single-source reader"), 0, "IB learners seek diverse perspectives and evaluate evidence thoughtfully."),
                QuizQuestion("Why does IB emphasize 'Reflection' after finishing a project or quiz?", listOf("To understand strengths, mistakes, and strategies for next time", "To copy someone else's notes", "To forget the unit faster", "To avoid setting goals"), 0, "Reflective learners turn feedback from every quiz into measurable growth."),
                QuizQuestion("In an interdisciplinary inquiry on clean water, which two subjects connect best?", listOf("Chemistry/Science (filtration) & Social Studies (access & policy)", "Only calligraphy", "Only jumping jacks", "None"), 0, "Real-world global contexts link scientific methods with human communities."),
                QuizQuestion("What distinguishes a strong research question from a trivial yes/no fact lookup?", listOf("It explores 'how' or 'why' relationships using evidence", "It can be answered in 1 word with no explanation", "It has no relation to evidence", "It avoids analysis"), 0, "IB inquiry favors conceptual and debatable questions requiring reasoning."),
                QuizQuestion("Academic honesty in IB requires learners to...", listOf("Cite every outside source and express ideas in their own words", "Copy paragraphs unchanged", "Invent fake references", "Hide group contributions"), 0, "Integrity builds genuine mastery and respects original creators."),
                QuizQuestion("Being a 'Communicator' in multilingual learning means...", listOf("Sharing complex ideas clearly across languages and media", "Never listening to peers", "Using jargon to confuse others", "Refusing feedback"), 0, "Effective communicators adapt explanations clearly for their audience.")
            )
        )
    )

    private fun pearsonEdexcelPacksFor(level: EducationLevel): List<QuizTopicPack> = when (level) {
        EducationLevel.TK -> listOf(
            QuizTopicPack(
                id = "edexcel_tk_early",
                subject = "Math",
                title = "Pearson Edexcel Early Years: Number Sense & Shapes",
                level = level,
                curriculumTag = "Pearson Edexcel Early Years",
                learningObjective = "Count objects to 10, compare quantities, and recognize 2D shapes.",
                questions = listOf(
                    QuizQuestion("Count the apples: 🍎🍎🍎🍎 + 🍎. How many apples altogether?", listOf("4", "5", "6", "3"), 1, "Start with 4 apples and count 1 more: 5 apples altogether!"),
                    QuizQuestion("Which number completes the counting track: 3, 4, ___, 6?", listOf("2", "5", "7", "8"), 1, "Counting forwards in ones gives 3, 4, 5, 6."),
                    QuizQuestion("Which 2D shape has 4 corners and 2 long sides plus 2 short sides?", listOf("Triangle", "Rectangle", "Circle", "Pentagon"), 1, "A rectangle has 4 right corners with opposite sides equal."),
                    QuizQuestion("If Acil has 7 cubes and takes away 3, how many cubes remain?", listOf("3", "4", "5", "10"), 1, "Counting back 3 from 7 gives 6, 5, 4!"),
                    QuizQuestion("Which bag holds FEWER counters: Bag A with 2 counters or Bag B with 6 counters?", listOf("Bag B", "Bag A", "Both hold zero", "Cannot count"), 1, "2 is smaller than 6, so Bag A has fewer counters."),
                    QuizQuestion("Which sound starts the word 'Butterfly'?", listOf("/b/", "/m/", "/t/", "/s/"), 0, "'Butterfly' starts with the voiced /b/ phoneme.")
                )
            )
        )
        EducationLevel.SD -> listOf(
            QuizTopicPack(
                id = "edexcel_sd_iprimary",
                subject = "Science",
                title = "Pearson Edexcel iPrimary: Scientific Enquiry & Forces",
                level = level,
                curriculumTag = "Pearson Edexcel iPrimary",
                learningObjective = "Pearson iPrimary objectives: Living things, materials, forces, and fair tests.",
                questions = listOf(
                    QuizQuestion("In a Pearson iPrimary fair test on parachute drop speed, which variable should you change if testing canopy size?", listOf("Size of the parachute canopy", "Height of every drop", "Stopwatch person", "Mass of all toy figures at once"), 0, "In a fair test, only the tested independent variable (canopy size) changes while drop height and weight stay constant."),
                    QuizQuestion("Which material is a good electrical insulator used to coat copper wires safely?", listOf("Plastic / rubber", "Aluminum foil", "Iron nail", "Salt water"), 0, "Plastic does not conduct electricity easily, protecting hands from shocks."),
                    QuizQuestion("What force pulls a dropped pencil downward toward the floor?", listOf("Friction", "Gravity", "Magnetism", "Upthrust"), 1, "Gravity pulls masses toward the center of the Earth."),
                    QuizQuestion("Complete the food chain: Grass → Rabbit → ___. What role does the rabbit play?", listOf("Primary consumer (herbivore)", "Producer", "Decomposer only", "Mineral"), 0, "Rabbits eat grass (producers), making them primary consumers."),
                    QuizQuestion("Calculate the perimeter of a regular pentagon with side length 6 cm.", listOf("24 cm", "30 cm", "36 cm", "12 cm"), 1, "A pentagon has 5 equal sides: 5 × 6 cm = 30 cm."),
                    QuizQuestion("When salt completely dissolves in water to form salt water, salt water is called a...", listOf("Solution", "Solid block", "Magnet", "Gas cloud"), 0, "A soluble solid dissolved evenly in a liquid forms a transparent solution.")
                )
            )
        )
        EducationLevel.SMP -> listOf(
            QuizTopicPack(
                id = "edexcel_smp_ilowersec",
                subject = "Math",
                title = "Pearson Edexcel iLowerSecondary: Algebra, Ratio & Probability",
                level = level,
                curriculumTag = "Pearson Edexcel iLowerSecondary",
                learningObjective = "Pearson iLowerSecondary mastery: Expressions, ratios, angles & probability.",
                questions = listOf(
                    QuizQuestion("Expand and simplify: 3(2x - 5) + 4x", listOf("10x - 15", "6x - 5", "10x - 5", "2x + 15"), 0, "Multiply 3 across (2x - 5) to get 6x - 15, then add 4x: 10x - 15."),
                    QuizQuestion("Divide $120 in the ratio 2 : 3. What is the larger share?", listOf("$48", "$60", "$72", "$80"), 2, "Total parts = 2 + 3 = 5; 1 part = $24; larger share = 3 × $24 = $72."),
                    QuizQuestion("A fair 6-sided die is rolled once. What is the probability of rolling an even number greater than 2?", listOf("1/6", "1/3", "1/2", "2/3"), 1, "Even numbers > 2 are {4, 6}, which is 2 out of 6 outcomes = 1/3."),
                    QuizQuestion("Work out the size of one interior angle of a regular hexagon.", listOf("108°", "120°", "135°", "60°"), 1, "Exterior angle = 360°/6 = 60°, so interior angle = 180° - 60° = 120°."),
                    QuizQuestion("Make 't' the subject of the velocity formula v = u + at.", listOf("t = (v - u) / a", "t = v + u / a", "t = (v + u) · a", "t = a / (v - u)"), 0, "Subtract u: v - u = at, then divide by a: t = (v - u) / a."),
                    QuizQuestion("Convert a speed of 72 km/h into metres per second (m/s).", listOf("10 m/s", "20 m/s", "25 m/s", "36 m/s"), 1, "72,000 m / 3,600 s = 20 m/s (or divide km/h by 3.6).")
                )
            )
        )
        EducationLevel.SMA -> listOf(
            QuizTopicPack(
                id = "edexcel_sma_igcse",
                subject = "Physics",
                title = "Pearson Edexcel Int. GCSE / IAL: Mechanics, Waves & Calculus",
                level = level,
                curriculumTag = "Pearson Edexcel Int. GCSE / IAL",
                learningObjective = "Edexcel command-word problem solving: Calculate momentum, waves & derivatives.",
                questions = listOf(
                    QuizQuestion("Calculate the momentum of a 1,200 kg car travelling at 15 m/s. (p = m × v)", listOf("80 kg·m/s", "1,215 kg·m/s", "18,000 kg·m/s", "9,000 kg·m/s"), 2, "In Edexcel Physics mark schemes, state p = m × v = 1,200 × 15 = 18,000 kg·m/s."),
                    QuizQuestion("Using SUVAT: a sprinter starts from rest (u = 0) and accelerates at 2.5 m/s² for 4 s. Calculate final velocity v.", listOf("6.5 m/s", "10 m/s", "20 m/s", "0.625 m/s"), 1, "Apply v = u + at = 0 + (2.5 × 4) = 10 m/s."),
                    QuizQuestion("A wave has frequency 250 Hz and wavelength 1.4 m. Calculate its wave speed v.", listOf("178.6 m/s", "251.4 m/s", "350 m/s", "700 m/s"), 2, "v = f × λ = 250 × 1.4 = 350 m/s."),
                    QuizQuestion("In Pearson Edexcel A-Level Pure Maths, find dy/dx when y = 5x³ - 4x + 7/x.", listOf("15x² - 4 - 7x⁻²", "15x² - 4 + 7x⁻²", "5x² - 4", "15x³ - 4x"), 0, "Rewrite 7/x as 7x⁻¹. Differentiating gives 15x² - 4 - 7x⁻²."),
                    QuizQuestion("In Edexcel exam questions, what does the command word 'State' expect compared to 'Explain'?", listOf("'State' requires a brief direct fact; 'Explain' requires linking causes using 'because'", "Both require 2-page essays", "'Explain' forbids equations", "Both mean draw a graph only"), 0, "Following Edexcel command words ensures full AO1/AO2 mark-scheme credit."),
                    QuizQuestion("Calculate the work done when a constant 45 N force pushes a trolley 6.0 m in the direction of the force.", listOf("7.5 J", "51 J", "270 J", "135 J"), 2, "Work done W = F × d = 45 × 6.0 = 270 J.")
                )
            )
        )
    }
}
