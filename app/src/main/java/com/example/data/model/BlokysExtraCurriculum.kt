package com.example.data.model

internal object BlokysNewSubjectsCurriculum {

    fun starterDecksFor(level: EducationLevel): List<Triple<String, String, List<String>>> = when (level) {
        EducationLevel.TK -> listOf(
            Triple(
                "Biology",
                "Living Things & Plants",
                listOf(
                    "Seed||A tiny baby plant waiting for water and sunshine",
                    "Roots||Hold the plant in soil and drink up water",
                    "Butterfly||Starts as a caterpillar before growing colorful wings"
                )
            ),
            Triple(
                "Physics",
                "Push, Pull & Light",
                listOf(
                    "Push||Moving something away from you, like a toy car",
                    "Pull||Bringing something closer to you, like a wagon",
                    "Shadow||A dark shape made when something blocks light"
                )
            ),
            Triple(
                "Computing",
                "Steps & Patterns",
                listOf(
                    "Pattern||Colors or shapes that repeat in order, like Red-Blue-Red-Blue",
                    "Sequence||Doing steps in the right order, like socks before shoes",
                    "Button||A switch we tap to tell a tablet or toy what to do"
                )
            ),
            Triple(
                "Bahasa Indonesia",
                "Kata Sehari-hari",
                listOf(
                    "Terima Kasih||Ucapan sopan saat menerima bantuan atau hadiah",
                    "Selamat Pagi||Salam hangat ketika bangun dan mulai belajar",
                    "Membaca||Melihat huruf dan memahami cerita seru"
                )
            ),
            Triple(
                "IPS",
                "Keluarga & Tetangga",
                listOf(
                    "Keluarga||Orang-orang terdekat di rumah yang saling menyayangi",
                    "Gotong Royong||Bekerja bersama supaya tugas cepat selesai",
                    "Pasar||Tempat orang membeli buah, sayur, dan kebutuhan rumah"
                )
            ),
            Triple(
                "Pancasila",
                "Simbol Garuda",
                listOf(
                    "Bintang||Lambang Sila ke-1: Ketuhanan Yang Maha Esa",
                    "Pohon Beringin||Lambang Sila ke-3: Persatuan Indonesia",
                    "Padi dan Kapas||Lambang Sila ke-5: Keadilan Sosial"
                )
            )
        )
        EducationLevel.SD -> listOf(
            Triple(
                "Biology",
                "Parts of Plants & Animals",
                listOf(
                    "Chlorophyll||Green pigment in leaves that captures sunlight energy",
                    "Metamorphosis||How insects like frogs and butterflies transform as they grow",
                    "Omnivore||An animal that eats both plants and other animals"
                )
            ),
            Triple(
                "Physics",
                "Forces, Magnets & Energy",
                listOf(
                    "Gravity||The force that pulls objects down toward Earth",
                    "Magnet Poles||North and South poles attract opposites and repel the same pole",
                    "Conductor||A material like copper that lets electricity or heat flow easily"
                )
            ),
            Triple(
                "Computing",
                "Algorithms & Safe Tech",
                listOf(
                    "Algorithm||A clear step-by-step recipe a computer follows to solve a problem",
                    "Input / Output||Keyboard & mouse send input; screen & speaker show output",
                    "Strong Password||A secret mix of words and numbers you never share with strangers"
                )
            ),
            Triple(
                "Bahasa Indonesia",
                "Kalimat & Ide Pokok",
                listOf(
                    "Ide Pokok||Gagasan utama yang menjadi inti pembahasan suatu paragraf",
                    "Sinonim||Dua kata berbeda yang memiliki arti sama (contoh: pintar = cerdas)",
                    "Antonim||Kata yang berlawanan makna (contoh: tinggi x rendah)"
                )
            ),
            Triple(
                "IPS",
                "Keragaman Budaya & Ekonomi",
                listOf(
                    "Sumber Daya Alam||Kekayaan alam seperti hutan, laut, dan sinar matahari",
                    "Bhinneka Tunggal Ika||Berbeda-beda suku, bahasa, dan budaya tetapi tetap satu",
                    "Produsen||Orang atau usaha yang menghasilkan barang dan jasa"
                )
            ),
            Triple(
                "Pancasila",
                "Nilai Sila & Musyawarah",
                listOf(
                    "Musyawarah||Berdiskusi bersama untuk mencapai mufakat (Sila ke-4)",
                    "Toleransi||Saling menghormati perbedaan agama dan pendapat (Sila ke-1 & 2)",
                    "Rantai Emas||Lambang Sila ke-2: Kemanusiaan yang Adil dan Beradab"
                )
            )
        )
        EducationLevel.SMP -> listOf(
            Triple(
                "Biology",
                "Cells, Organ Systems & Ecology",
                listOf(
                    "Cell Membrane||Controls which substances enter and leave a living cell",
                    "Xylem||Plant vascular tissue that carries water upward from roots to leaves",
                    "Food Web||Interconnected feeding relationships in an ecosystem"
                )
            ),
            Triple(
                "Physics",
                "Motion, Waves & Pressure",
                listOf(
                    "Speed (v)||Distance divided by time (v = d / t)",
                    "Hydrostatic Pressure||P = ρ · g · h (increases with fluid depth)",
                    "Frequency (f)||Number of wave vibrations per second, measured in Hertz (Hz)"
                )
            ),
            Triple(
                "Computing",
                "Binary, Loops & Networks",
                listOf(
                    "Binary Number||Base-2 system using only digits 0 and 1 (e.g. 101₂ = 5₁₀)",
                    "Loop||Repeating a block of instructions until a condition is met",
                    "IP Address||Unique network number identifying a device on the internet"
                )
            ),
            Triple(
                "Bahasa Indonesia",
                "Teks Eksplanasi & Majas",
                listOf(
                    "Teks Eksplanasi||Teks yang menjelaskan proses terjadinya fenomena alam atau sosial",
                    "Majas Personifikasi||Gaya bahasa yang mengumpamakan benda mati seolah hidup",
                    "Kata Baku||Kata yang penulisannya sesuai Pedoman Umum Ejaan Bahasa Indonesia"
                )
            ),
            Triple(
                "IPS",
                "Interaksi Sosial & ASEAN",
                listOf(
                    "Interaksi Sosial||Hubungan timbal balik antarindividu atau antarkelompok",
                    "ASEAN||Perhimpunan negara-negara Asia Tenggara untuk kerja sama regional",
                    "Permintaan (Demand)||Jumlah barang yang ingin dan mampu dibeli pada tingkat harga"
                )
            ),
            Triple(
                "Pancasila",
                "Konstitusi & Norma Hukum",
                listOf(
                    "UUD 1945||Hukum dasar tertulis tertinggi di Negara Kesatuan Republik Indonesia",
                    "Norma Hukum||Aturan resmi yang dibuat lembaga negara dan memiliki sanksi tegas",
                    "Kepala Banteng||Lambang Sila ke-4: Kerakyatan yang Dipimpin Hikmat Kebijaksanaan"
                )
            )
        )
        EducationLevel.SMA -> listOf(
            Triple(
                "Biology",
                "DNA, Enzymes & Genetics",
                listOf(
                    "DNA Replication||Semi-conservative copying of DNA before cell division",
                    "Enzyme Active Site||Pocket where substrate binds to speed up biochemical reactions",
                    "Mendel's Law||Segregation of alleles during gamete formation"
                )
            ),
            Triple(
                "Physics",
                "Dynamics, Work & Electromagnetism",
                listOf(
                    "Kinetic Energy||Ek = 1/2 · m · v² (energy of motion in Joules)",
                    "Momentum (p)||p = m · v (conserved in isolated collisions)",
                    "Faraday's Law||Changing magnetic flux induces electromotive force (EMF)"
                )
            ),
            Triple(
                "Computing",
                "Data Structures & Complexity",
                listOf(
                    "Binary Search||O(log n) search algorithm that halves a sorted list each step",
                    "Stack (LIFO)||Last-In, First-Out data structure supporting push and pop",
                    "SQL SELECT||Queries structured rows from a relational database table"
                )
            ),
            Triple(
                "Bahasa Indonesia",
                "Karya Ilmiah & Argumentasi",
                listOf(
                    "Tesis||Pernyataan pendapat utama yang didukung argumen dan data",
                    "Paragraf Deduktif||Paragraf dengan kalimat utama di awal lalu diikuti penjelas",
                    "Daftar Pustaka||Rujukan lengkap sumber buku, jurnal, atau artikel ilmiah"
                )
            ),
            Triple(
                "IPS",
                "Makroekonomi & Sosiologi Modern",
                listOf(
                    "Inflasi||Kenaikan harga barang dan jasa secara umum dan terus-menerus",
                    "Mobilitas Sosial||Perpindahan status atau posisi individu dalam lapisan masyarakat",
                    "PDB (GDP)||Nilai total barang dan jasa akhir yang diproduksi dalam suatu negara"
                )
            ),
            Triple(
                "Pancasila",
                "Ideologi Terbuka & HAM",
                listOf(
                    "Ideologi Terbuka||Pancasila mampu berinteraksi dengan perkembangan zaman tanpa mengubah nilai dasar",
                    "Nilai Praksis||Penerapan nyata nilai Pancasila dalam kehidupan bermasyarakat sehari-hari",
                    "Wawasan Nusantara||Cara pandang bangsa Indonesia tentang diri dan lingkungannya sebagai satu kesatuan"
                )
            )
        )
    }

    fun quizzesFor(level: EducationLevel): List<QuizTopicPack> = when (level) {
        EducationLevel.TK -> listOf(
            QuizTopicPack(
                "tk_bio_1", "Biology", "Plants & Animal Friends", level,
                listOf(
                    QuizQuestion("What does a little seed need to grow into a plant?", listOf("Water and sunlight", "Sand and glue", "Ice cream", "Paper"), 0, "Seeds need water, air, and sunlight to sprout and grow!"),
                    QuizQuestion("Which part of a plant drinks water from the soil?", listOf("Petals", "Roots", "Clouds", "Branches"), 1, "Roots anchor the plant and soak up water from the soil."),
                    QuizQuestion("What does a caterpillar turn into?", listOf("A frog", "A fish", "A butterfly", "A puppy"), 2, "Caterpillars form a chrysalis and become butterflies!")
                )
            ),
            QuizTopicPack(
                "tk_phy_1", "Physics", "Push, Pull & Shadows", level,
                listOf(
                    QuizQuestion("When you kick a soccer ball away from you, what force do you use?", listOf("Push", "Pull", "Sleep", "Melt"), 0, "Kicking pushes the ball forward away from you!"),
                    QuizQuestion("When is your shadow made?", listOf("When your body blocks light", "When you close your eyes", "Only at midnight", "When it rains"), 0, "Shadows form when an object blocks a beam of light."),
                    QuizQuestion("Which object is heaviest to lift?", listOf("A feather", "A bowling ball", "A leaf", "A balloon"), 1, "A bowling ball has the most mass, so gravity pulls on it more.")
                )
            ),
            QuizTopicPack(
                "tk_comp_1", "Computing", "Fun Patterns & Order", level,
                listOf(
                    QuizQuestion("What comes next in the pattern: Red, Blue, Red, Blue, Red, ___?", listOf("Green", "Blue", "Yellow", "Purple"), 1, "The pattern alternates Red then Blue, so Blue comes next!"),
                    QuizQuestion("Which comes FIRST when getting dressed?", listOf("Tie shoelaces", "Put on socks", "Walk outside", "Wear boots"), 1, "Just like a computer algorithm, socks go on before shoes!"),
                    QuizQuestion("What do you tap on a screen to start a game?", listOf("A pillow", "A button", "A spoon", "A rock"), 1, "Buttons send an input command when tapped.")
                )
            ),
            QuizTopicPack(
                "tk_bindo_1", "Bahasa Indonesia", "Kata Sopan & Salam", level,
                listOf(
                    QuizQuestion("Apa yang kita ucapkan saat diberi bantuan oleh teman?", listOf("Terima kasih", "Selamat tidur", "Sampai nanti", "Permisi"), 0, "Mengucapkan 'Terima kasih' adalah tanda menghargai kebaikan teman."),
                    QuizQuestion("Salam apa yang diucapkan saat bangun tidur di pagi hari?", listOf("Selamat malam", "Selamat pagi", "Selamat jalan", "Maaf"), 1, "'Selamat pagi' adalah sapaan hangat di pagi hari."),
                    QuizQuestion("Jika tidak sengaja menabrak teman, kita mengucapkan...", listOf("Halo", "Maaf", "Hebat", "Ayo"), 1, "Mengucapkan 'Maaf' menunjukkan sikap santun dan peduli.")
                )
            ),
            QuizTopicPack(
                "tk_ips_1", "IPS", "Keluarga & Tolong-Menolong", level,
                listOf(
                    QuizQuestion("Bekerja bersama-sama membersihkan kelas disebut...", listOf("Gotong royong", "Tidur siang", "Bersembunyi", "Menangis"), 0, "Gotong royong membuat pekerjaan berat menjadi ringan dan cepat."),
                    QuizQuestion("Di mana orang biasanya membeli sayur dan buah segar?", listOf("Perpustakaan", "Pasar", "Bandara", "Bioskop"), 1, "Pasar adalah tempat bertemunya penjual dan pembeli kebutuhan sehari-hari."),
                    QuizQuestion("Siapa yang menjaga kita dan menyayangi kita di rumah?", listOf("Keluarga", "Lampu jalan", "Awan", "Sepatu"), 0, "Keluarga saling menjaga dan menyayangi di rumah.")
                )
            ),
            QuizTopicPack(
                "tk_pnc_1", "Pancasila", "Lambang Garuda Pancasila", level,
                listOf(
                    QuizQuestion("Apa lambang Sila Pertama Pancasila?", listOf("Bintang", "Roda", "Pensil", "Rumah"), 0, "Bintang emas melambangkan Sila Pertama: Ketuhanan Yang Maha Esa."),
                    QuizQuestion("Berapa jumlah sila dalam Pancasila?", listOf("3", "4", "5", "6"), 2, "Panca artinya lima—Pancasila memiliki 5 sila!"),
                    QuizQuestion("Pohon beringin adalah lambang sila tentang...", listOf("Persatuan", "Tidur", "Makan siang", "Olahraga"), 0, "Pohon beringin melambangkan Persatuan Indonesia (Sila ke-3).")
                )
            )
        )
        EducationLevel.SD -> listOf(
            QuizTopicPack(
                "sd_bio_1", "Biology", "Plants, Habitats & Food Chains", level,
                listOf(
                    QuizQuestion("Which green substance helps leaves capture sunlight?", listOf("Chlorophyll", "Calcium", "Nitrogen", "Sugar"), 0, "Chlorophyll absorbs sunlight for photosynthesis and makes leaves green."),
                    QuizQuestion("An animal that eats BOTH plants and meat is called a(n)...", listOf("Herbivore", "Carnivore", "Omnivore", "Decomposer"), 2, "Omnivores eat both plant and animal foods."),
                    QuizQuestion("Which living thing makes its own food from sunlight?", listOf("Rabbit", "Mango tree", "Eagle", "Mushroom"), 1, "Green plants like mango trees are producers.")
                )
            ),
            QuizTopicPack(
                "sd_phy_1", "Physics", "Magnets, Forces & Circuits", level,
                listOf(
                    QuizQuestion("What happens when two North magnet poles face each other?", listOf("They attract", "They repel", "They melt", "Nothing happens"), 1, "Like magnetic poles repel each other; opposite poles attract."),
                    QuizQuestion("Which force pulls a dropped pencil toward the floor?", listOf("Friction", "Gravity", "Magnetism", "Wind"), 1, "Earth's gravity pulls objects downward."),
                    QuizQuestion("Which material is a good electrical conductor?", listOf("Rubber", "Wood", "Copper wire", "Plastic"), 2, "Metals like copper allow electric current to flow easily.")
                )
            ),
            QuizTopicPack(
                "sd_comp_1", "Computing", "Algorithms & Digital Safety", level,
                listOf(
                    QuizQuestion("What is an algorithm?", listOf("A computer monitor", "A step-by-step set of instructions", "A Wi-Fi cable", "A battery"), 1, "An algorithm gives clear ordered steps to solve a problem."),
                    QuizQuestion("Which device is an INPUT device?", listOf("Speaker", "Printer", "Keyboard", "Projector"), 2, "A keyboard sends typed letters into the computer as input."),
                    QuizQuestion("What should you do if a stranger online asks for your home address?", listOf("Tell them politely", "Never share and tell a parent/teacher", "Post it publicly", "Send a photo"), 1, "Always keep personal details private and tell a trusted adult.")
                )
            ),
            QuizTopicPack(
                "sd_bindo_1", "Bahasa Indonesia", "Ide Pokok, Sinonim & Antonim", level,
                listOf(
                    QuizQuestion("Apa yang dimaksud dengan ide pokok dalam paragraf?", listOf("Kalimat paling pendek", "Gagasan utama yang dibahas paragraf", "Judul buku", "Tanda titik"), 1, "Ide pokok adalah inti utama yang dijelaskan oleh kalimat-kalimat penjelas."),
                    QuizQuestion("Apa sinonim (persamaan kata) dari kata 'rajin'?", listOf("Malas", "Giat", "Sedih", "Lupa"), 1, "'Giat' memiliki arti yang sejalan dengan 'rajin'."),
                    QuizQuestion("Apa antonim (lawan kata) dari 'luas'?", listOf("Besar", "Lebar", "Sempit", "Panjang"), 2, "Lawan kata dari 'luas' adalah 'sempit'.")
                )
            ),
            QuizTopicPack(
                "sd_ips_1", "IPS", "Sumber Daya Alam & Budaya", level,
                listOf(
                    QuizQuestion("Contoh sumber daya alam yang dapat diperbarui adalah...", listOf("Batu bara", "Minyak bumi", "Sinar matahari dan air", "Emas"), 2, "Sinar matahari dan air terus tersedia secara alami."),
                    QuizQuestion("Semboyan 'Bhinneka Tunggal Ika' berarti...", listOf("Bersama selalu menang", "Berbeda-beda tetapi tetap satu jua", "Cepat dan tepat", "Belajar setiap hari"), 1, "Semboyan ini menegaskan persatuan Indonesia dalam keberagaman budaya."),
                    QuizQuestion("Petani yang menanam padi berperan sebagai...", listOf("Produsen", "Konsumen", "Kurir", "Penonton"), 0, "Produsen adalah pihak yang menghasilkan barang.")
                )
            ),
            QuizTopicPack(
                "sd_pnc_1", "Pancasila", "Pengamalan Nilai Pancasila", level,
                listOf(
                    QuizQuestion("Memilih ketua kelas dengan berdiskusi bersama mencerminkan Sila ke-...", listOf("1", "2", "3", "4"), 3, "Sila ke-4 mengutamakan musyawarah untuk mufakat."),
                    QuizQuestion("Lambang Rantai Emas pada Garuda Pancasila melambangkan Sila ke-...", listOf("2 (Kemanusiaan yang Adil dan Beradab)", "1 (Ketuhanan)", "3 (Persatuan)", "5 (Keadilan Sosial)"), 0, "Rantai emas melambangkan Sila ke-2."),
                    QuizQuestion("Menghormati teman yang sedang beribadah sesuai agamanya adalah wujud sila...", listOf("Ketuhanan Yang Maha Esa", "Kerakyatan", "Keadilan", "Persatuan"), 0, "Sila pertama mengajarkan iman dan toleransi antarumat beragama.")
                )
            )
        )
        EducationLevel.SMP -> listOf(
            QuizTopicPack(
                "smp_bio_1", "Biology", "Cells, Tissues & Ecosystems", level,
                listOf(
                    QuizQuestion("Which cell structure regulates materials entering and leaving the cell?", listOf("Cell membrane", "Nucleolus", "Ribosome", "Golgi body"), 0, "The selectively permeable cell membrane controls transport in and out."),
                    QuizQuestion("In plants, which tissue transports water from roots to leaves?", listOf("Phloem", "Xylem", "Epidermis", "Cortex"), 1, "Xylem vessels carry water and dissolved minerals upward."),
                    QuizQuestion("What role do bacteria and fungi play in a food web?", listOf("Top predators", "Producers", "Decomposers", "Primary consumers"), 2, "Decomposers break down dead matter and recycle nutrients.")
                )
            ),
            QuizTopicPack(
                "smp_phy_1", "Physics", "Motion, Pressure & Waves", level,
                listOf(
                    QuizQuestion("A runner covers 150 meters in 30 seconds. What is their average speed?", listOf("3 m/s", "5 m/s", "15 m/s", "4500 m/s"), 1, "v = d / t = 150 m / 30 s = 5 m/s."),
                    QuizQuestion("What is the SI unit for wave frequency?", listOf("Newton", "Joule", "Hertz", "Pascal"), 2, "Frequency is measured in Hertz (Hz), meaning cycles per second."),
                    QuizQuestion("Why does water pressure increase as a diver swims deeper?", listOf("Lower gravity", "Greater column weight of water above", "Warmer temperature", "Less salt"), 1, "Hydrostatic pressure P = ρ·g·h grows directly with depth h.")
                )
            ),
            QuizTopicPack(
                "smp_comp_1", "Computing", "Binary, Logic & Networks", level,
                listOf(
                    QuizQuestion("What is the decimal value of binary 1010?", listOf("8", "10", "12", "5"), 1, "1×8 + 0×4 + 1×2 + 0×1 = 10."),
                    QuizQuestion("Which programming construct repeats instructions while a condition is true?", listOf("Variable", "Loop", "Comment", "Constant"), 1, "Loops (for/while) automate repeated steps."),
                    QuizQuestion("What does an IP address identify on a network?", listOf("Font size", "A connected device's network location", "Screen brightness", "Battery level"), 1, "Every device uses an IP address to send and receive network packets.")
                )
            ),
            QuizTopicPack(
                "smp_bindo_1", "Bahasa Indonesia", "Teks Eksplanasi & Kebahasaan", level,
                listOf(
                    QuizQuestion("Teks yang menguraikan sebab-akibat terjadinya gempa bumi termasuk jenis...", listOf("Teks eksplanasi", "Teks prosedur", "Puisi rakyat", "Teks negosiasi"), 0, "Teks eksplanasi menjelaskan proses dan hubungan kausal fenomena alam/sosial."),
                    QuizQuestion("Kalimat 'Angin malam membisikkan ketenangan' menggunakan majas...", listOf("Hiperbola", "Personifikasi", "Ironi", "Litotes"), 1, "Personifikasi memberi sifat manusia ('membisikkan') kepada benda tak bernyawa."),
                    QuizQuestion("Manakah penulisan kata baku yang benar?", listOf("Apotik", "Praktek", "Analisis", "Resiko"), 2, "'Analisis' adalah bentuk baku (bukan analisa; apotek; praktik; risiko).")
                )
            ),
            QuizTopicPack(
                "smp_ips_1", "IPS", "Ekonomi & Kerja Sama ASEAN", level,
                listOf(
                    QuizQuestion("Menurut hukum permintaan, jika harga barang naik (ceteris paribus), maka jumlah yang diminta...", listOf("Naik", "Turun", "Tetap dua kali lipat", "Tidak berubah"), 1, "Harga dan jumlah permintaan berbanding terbalik."),
                    QuizQuestion("Organisasi kerja sama negara-negara di Asia Tenggara disebut...", listOf("NATO", "ASEAN", "OPEC", "Uni Eropa"), 1, "ASEAN beranggotakan negara-negara di kawasan Asia Tenggara."),
                    QuizQuestion("Syarat utama terjadinya interaksi sosial adalah adanya...", listOf("Kontak sosial dan komunikasi", "Teknologi tinggi", "Persaingan ketat", "Jarak geografis jauh"), 0, "Interaksi sosial memerlukan kontak dan komunikasi dua arah.")
                )
            ),
            QuizTopicPack(
                "smp_pnc_1", "Pancasila", "UUD 1945 & Norma Masyarakat", level,
                listOf(
                    QuizQuestion("Norma yang memiliki sanksi tegas dan memaksa dari negara adalah...", listOf("Norma kesopanan", "Norma hukum", "Norma kebiasaan", "Norma mode"), 1, "Norma hukum bersumber dari peraturan resmi negara."),
                    QuizQuestion("Kedudukan Pancasila sebagai dasar negara tercantum dalam...", listOf("Pembukaan UUD 1945 alinea ke-4", "Peraturan lalu lintas", "Surat edaran sekolah", "Kalender nasional"), 0, "Rumusan sah Pancasila terdapat dalam Pembukaan UUD 1945 alinea ke-4."),
                    QuizQuestion("Kepala Banteng pada perisai Garuda melambangkan sila ke-...", listOf("2", "3", "4", "5"), 2, "Kepala Banteng melambangkan Sila ke-4 tentang kerakyatan & musyawarah.")
                )
            )
        )
        EducationLevel.SMA -> listOf(
            QuizTopicPack(
                "sma_bio_1", "Biology", "Molecular Biology & Genetics", level,
                listOf(
                    QuizQuestion("During transcription, DNA is used as a template to synthesize...", listOf("mRNA", "Lipids", "Cellulose", "ATP synthase"), 0, "RNA polymerase builds a complementary mRNA strand from DNA."),
                    QuizQuestion("How do enzymes speed up chemical reactions?", listOf("Raising body temperature", "Lowering activation energy", "Increasing pH to 14", "Destroying substrates"), 1, "Enzymes stabilize the transition state, lowering activation energy."),
                    QuizQuestion("Crossing two heterozygous Ss pea plants gives what dominant-to-recessive phenotype ratio?", listOf("1:1", "2:1", "3:1", "9:3:3:1"), 2, "SS, Ss, Ss express dominant (3) while ss expresses recessive (1).")
                )
            ),
            QuizTopicPack(
                "sma_phy_1", "Physics", "Work, Energy & Electromagnetism", level,
                listOf(
                    QuizQuestion("A 2 kg object moves at 4 m/s. What is its kinetic energy?", listOf("8 J", "16 J", "32 J", "4 J"), 1, "Ek = 1/2 · m · v² = 0.5 × 2 × 16 = 16 J."),
                    QuizQuestion("What quantity is conserved in all isolated two-body collisions?", listOf("Temperature", "Total linear momentum", "Acceleration", "Voltage"), 1, "Total momentum p = m·v remains constant when net external force is zero."),
                    QuizQuestion("According to Faraday's Law, induced EMF depends on the rate of change of...", listOf("Electric resistance", "Magnetic flux", "Mass density", "Gravitational force"), 1, "ε = -N · dΦ/dt.")
                )
            ),
            QuizTopicPack(
                "sma_comp_1", "Computing", "Algorithms & Data Structures", level,
                listOf(
                    QuizQuestion("What is the worst-case time complexity of Binary Search on a sorted array of size n?", listOf("O(1)", "O(log n)", "O(n)", "O(n²)"), 1, "Binary search halves the remaining search space on each comparison."),
                    QuizQuestion("Which data structure follows Last-In, First-Out (LIFO)?", listOf("Queue", "Stack", "Hash Table", "Graph"), 1, "Items pushed onto a Stack are popped in reverse (LIFO) order."),
                    QuizQuestion("In SQL, which clause filters rows before grouping?", listOf("ORDER BY", "WHERE", "LIMIT", "JOIN"), 1, "WHERE filters individual rows matching a condition.")
                )
            ),
            QuizTopicPack(
                "sma_bindo_1", "Bahasa Indonesia", "Argumentasi & Karya Ilmiah", level,
                listOf(
                    QuizQuestion("Paragraf yang kalimat utamanya terletak di awal paragraf disebut...", listOf("Induktif", "Deduktif", "Campuran", "Naratif"), 1, "Paragraf deduktif bergerak dari pernyataan umum di awal ke rincian."),
                    QuizQuestion("Bagian karya ilmiah yang mencantumkan seluruh sumber rujukan secara alfabetis adalah...", listOf("Abstrak", "Daftar pustaka", "Kata pengantar", "Lampiran"), 1, "Daftar pustaka mendokumentasikan sumber referensi secara lengkap."),
                    QuizQuestion("Dalam teks eksposisi, bagian yang memuat pernyataan pendapat penulis disebut...", listOf("Tesis", "Orientasi", "Koda", "Resolusi"), 0, "Tesis berisi gagasan atau pendirian utama penulis sebelum argumentasi.")
                )
            ),
            QuizTopicPack(
                "sma_ips_1", "IPS", "Ekonomi Makro & Sosiologi", level,
                listOf(
                    QuizQuestion("Kenaikan tingkat harga umum barang dan jasa secara terus-menerus disebut...", listOf("Deflasi", "Inflasi", "Devaluasi", "Subsidi"), 1, "Inflasi menurunkan daya beli uang apabila tidak diimbangi kenaikan pendapatan."),
                    QuizQuestion("Perpindahan status sosial seseorang dari kelas bawah ke kelas menengah merupakan contoh...", listOf("Mobilitas sosial vertikal naik", "Mobilitas horizontal", "Asimilasi budaya", "Integrasi teritorial"), 0, "Kenaikan strata status adalah mobilitas vertikal ke atas (social climbing)."),
                    QuizQuestion("Nilai seluruh barang dan jasa akhir yang diproduksi dalam batas wilayah suatu negara selama satu tahun adalah...", listOf("PDB (GDP)", "Indeks Gini", "Neraca Pembayaran", "Pajak Bumi"), 0, "Produk Domestik Bruto (GDP) mengukur output ekonomi domestik total.")
                )
            ),
            QuizTopicPack(
                "sma_pnc_1", "Pancasila", "Ideologi Terbuka & Demokrasi", level,
                listOf(
                    QuizQuestion("Mengapa Pancasila disebut sebagai ideologi terbuka?", listOf("Bisa diganti setiap tahun", "Nilai dasarnya tetap, namun nilai instrumental dan praksisnya adaptif terhadap perkembangan zaman", "Hanya berlaku bagi pelajar", "Menolak semua perubahan teknologi"), 1, "Ideologi terbuka mempertahankan nilai dasar sambil menyesuaikan penerapan kontekstual."),
                    QuizQuestion("Penerapan nyata sila Pancasila dalam tindakan warga negara sehari-hari termasuk kategori...", listOf("Nilai praksis", "Nilai abstrak", "Nilai pasif", "Nilai komersial"), 0, "Nilai praksis adalah wujud konkret nilai dasar dan instrumental dalam praktik hidup."),
                    QuizQuestion("Asas utama penyelesaian konflik dalam demokrasi Pancasila adalah...", listOf("Dominasi mayoritas mutlak", "Musyawarah untuk mufakat dengan menghormati HAM", "Boikot sepihak", "Sentralisasi penuh"), 1, "Demokrasi Pancasila menyeimbangkan musyawarah mufakat, keadilan, dan hak asasi manusia.")
                )
            )
        )
    }

    fun walkthroughsFor(level: EducationLevel): List<WalkthroughLesson> = when (level) {
        EducationLevel.TK -> listOf(
            WalkthroughLesson(
                "wt_tk_bio", "Biology", "How Seeds Grow into Plants", level, "how seeds grow into plants kids science",
                listOf(
                    WalkthroughStep("Step 1: Tiny Seed", "Inside every seed is a sleepy baby plant waiting to wake up!", "Look closely at a dry bean seed."),
                    WalkthroughStep("Step 2: Roots Drink Water", "When we water the soil, little roots reach down for a drink.", "Plants drink through their roots, not their leaves!"),
                    WalkthroughStep("Step 3: Reach for the Sun", "Green leaves pop up into the sky to soak in warm sunlight.", "Place potted plants near a sunny window.")
                )
            ),
            WalkthroughLesson(
                "wt_tk_bindo", "Bahasa Indonesia", "Mengenal Kata Sopan", level, "kata ajaib tolong maaf terima kasih anak",
                listOf(
                    WalkthroughStep("Langkah 1: Tolong", "Saat butuh bantuan membawa mainan atau buku, katakan 'Tolong, ya!'", "Ucapkan dengan senyum yang ramah."),
                    WalkthroughStep("Langkah 2: Terima Kasih", "Setelah dibantu teman atau orang tua, selalu balas dengan 'Terima kasih!'", "Semua orang senang saat dihargai."),
                    WalkthroughStep("Langkah 3: Maaf", "Jika berbuat salah tanpa sengaja, segera katakan 'Maaf' dan perbaiki bersama.", "Berani meminta maaf itu sikap hebat!")
                )
            ),
            WalkthroughLesson(
                "wt_tk_pnc", "Pancasila", "Mengenal 5 Simbol Garuda", level, "mengenal simbol pancasila untuk anak tk",
                listOf(
                    WalkthroughStep("Langkah 1: Bintang & Rantai", "Bintang (Sila 1) mengajak kita bersyukur kepada Tuhan; Rantai (Sila 2) mengajak kita menyayangi teman.", "Berdoalah sebelum belajar."),
                    WalkthroughStep("Langkah 2: Pohon Beringin & Banteng", "Pohon Beringin (Sila 3) berarti rukun bersatu; Kepala Banteng (Sila 4) berarti berdiskusi bersama.", "Main bersama tanpa bertengkar!"),
                    WalkthroughStep("Langkah 3: Padi & Kapas", "Padi dan Kapas (Sila 5) mengajak kita berbagi adil kepada sesama.", "Berbagi mainan adalah contoh baik.")
                )
            )
        )
        EducationLevel.SD -> listOf(
            WalkthroughLesson(
                "wt_sd_bio", "Biology", "Photosynthesis & Food Chains", level, "photosynthesis food chain elementary biology",
                listOf(
                    WalkthroughStep("Step 1: Sun Power", "Leaves act like solar panels using green chlorophyll to trap sunlight.", "No sunlight = plants cannot cook food!"),
                    WalkthroughStep("Step 2: Ingredients", "Roots bring water (H2O) and leaf pores breathe in carbon dioxide (CO2).", "Plants release fresh oxygen for us to breathe!"),
                    WalkthroughStep("Step 3: Food Chain Energy", "Producers (plants) feed herbivores, which feed carnivores in nature.", "Energy starts from the Sun.")
                )
            ),
            WalkthroughLesson(
                "wt_sd_phy", "Physics", "Exploring Forces & Magnets", level, "forces gravity magnets kids physics",
                listOf(
                    WalkthroughStep("Step 1: Push, Pull & Gravity", "A force changes how things move or stop. Gravity pulls everything toward Earth.", "Drop an eraser vs. feather safely to compare!"),
                    WalkthroughStep("Step 2: Magnetic Poles", "Every magnet has a North (N) and South (S) pole.", "Opposite poles N-S attract; matching N-N push apart!"),
                    WalkthroughStep("Step 3: Friction", "Rough surfaces create friction that slows sliding objects down.", "Try sliding a coin on wood vs. carpet.")
                )
            ),
            WalkthroughLesson(
                "wt_sd_comp", "Computing", "Thinking in Algorithms", level, "algorithms computer science for kids",
                listOf(
                    WalkthroughStep("Step 1: Break Tasks into Steps", "Computers do not guess—they follow exact ordered instructions called an algorithm.", "Write 4 steps to make a peanut butter sandwich!"),
                    WalkthroughStep("Step 2: Spot & Fix Bugs", "If a step is out of order, it creates a 'bug'. Debugging means fixing the steps.", "Check every step from start to finish."),
                    WalkthroughStep("Step 3: Stay Safe Online", "Keep passwords secret and never share real names or locations with strangers.", "Strong passwords mix words and numbers.")
                )
            ),
            WalkthroughLesson(
                "wt_sd_bindo", "Bahasa Indonesia", "Menemukan Ide Pokok Paragraf", level, "cara menentukan ide pokok paragraf sd",
                listOf(
                    WalkthroughStep("Langkah 1: Baca Seluruh Paragraf", "Baca pelan-pelan dari awal hingga akhir untuk memahami topik yang diceritakan.", "Cari kata yang sering diulang."),
                    WalkthroughStep("Langkah 2: Cari Kalimat Utama", "Kalimat utama biasanya berada di awal atau akhir paragraf dan bersifat paling umum.", "Kalimat lain berfungsi sebagai penjelas."),
                    WalkthroughStep("Langkah 3: Ringkas Intinya", "Tulis inti kalimat utama dengan bahasa sederhana sebagai ide pokok!", "Latih dengan 1 paragraf dari buku ceritamu.")
                )
            ),
            WalkthroughLesson(
                "wt_sd_ips", "IPS", "Keragaman & Ekonomi Sekitar", level, "keragaman budaya indonesia dan kegiatan ekonomi sd",
                listOf(
                    WalkthroughStep("Langkah 1: Kenali Keragaman Daerah", "Indonesia kaya rumah adat, tarian, pakaian adat, dan bahasa daerah.", "Semua saling melengkapi dalam Bhinneka Tunggal Ika."),
                    WalkthroughStep("Langkah 2: Produksi, Distribusi, Konsumsi", "Produsen membuat barang, distributor menyalurkan, konsumen menggunakan.", "Contoh: petani -> pedagang -> keluargamu!"),
                    WalkthroughStep("Langkah 3: Jaga Sumber Daya Alam", "Hemat air, listrik, dan tanam pohon agar alam tetap lestari.", "Mulai dari kebiasaan kecil di rumah.")
                )
            ),
            WalkthroughLesson(
                "wt_sd_pnc", "Pancasila", "Musyawarah & Gotong Royong", level, "pengamalan pancasila musyawarah gotong royong sd",
                listOf(
                    WalkthroughStep("Langkah 1: Dengarkan Semua Pendapat", "Saat musyawarah kelas, semua teman berhak memberi usul dengan sopan.", "Jangan memotong pembicaraan teman."),
                    WalkthroughStep("Langkah 2: Terima Hasil Bersama", "Setelah keputusan disepakati, jalankan bersama dengan tanggung jawab.", "Ini wujud nyata Sila ke-4 Pancasila."),
                    WalkthroughStep("Langkah 3: Aksi Gotong Royong", "Kerja bakti membersihkan kelas membuat suasana belajar nyaman dan rukun.", "Bersatu kita teguh!")
                )
            )
        )
        EducationLevel.SMP -> listOf(
            WalkthroughLesson(
                "wt_smp_bio", "Biology", "Inside Plant & Animal Cells", level, "plant vs animal cell structure middle school biology",
                listOf(
                    WalkthroughStep("Step 1: Cell Membrane & Cytoplasm", "Both plant and animal cells have a cell membrane controlling entry/exit and cytoplasm holding organelles.", "Think of the membrane as security gatekeepers."),
                    WalkthroughStep("Step 2: Mitochondria & Nucleus", "The nucleus holds DNA instructions while mitochondria release ATP energy.", "Mitochondria = cellular power station!"),
                    WalkthroughStep("Step 3: Plant Extras", "Plant cells add a rigid cell wall and green chloroplasts for photosynthesis.", "Animal cells never have chloroplasts or cell walls.")
                )
            ),
            WalkthroughLesson(
                "wt_smp_phy", "Physics", "Speed, Velocity & Acceleration", level, "speed velocity acceleration middle school physics",
                listOf(
                    WalkthroughStep("Step 1: Distance vs. Displacement", "Distance is total path traveled; displacement measures straight-line change from start to finish.", "Walking a circle back to start gives 0 displacement!"),
                    WalkthroughStep("Step 2: Calculate Speed (v = d / t)", "Divide total distance by time taken. Always check units like m/s or km/h.", "100 m in 20 s -> 5 m/s."),
                    WalkthroughStep("Step 3: Acceleration (a = Δv / t)", "Acceleration happens whenever speed increases, decreases, or direction turns.", "Negative acceleration is called deceleration.")
                )
            ),
            WalkthroughLesson(
                "wt_smp_comp", "Computing", "Binary Numbers & Logic", level, "binary numbers conversion middle school computer science",
                listOf(
                    WalkthroughStep("Step 1: Powers of Two", "Each binary digit (bit) represents a power of 2 from right to left: 1, 2, 4, 8, 16...", "Start from 1 on the right and double moving left!"),
                    WalkthroughStep("Step 2: Add the '1' Columns", "In binary 1101, columns are 8 + 4 + 0 + 1 = 13 in decimal.", "Ignore columns that have a 0."),
                    WalkthroughStep("Step 3: Logic Gates", "AND needs both inputs true; OR needs at least one input true.", "Processors combine millions of tiny logic gates.")
                )
            ),
            WalkthroughLesson(
                "wt_smp_bindo", "Bahasa Indonesia", "Struktur Teks Eksplanasi", level, "struktur teks eksplanasi smp bahasa indonesia",
                listOf(
                    WalkthroughStep("Langkah 1: Identifikasi Fenomena", "Paragraf pembuka mengenalkan peristiwa alam atau sosial yang akan dijelaskan.", "Contoh: pengertian terjadinya hujan atau pelangi."),
                    WalkthroughStep("Langkah 2: Rangkaian Kejadian (Sebab-Akibat)", "Jelaskan tahapan proses secara kronologis dan gunakan konjungsi kausalitas ('karena', 'sehingga').", "Susun langkah berurutan dari awal hingga akhir."),
                    WalkthroughStep("Langkah 3: Ulasan / Penutup", "Tutup teks dengan kesimpulan atau tanggapan ringkas tentang fenomena tersebut.", "Periksa kata baku dan ejaan.")
                )
            ),
            WalkthroughLesson(
                "wt_smp_ips", "IPS", "Permintaan, Penawaran & ASEAN", level, "permintaan penawaran harga pasar dan asean ips smp",
                listOf(
                    WalkthroughStep("Langkah 1: Hukum Permintaan & Penawaran", "Konsumen membeli lebih banyak saat harga turun; produsen menawarkan lebih banyak saat harga naik.", "Titik temu keduanya disebut harga keseimbangan."),
                    WalkthroughStep("Langkah 2: Kerja Sama ASEAN", "Indonesia dan negara tetangga ASEAN bekerja sama di bidang ekonomi, pendidikan, dan keamanan.", "Kenali bendera dan ibu kota negara ASEAN!"),
                    WalkthroughStep("Langkah 3: Dampak Globalisasi", "Perdagangan antarnegara membuka peluang produk lokal sekaligus tantangan daya saing.", "Terus tingkatkan kreativitas dan ilmu!")
                )
            ),
            WalkthroughLesson(
                "wt_smp_pnc", "Pancasila", "Hierarki UUD 1945 & Norma", level, "kedudukan pancasila dan uud 1945 smp",
                listOf(
                    WalkthroughStep("Langkah 1: Pancasila sebagai Sumber Segala Hukum", "Seluruh undang-undang di Indonesia tidak boleh bertentangan dengan nilai Pancasila.", "Pancasila adalah dasar filosofis negara."),
                    WalkthroughStep("Langkah 2: Memahami Norma di Sekitar Kita", "Ada 4 norma: agama, kesusilaan, kesopanan, dan hukum.", "Norma hukum memiliki sanksi tegas dari negara."),
                    WalkthroughStep("Langkah 3: Taat Aturan di Sekolah", "Disiplin menaati tata tertib sekolah melatih karakter warga negara yang bertanggung jawab.", "Mulai dari tepat waktu dan jujur.")
                )
            )
        )
        EducationLevel.SMA -> listOf(
            WalkthroughLesson(
                "wt_sma_bio", "Biology", "Protein Synthesis: DNA to Protein", level, "transcription translation protein synthesis biology",
                listOf(
                    WalkthroughStep("Step 1: Transcription in the Nucleus", "RNA polymerase unzips DNA and builds a matching mRNA copy (A→U, T→A, C↔G).", "Remember: RNA uses Uracil (U) instead of Thymine (T)!"),
                    WalkthroughStep("Step 2: mRNA Moves to Ribosome", "mRNA exits the nuclear pore and docks at a ribosome in the cytoplasm.", "Groups of 3 mRNA bases form a codon."),
                    WalkthroughStep("Step 3: Translation with tRNA", "tRNA anticodons match codons to link amino acids into a folded protein chain.", "Every cell uses this universal genetic code.")
                )
            ),
            WalkthroughLesson(
                "wt_sma_phy", "Physics", "Conservation of Energy & Momentum", level, "work energy theorem conservation momentum physics",
                listOf(
                    WalkthroughStep("Step 1: Potential vs. Kinetic Energy", "Ep = m·g·h measures height energy; Ek = 1/2·m·v² measures motion energy.", "As a roller coaster drops, Ep converts smoothly into Ek!"),
                    WalkthroughStep("Step 2: Work-Energy Theorem", "Net work W = F·d·cosθ changes an object's kinetic energy.", "Zero friction means mechanical energy stays constant."),
                    WalkthroughStep("Step 3: Collisions & Momentum", "Always set p_initial = p_final along each axis when external forces are absent.", "Watch signs (+/-) for opposite directions!")
                )
            ),
            WalkthroughLesson(
                "wt_sma_comp", "Computing", "Algorithms, Big-O & Databases", level, "big o notation binary search stacks databases",
                listOf(
                    WalkthroughStep("Step 1: Compare O(n) vs. O(log n)", "Linear search checks items one-by-one; Binary search halves sorted data each step.", "For 1,000,000 sorted items, binary search needs ≤ 20 steps!"),
                    WalkthroughStep("Step 2: Stacks vs. Queues", "Use a Stack (LIFO) for undo history/recursion and a Queue (FIFO) for print jobs/BFS.", "Pick the data structure that fits access order."),
                    WalkthroughStep("Step 3: Relational Queries", "Use primary keys to uniquely identify records and SQL SELECT/WHERE to retrieve subsets.", "Index columns frequently used in WHERE filters.")
                )
            ),
            WalkthroughLesson(
                "wt_sma_bindo", "Bahasa Indonesia", "Menulis Teks Argumentasi & Karya Ilmiah", level, "menulis teks argumentasi dan karya ilmiah sma",
                listOf(
                    WalkthroughStep("Langkah 1: Rumuskan Tesis yang Tajam", "Tentukan posisi argumen secara jelas dalam satu kalimat utama yang spesifik.", "Hindari pernyataan terlalu umum atau rancu."),
                    WalkthroughStep("Langkah 2: Dukung dengan Fakta & Data", "Sertakan data riset, kutipan ahli, atau contoh nyata agar argumen kredibel.", "Bedakan fakta objektif dan opini pribadi."),
                    WalkthroughStep("Langkah 3: Sitasi & Daftar Pustaka", "Cantumkan sumber secara konsisten untuk menjaga etika akademik dan menghindari plagiarisme.", "Rapikan kohesi antarkalimat dengan konjungsi tepat.")
                )
            ),
            WalkthroughLesson(
                "wt_sma_ips", "IPS", "Inflasi, Kebijakan Moneter & Sosiologi", level, "inflasi kebijakan moneter dan mobilitas sosial sma",
                listOf(
                    WalkthroughStep("Langkah 1: Memahami Penyebab Inflasi", "Inflasi dapat dipicu tingginya permintaan (demand-pull) atau naiknya biaya produksi (cost-push).", "Pantau indeks harga konsumen (IHK)."),
                    WalkthroughStep("Langkah 2: Peran Bank Sentral & Fiskal", "Bank sentral mengatur suku bunga & uang beredar; pemerintah mengelola pajak dan belanja negara.", "Keseimbangan keduanya menjaga stabilitas ekonomi."),
                    WalkthroughStep("Langkah 3: Dinamika Mobilitas Sosial", "Pendidikan dan inovasi membuka saluran mobilitas sosial vertikal yang positif.", "Analisis faktor pendorong dan penghambatnya.")
                )
            ),
            WalkthroughLesson(
                "wt_sma_pnc", "Pancasila", "Pancasila sebagai Ideologi Terbuka", level, "pancasila sebagai ideologi terbuka sma",
                listOf(
                    WalkthroughStep("Langkah 1: Dimensi Idealistis, Normatif, Realistis", "Ketiga dimensi ini membuat Pancasila berakar pada cita-cita luhur sekaligus relevan di kehidupan nyata.", "Pahami perbedaan nilai dasar, instrumental, dan praksis."),
                    WalkthroughStep("Langkah 2: Demokrasi Pancasila & HAM", "Kebebasan berpendapat harus disertai tanggung jawab moral dan penghormatan hak sesama.", "Hindari ujaran kebencian maupun sikap intoleran."),
                    WalkthroughStep("Langkah 3: Pelajar Pancasila di Era Digital", "Gunakan teknologi dan ilmu pengetahuan untuk membangun persatuan dan keadilan sosial.", "Jadilah warga digital yang kritis dan etis.")
                )
            )
        )
    }
}
