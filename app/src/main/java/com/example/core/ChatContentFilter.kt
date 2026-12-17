package com.example.core

import java.text.Normalizer

/**
 * Multi-language instant moderation filter for BLOKYS Chat Group.
 * Covers harsh words, profanity, slurs, insults, and abusive phrases across:
 * - Bahasa Indonesia (+ Javanese, Sundanese, Betawi, Minang, Malay regional slang)
 * - English
 * - Other major languages (Spanish, Portuguese, French, German, Italian, Dutch, Polish,
 *   Turkish, Tagalog/Filipino, Vietnamese, Hindi/Urdu, Arabic, Russian, Japanese, Korean,
 *   Chinese, Thai) in both native scripts and ASCII/Latin transliterations.
 *
 * Handles diacritics, leetspeak (@, 4, 3, 1, !, 0, $, 5, 7), masked spellings (f*ck, sh!t),
 * repeated letters (anjiiiing, fuuuuck), spaced evasions (f u c k, m i e r d a), and
 * common affixes while avoiding false positives on normal study words.
 */
object ChatContentFilter {

    private val exactBadWords: Set<String> = setOf(
        // English profanity, slurs, explicit & abusive terms
        "fuck", "fucker", "fucking", "fucked", "fuckoff", "motherfucker", "motherfucking", "mf",
        "shit", "shitty", "bullshit", "shithead", "bs",
        "bitch", "bitches", "bitching", "bitchy",
        "ass", "asshole", "dumbass", "jackass", "asshat", "badass", "arse", "arsehole",
        "bastard", "dick", "dickhead", "cock", "cocksucker", "pussy", "cunt",
        "whore", "slut", "slutty", "hoe", "skank",
        "fag", "faggot", "retard", "retarded", "nigger", "nigga", "chink", "spic", "kike", "tranny",
        "wtf", "stfu", "kys", "porn", "porno", "hentai", "nsfw",
        "sex", "sexy", "nude", "nudes", "boob", "boobs", "tits", "titties", "penis", "vagina", "dildo",
        "cum", "jizz", "wanker", "wank", "twat", "bollocks", "bugger", "tosser", "bellend",
        "damn", "dammit", "goddamn", "crap", "hell", "piss", "pissed", "prick", "douche", "douchebag",
        "idiot", "moron", "stupid", "dumb", "loser", "suck", "sucks", "jerk", "scumbag",

        // Bahasa Indonesia & regional (Jawa, Sunda, Betawi, Melayu) kata kasar & umpatan
        "anjing", "anjir", "anjay", "anjg", "ajg", "anj", "njir", "njing", "njay",
        "bgst", "bngst", "bangsat", "bangke", "babi", "babik", "monyet", "kunyuk", "kampret",
        "goblok", "goblog", "gblk", "tolol", "tlol", "bego", "bodoh", "bloon", "dungu",
        "kontol", "kntl", "kontl", "memek", "mmk", "memk", "jembut", "jmbt", "pepek", "itil",
        "ngentot", "entot", "ngentod", "ngewe", "ewe",
        "jancok", "jancuk", "dancok", "jncok", "jncuk", "cok", "coeg", "asu", "asw",
        "bajingan", "keparat", "brengsek", "sial", "sialan", "kurangajar", "biadab", "bedebah",
        "tai", "taik", "taek", "eek", "berak", "telek", "gateli", "picek", "kirik", "celeng",
        "pelacur", "lonte", "perek", "pecun", "jablay", "psk", "bokep", "pelakor",
        "pantek", "pantat", "pukimak", "kimak", "cibai", "chibai", "lancau", "lanjiao", "kanina",
        "bacot", "bacod", "bct", "setan", "iblis", "laknat", "jahanam", "haramjadah", "sundal", "sundala",
        "matamu", "ndasmu", "congor", "monyong", "gila", "sinting", "sarap", "koplak", "pecundang",
        "mampus", "modar", "sange", "sangean", "coli", "colmek", "mesum", "cabul", "toket", "tetek",
        "bencong", "banci", "bangsul", "bagong",

        // Spanish (after diacritic normalization)
        "puta", "puto", "putas", "putos", "putada", "pendejo", "pendeja", "pendejos", "pendejas",
        "cabron", "cabrona", "cabrones", "mierda", "mierdas",
        "chinga", "chingar", "chingado", "chingada", "chingatumadre", "verga", "vergas",
        "culero", "culera", "culo", "maricon", "marica", "gilipollas", "joder", "carajo", "pinche",
        "huevon", "huevona", "webon", "malparido", "malparida", "gonorrea",
        "perra", "zorra", "imbecil", "estupido", "estupida", "idiota", "capullo",
        "mamaguevo", "mamahuevo", "hijodeputa", "hijueputa", "hdp", "ctm",
        "conchatumadre", "conchetumare", "concha",

        // Portuguese
        "porra", "caralho", "foda", "fodase", "foder", "fodido", "fodida",
        "filhodaputa", "fdp", "arrombado", "arrombada", "babaca", "corno",
        "vagabunda", "vagabundo", "buceta", "boceta", "cuzao", "pqp", "vsf", "vaisefoder",
        "desgracado", "merda", "otario", "otaria",

        // French
        "merde", "putain", "salope", "salop", "connard", "connasse", "encule", "enculer",
        "nique", "niquetamere", "ntm", "batard", "petasse", "bordel", "couille", "couilles",
        "branleur", "bouffon", "ordure", "filsdepute", "tagueule", "foutre",

        // German (ß -> ss)
        "scheisse", "scheiss", "arschloch", "hurensohn", "fotze", "schlampe",
        "wichser", "wixer", "missgeburt", "verpiss", "fick", "ficken", "fickdich",
        "schweinehund", "vollidiot", "dummkopf", "drecksau",

        // Italian
        "cazzo", "cazzi", "stronzo", "stronza", "stronzi", "vaffanculo", "fanculo",
        "puttana", "troia", "coglione", "coglioni", "minchia", "bastardo", "figliodiputtana",

        // Dutch
        "klootzak", "kanker", "kut", "hoer", "tyfus", "flikker", "godverdomme",
        "lul", "tering", "eikel", "kankerlijer",

        // Polish
        "kurwa", "kurwo", "kurwy", "chuj", "chuja", "pierdol", "pierdole", "spierdalaj",
        "jebac", "skurwysyn", "pizda", "dupek", "dziwka", "kutas",

        // Turkish
        "orospu", "siktir", "sikim", "sikeyim", "amcik", "yarrak", "gotveren",
        "ananisikeyim", "pezevenk", "kahpe", "gerizekali", "salak", "aptal",

        // Tagalog / Filipino
        "putangina", "tangina", "gago", "gaga", "ulol", "tarantado", "tarantada",
        "bobo", "tanga", "bwisit", "kupal", "pokpok", "hinayupak", "pakshet", "pakyu",
        "punyeta", "kinangina",

        // Vietnamese (accent-stripped + abbreviations)
        "duma", "ditme", "vcl", "vkl", "dkm", "dmm", "buoi", "cho chet",

        // Hindi / Urdu (romanized)
        "madarchod", "bhenchod", "behenchod", "bhosdike", "bsdk",
        "chutiya", "chutiye", "gandu", "harami", "haramkhor", "kamina", "kamine",
        "randi", "lauda", "lawda", "lodu", "chinal",

        // Arabic (Franco-Arab / romanized)
        "kosomak", "kossomak", "sharmouta", "sharmota", "ibnelkalb", "ibnalkalb",
        "khara", "zamel", "manyak", "kahba", "qahba", "3ars",

        // Russian / Slavic (romanized)
        "blyat", "blyad", "cyka", "pizdec", "pizda", "nahui", "nahuy", "pohui",
        "ebat", "pidor", "pidoras", "mudak", "gandon", "shlyuha", "ublyudok", "dolboeb", "zalupa",

        // Japanese (romaji - exact only to avoid collisions like bakar/sunshine)
        "kuso", "kusottare", "baka", "bakayaro", "bakayarou", "chinko", "manko", "kutabare",

        // Korean (romanized)
        "shibal", "ssibal", "sibal", "gaesaekki", "byeongsin", "jiral", "michinnom", "dakchyeo",

        // Chinese (pinyin)
        "caonima", "cnm", "shabi", "tmd", "nima", "wangbadan", "qusi", "gundan", "hundan",
        "jianren", "biaozi", "pokgai"
    )

    private val exactAccentedBadWords: Set<String> = setOf(
        // Words whose diacritics distinguish them from safe words (e.g. Spanish cono=cone vs coño; English pic vs Turkish piç; Vietnamese)
        "coño", "piç", "göt", "đụ", "địt", "lồn", "cặc", "buồi", "đéo"
    )

    private val collapsedBadWords: Set<String> = exactBadWords.map { collapseRepeats(it) }.toSet()

    // Unambiguous severe stems (4+ chars, safe inside concatenated/suffixed tokens or live typing without colliding with study words)
    private val unambiguousSevereStems: List<String> = listOf(
        // English
        "fuck", "fuk", "shit", "bitch", "asshole", "dumbass", "jackass", "bullshit", "arsehole",
        "bastard", "dickhead", "cocksucker", "pussy", "cunt", "whore", "slut", "retard", "nigger", "nigga",
        "faggot", "motherfuck", "killyourself", "idiot", "moron", "scumbag", "douchebag",

        // Bahasa Indonesia & regional
        "anjing", "anjir", "anjay", "bangsat", "bangke", "goblok", "goblog",
        "tolol", "bodoh", "dungu", "bloon", "brengsek", "keparat", "kampret",
        "kontol", "memek", "ngentot", "ngentod", "ngewe", "jancok", "jancuk", "dancok",
        "bajingan", "bacot", "bacod", "sialan", "pukimak", "kimak", "pantek", "lonte", "pelacur", "bokep",
        "biadab", "bedebah", "haramjadah", "gateli", "jahanam", "pecundang",

        // Spanish & Portuguese (carefully excludes "puta"/"puto"/"tanga"/"cono" which collide with reputation/tangan/cone)
        "pendejo", "pendeja", "cabron", "mierda", "chinga", "verga", "culero", "maricon",
        "gilipollas", "joder", "malparido", "hijodeputa", "hijueputa", "conchatumadre", "conchetumare",
        "caralho", "fodase", "filhodaputa", "arrombado", "arrombada", "buceta", "vaisefoder", "desgracado",

        // French, German, Italian, Dutch, Polish, Turkish
        "putain", "salope", "connard", "connasse", "niquetamere", "filsdepute", "tagueule",
        "scheisse", "arschloch", "hurensohn", "fotze", "schlampe", "wichser", "missgeburt", "ficken", "fickdich",
        "cazzo", "stronzo", "stronza", "vaffanculo", "puttana", "coglione", "figliodiputtana",
        "klootzak", "kanker", "godverdomme", "kankerlijer",
        "kurwa", "pierdol", "spierdalaj", "skurwysyn",
        "orospu", "siktir", "amcik", "yarrak", "gotveren", "ananisikeyim", "pezevenk", "gerizekali",

        // Tagalog, Vietnamese, Hindi, Arabic, Russian, Japanese, Korean, Chinese (romanized)
        "putangina", "tangina", "tarantado", "punyeta", "kinangina",
        "madarchod", "bhenchod", "behenchod", "bhosdike", "chutiya", "gandu", "haramkhor",
        "kosomak", "kossomak", "sharmouta", "ibnelkalb", "ibnalkalb",
        "blyat", "blyad", "pizdec", "pizda", "nahui", "pidoras", "ublyudok", "dolboeb", "zalupa",
        "bakayaro", "kusottare", "chinko", "manko",
        "shibal", "ssibal", "gaesaekki", "byeongsin",
        "caonima", "shabi", "wangbadan"
    )

    // Non-Latin native scripts & unambiguous accented terms (checked case-insensitively across whole text)
    private val nonLatinAndAccentedSevereTerms: List<String> = listOf(
        // Accented Latin distinguished from ASCII
        "coño", "đụ", "địt", "lồn", "cặc", "buồi", "đéo", "chó chết", "mẹ mày",
        // Russian / Cyrillic
        "блядь", "блять", "бля", "сука", "пиздец", "пизда", "нахуй", "похуй", "хуйня", "хуй",
        "ебать", "ёбаный", "пидорас", "пидор", "мудак", "гандон", "шлюха", "ублюдок", "долбоёб", "залупа",
        // Arabic
        "كسمك", "كس امك", "شرموطة", "شرموط", "ابن الكلب", "يا كلب", "عرص", "منيك", "متناك", "قحبة", "زامل",
        // Hindi Devanagari
        "मादरचोद", "भेनचोद", "भोसड़ीके", "चूतिया", "गांडू", "हरामी", "कमीना", "रंडी",
        // Japanese Kana / Kanji
        "くそ", "クソ", "ばか", "バカ", "馬鹿", "あほ", "アホ", "阿呆", "死ね", "しね", "シネ",
        "ちんこ", "チンコ", "ちんぽ", "まんこ", "マンコ", "きもい", "キモい", "ぶす", "ブス",
        "くず", "クズ", "きちがい", "キチガイ", "くたばれ", "ふざけるな", "ざけんな",
        // Korean Hangul
        "씨발", "시발", "씨바", "시바", "ㅅㅂ", "ㅆㅂ", "개새끼", "새끼", "병신", "ㅄ", "ㅂㅅ",
        "지랄", "ㅈㄹ", "미친놈", "미친년", "닥쳐", "썅", "느금마", "호로자식", "창녀",
        // Chinese CJK
        "操你妈", "操你", "草泥马", "傻逼", "煞笔", "沙比", "他妈的", "尼玛", "王八蛋",
        "去死", "妈蛋", "滚蛋", "混蛋", "杂种", "贱人", "婊子", "狗娘养的", "扑街", "冚家铲",
        "屌你", "叼你", "我操", "卧槽", "妈逼",
        // Thai
        "เหี้ย", "ไอ้เหี้ย", "สัส", "เย็ด", "ควย", "แตด", "อีดอก", "ดอกทอง", "ระยำ", "สถุล"
    )

    private val nonLatinRegexes: List<Regex> = nonLatinAndAccentedSevereTerms.map { term ->
        Regex(Regex.escape(term), RegexOption.IGNORE_CASE)
    }

    private val maskedRegexes: List<Regex> = listOf(
        Regex("\\bf[*_.\\-x]+u?[*_.\\-]*c[*_.\\-]*k\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bf[*_.\\-]*u[*_.\\-]*[*c]?[*_.\\-]*k\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bs[*_.\\-]*h[*_.\\-!1i]+t\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bb[*_.\\-!1i]+t[*_.\\-]*c[*_.\\-]*h\\w*", RegexOption.IGNORE_CASE),
        Regex("\\ba[*_.\\-]*[*s$5]{2,}\\b", RegexOption.IGNORE_CASE),
        Regex("\\ba[*_.\\-]*n[*_.\\-]*j[*_.\\-!1i]+n[*_.\\-]*g\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bg[*_.\\-0o]+b[*_.\\-]*l[*_.\\-0o]+[kq]\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bk[*_.\\-0o]+n[*_.\\-]*t[*_.\\-0o]+l\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bm[*_.\\-3e]+m[*_.\\-3e]+k\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bb[*_.\\-4@a]+n[*_.\\-]*g[*_.\\-]*s[*_.\\-4@a]+t\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bp[*_.\\-]*u[*_.\\-]*t[*_.\\-4@a]+\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bp[*_.\\-3e]+n[*_.\\-]*d[*_.\\-3e]+j[*_.\\-0o]+\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bm[*_.\\-!1i]+e[*_.\\-]*r[*_.\\-]*d[*_.\\-4@a]+\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bk[*_.\\-]*u[*_.\\-]*r[*_.\\-]*w[*_.\\-4@a]+\\w*", RegexOption.IGNORE_CASE)
    )

    private val spacedSevereRegexes: List<Regex> = listOf(
        Regex("\\bf[\\s.*_\\-]+u[\\s.*_\\-]+c[\\s.*_\\-]+k\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bs[\\s.*_\\-]+h[\\s.*_\\-!1i]+t\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bb[\\s.*_\\-!1i]+t[\\s.*_\\-]+c[\\s.*_\\-]+h\\w*", RegexOption.IGNORE_CASE),
        Regex("\\ba[\\s.*_\\-]+n[\\s.*_\\-]+j[\\s.*_\\-!1i]+n[\\s.*_\\-]+g\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bg[\\s.*_\\-0o]+b[\\s.*_\\-]+l[\\s.*_\\-0o]+[kq]\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bk[\\s.*_\\-0o]+n[\\s.*_\\-]+t[\\s.*_\\-0o]+l\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bm[\\s.*_\\-3e]+m[\\s.*_\\-3e]+k\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bt[\\s.*_\\-0o]+l[\\s.*_\\-0o]+l\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bb[\\s.*_\\-4@a]+n[\\s.*_\\-]+g[\\s.*_\\-]+s[\\s.*_\\-4@a]+t\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bm[\\s.*_\\-!1i]+e[\\s.*_\\-]+r[\\s.*_\\-]+d[\\s.*_\\-4@a]+\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bp[\\s.*_\\-3e]+n[\\s.*_\\-]+d[\\s.*_\\-3e]+j[\\s.*_\\-0o]+\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bc[\\s.*_\\-4@a]+b[\\s.*_\\-]+r[\\s.*_\\-0o]+n\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bp[\\s.*_\\-]+u[\\s.*_\\-]+t[\\s.*_\\-4@a]+i[\\s.*_\\-]+n\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bs[\\s.*_\\-]+c[\\s.*_\\-]+h[\\s.*_\\-3e]+i[\\s.*_\\-5$]+s[\\s.*_\\-5$]+[\\s.*_\\-3e]*\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bk[\\s.*_\\-]+u[\\s.*_\\-]+r[\\s.*_\\-]+w[\\s.*_\\-4@a]+\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bb[\\s.*_\\-]+l[\\s.*_\\-]+y[\\s.*_\\-4@a]+t\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bc[\\s.*_\\-]+y[\\s.*_\\-]+k[\\s.*_\\-4@a]+\\w*", RegexOption.IGNORE_CASE),
        Regex("\\bp[\\s.*_\\-]+u[\\s.*_\\-]+t[\\s.*_\\-4@a]+\\b", RegexOption.IGNORE_CASE)
    )

    private val badPhrases: List<String> = listOf(
        // English
        "kill yourself",
        "go die",
        "shut the fuck up",
        "shut up",
        "son of a bitch",
        "fuck you",
        // Bahasa Indonesia
        "anak haram",
        "dasar anjing",
        "dasar goblok",
        "dasar tolol",
        "kurang ajar",
        "bunuh diri",
        // Multi-language toxic phrases
        "hijo de puta",
        "hija de puta",
        "concha tu madre",
        "vete a la mierda",
        "filho da puta",
        "vai se foder",
        "fils de pute",
        "ta gueule",
        "nique ta mere",
        "va te faire foutre",
        "halt die fresse",
        "fick dich",
        "pezzo di merda",
        "figlio di puttana",
        "krijg de tering",
        "cyka blyat",
        "suka blyat",
        "idi nahui",
        "putang ina",
        "tang ina",
        "hayop ka",
        "du ma",
        "dit me",
        "cho chet"
    )

    private val badPhraseRegexes: List<Regex> = badPhrases.map { phrase ->
        Regex("\\b" + phrase.split(" ").joinToString("\\s+") { Regex.escape(it) } + "\\b", RegexOption.IGNORE_CASE)
    }

    private val tokenSplitRegex = Regex("[\\s,.;:?\"'()\\[\\]{}/\\\\¿¡、。！？，；：「」『』]+")
    private val edgePunctuationRegex = Regex("^[^\\p{L}\\p{N}@!$*]+|[^\\p{L}\\p{N}@!$*]+$")
    private val combiningMarksRegex = Regex("\\p{M}+")

    private val affixes = listOf(
        "kannya", "inya", "nya", "lah", "kah", "mu", "ku", "an",
        "ing", "ers", "er", "ed", "es", "s", "y"
    )

    fun containsInappropriateLanguage(text: String): Boolean {
        val raw = text.trim().lowercase()
        if (raw.isEmpty()) return false

        // 0. Check non-Latin script & accented-only profanity (works even without spaces in CJK/Japanese/Thai)
        if (nonLatinRegexes.any { it.containsMatchIn(raw) }) {
            return true
        }
        val rawNoSpaces = raw.replace(Regex("\\s+"), "")
        if (nonLatinAndAccentedSevereTerms.any { term ->
                val compact = term.replace(" ", "")
                compact.length >= 2 && compact in rawNoSpaces
            }
        ) {
            return true
        }

        val normalized = normalizeLatinDiacritics(raw)

        // 1. Check masked profanity regexes (e.g. f*ck, sh!t, a$$, anj*ng, p*ta)
        if (maskedRegexes.any { it.containsMatchIn(raw) || it.containsMatchIn(normalized) }) {
            return true
        }

        // 2. Check multi-word harmful phrases
        val spaced = normalized.replace(tokenSplitRegex, " ").trim()
        val decodedSpaced = decodeLeetspeak(spaced)
        if (badPhraseRegexes.any { it.containsMatchIn(spaced) || it.containsMatchIn(decodedSpaced) }) {
            return true
        }

        // 3. Token-by-token check (handles accented forms, leetspeak, repeated letters, and common affixes)
        val rawTokens = raw.split(tokenSplitRegex).filter { it.isNotBlank() }
        for (rawTok in rawTokens) {
            if (isTokenInappropriate(rawTok)) return true
        }

        // 4. Catch spaced-out or symbol-split severe profanity (e.g., "f u c k", "m i e r d a", "c a b r ó n")
        val squashedWhole = collapseRepeats(
            decodeLeetspeak(normalized.replace(Regex("[^a-z0-9@!$]+"), ""))
        )
        if (unambiguousSevereStems.any { collapseRepeats(it) in squashedWhole }) {
            return true
        }

        return false
    }

    /**
     * Used during live typing in Chat Group.
     * - Immediately deletes non-Latin, accented, and unambiguous severe bad words across Indonesian,
     *   English, and other languages as soon as typed or pasted.
     * - Immediately deletes multi-word bad phrases and spaced-out profanity (e.g. "f u c k", "m i e r d a").
     * - Immediately deletes boundary-sensitive bad words (e.g. "ass ", "puta ", "baka ") once a word separator follows.
     * Returns Pair(cleanedText, didDeleteSomething).
     */
    fun sanitizeLiveInput(input: String): Pair<String, Boolean> {
        if (input.isEmpty()) return input to false

        var working = input
        var removedAny = false

        // 0. Strip non-Latin & accented-distinct profanity immediately (works without spaces too)
        for (regex in nonLatinRegexes) {
            if (regex.containsMatchIn(working)) {
                working = regex.replace(working, "")
                removedAny = true
            }
        }

        // 1. Strip explicit multi-word bad phrases & spaced-out profanity (accent-insensitive, preserving clean text)
        for (regex in badPhraseRegexes) {
            val (next, changed) = stripRegexAccentInsensitive(working, regex)
            if (changed) {
                working = next
                removedAny = true
            }
        }
        for (regex in spacedSevereRegexes) {
            val (next, changed) = stripRegexAccentInsensitive(working, regex)
            if (changed) {
                working = next
                removedAny = true
            }
        }

        val endsWithSeparator = working.lastOrNull()?.let {
            it.isWhitespace() || it in ",.;:!?\"')]¿¡、。！？，；"
        } ?: false
        val parts = Regex("(\\S+|\\s+)").findAll(working).map { it.value }.toList()
        if (parts.isEmpty()) {
            return if (removedAny) "" to true else input to false
        }

        val lastWordIndex = parts.indexOfLast { it.isNotBlank() }
        val out = StringBuilder(working.length)

        parts.forEachIndexed { idx, part ->
            if (part.isBlank()) {
                out.append(part)
            } else {
                val isCompletedWord = idx < lastWordIndex || endsWithSeparator
                val isSevereImmediate = containsSevereStemOrMasked(part)
                val shouldDelete = isSevereImmediate || (isCompletedWord && containsInappropriateLanguage(part))
                if (shouldDelete) {
                    removedAny = true
                } else {
                    out.append(part)
                }
            }
        }

        if (!removedAny) return input to false
        val cleaned = out.toString().replace(Regex(" {2,}"), " ").trimStart()
        return cleaned to true
    }

    private fun containsSevereStemOrMasked(token: String): Boolean {
        val lower = token.lowercase().trim()
        if (nonLatinRegexes.any { it.containsMatchIn(lower) }) return true
        val norm = normalizeLatinDiacritics(lower)
        if (maskedRegexes.any { it.containsMatchIn(lower) || it.containsMatchIn(norm) }) return true
        val cleanedAlpha = collapseRepeats(decodeLeetspeak(norm.replace(Regex("[^a-z0-9@!$]+"), "")))
        return unambiguousSevereStems.any { collapseRepeats(it) in cleanedAlpha }
    }

    private fun isTokenInappropriate(rawToken: String): Boolean {
        val trimmed = rawToken.replace(edgePunctuationRegex, "")
        if (trimmed.isEmpty()) return false

        if (trimmed in exactAccentedBadWords) return true

        val normalized = normalizeLatinDiacritics(trimmed)
        val decoded = decodeLeetspeak(normalized).replace(Regex("[^a-z0-9]"), "")
        if (decoded.isEmpty()) return false

        val collapsed = collapseRepeats(decoded)

        if (normalized in exactBadWords || decoded in exactBadWords || collapsed in collapsedBadWords) {
            return true
        }
        if (unambiguousSevereStems.any { it in decoded || collapseRepeats(it) in collapsed }) {
            return true
        }

        // Check after stripping common Indonesian/English suffixes (e.g., anjingnya, gobloknya, fucked)
        for (suffix in affixes) {
            if (decoded.length > suffix.length + 2 && decoded.endsWith(suffix)) {
                val stem = decoded.dropLast(suffix.length)
                val collapsedStem = collapseRepeats(stem)
                if (stem in exactBadWords || collapsedStem in collapsedBadWords) {
                    return true
                }
            }
        }
        return false
    }

    private fun stripRegexAccentInsensitive(text: String, regex: Regex): Pair<String, Boolean> {
        if (text.isEmpty()) return text to false
        val normBuilder = StringBuilder(text.length)
        val origStart = ArrayList<Int>(text.length)
        val origEnd = ArrayList<Int>(text.length)

        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            val slice = text.substring(i, i + charCount)
            val normSlice = normalizeLatinDiacritics(slice.lowercase())
            if (normSlice.isEmpty()) {
                if (origEnd.isNotEmpty()) {
                    origEnd[origEnd.lastIndex] = i + charCount
                }
            } else {
                for (ch in normSlice) {
                    normBuilder.append(ch)
                    origStart.add(i)
                    origEnd.add(i + charCount)
                }
            }
            i += charCount
        }

        val normText = normBuilder.toString()
        val matches = regex.findAll(normText).filter { !it.range.isEmpty() }.toList()
        if (matches.isEmpty()) return text to false

        val out = StringBuilder(text.length)
        var cursor = 0
        for (m in matches) {
            val startOrig = origStart[m.range.first]
            val endOrig = origEnd[m.range.last]
            if (startOrig >= cursor) {
                out.append(text, cursor, startOrig)
                cursor = endOrig
            }
        }
        if (cursor < text.length) {
            out.append(text, cursor, text.length)
        }
        return out.toString() to true
    }

    private fun normalizeLatinDiacritics(text: String): String {
        val replaced = text
            .replace("ß", "ss")
            .replace("đ", "d")
            .replace("ð", "d")
            .replace("ø", "o")
            .replace("ł", "l")
            .replace("æ", "ae")
            .replace("œ", "oe")
        val decomposed = Normalizer.normalize(replaced, Normalizer.Form.NFD)
        return combiningMarksRegex.replace(decomposed, "")
    }

    private fun decodeLeetspeak(word: String): String {
        val sb = StringBuilder(word.length)
        for (ch in word) {
            sb.append(
                when (ch) {
                    '4', '@' -> 'a'
                    '3' -> 'e'
                    '1', '!' -> 'i'
                    '0' -> 'o'
                    '5', '$' -> 's'
                    '7' -> 't'
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    private fun collapseRepeats(word: String): String {
        if (word.length <= 1) return word
        val sb = StringBuilder(word.length)
        var prev = '\u0000'
        for (ch in word) {
            if (ch != prev) {
                sb.append(ch)
                prev = ch
            }
        }
        return sb.toString()
    }
}

