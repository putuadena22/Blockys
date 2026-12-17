package com.example

import com.example.core.ChatContentFilter
import com.example.data.model.EducationLevel
import com.example.data.model.LANGUAGE_PRESETS
import com.example.data.model.QuestCatalog
import com.example.data.model.ShopCatalog
import com.example.data.model.normalizeSupportedLanguage
import com.example.ui.theme.blokysCopyFor
import com.example.ui.theme.isIndonesianLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatContentFilterAndLanguageTest {

    @Test
    fun languageChoicesAreOnlyEnglishAndBahasaIndonesia() {
        assertEquals(listOf("English", "Bahasa Indonesia"), LANGUAGE_PRESETS)
        assertEquals("English", normalizeSupportedLanguage("English"))
        assertEquals("Bahasa Indonesia", normalizeSupportedLanguage("Bahasa Indonesia"))
        assertEquals("Bahasa Indonesia", normalizeSupportedLanguage("indonesia"))
        assertEquals("English", normalizeSupportedLanguage("Japanese"))
        assertEquals("English", normalizeSupportedLanguage(null))
        assertTrue(isIndonesianLanguage("Bahasa Indonesia"))
        assertFalse(isIndonesianLanguage("English"))
        assertFalse(isIndonesianLanguage("French"))
    }

    @Test
    fun switchesFullAppCopyAndCatalogsBetweenEnglishAndBahasaIndonesia() {
        val en = blokysCopyFor("English")
        val id = blokysCopyFor("Bahasa Indonesia")
        val fallback = blokysCopyFor("Spanish")

        assertFalse(en.isIndonesian)
        assertTrue(id.isIndonesian)
        assertFalse(fallback.isIndonesian)
        assertEquals(en.questsTitle, fallback.questsTitle)

        assertEquals("QUESTS", en.questsTitle)
        assertEquals("MISI", id.questsTitle)
        assertEquals("QUIZZ", en.quizzTitle)
        assertEquals("KUIS", id.quizzTitle)
        assertEquals("SHOP", en.shopHeader)
        assertEquals("TOKO", id.shopHeader)
        assertEquals("REWARD", en.rewardHeader)
        assertEquals("HADIAH", id.rewardHeader)
        assertEquals("PROFILE", en.profileHeader)
        assertEquals("PROFIL", id.profileHeader)
        assertEquals("SETTINGS", en.settingsHeader)
        assertEquals("PENGATURAN", id.settingsHeader)
        assertEquals("REST TIME", en.restTimeHeading)
        assertEquals("WAKTU ISTIRAHAT", id.restTimeHeading)

        assertNotEquals(EducationLevel.SD.localizedLabel(false), EducationLevel.SD.localizedLabel(true))
        assertNotEquals(QuestCatalog.dailyQuests.first().localizedTitle(false), QuestCatalog.dailyQuests.first().localizedTitle(true))
        assertNotEquals(ShopCatalog.items.first().localizedName(false), ShopCatalog.items.first().localizedName(true))
    }

    @Test
    fun detectsEnglishAndIndonesianBadWordsIncludingMaskedAndAffixed() {
        assertTrue(ChatContentFilter.containsInappropriateLanguage("what the fuck"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("f u c k you"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("f*ck"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("sh!t"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("b1tch!"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("b!tch"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("a$$"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("ass"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("damn"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("hell"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("crap"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("dasar anjing lu"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("@njing"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("anjingnya"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("g o b l o k banget"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("goblog"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("gobloknya"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("ajg"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("sial"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("bangke"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("anjiiiing"))
    }

    @Test
    fun sanitizeLiveInputDeletesBadWordsImmediatelyWhilePreservingCleanText() {
        val (clean1, removed1) = ChatContentFilter.sanitizeLiveInput("fuck")
        assertTrue(removed1)
        assertEquals("", clean1)

        val (clean2, removed2) = ChatContentFilter.sanitizeLiveInput("halo anjing")
        assertTrue(removed2)
        assertEquals("halo ", clean2)

        val (clean3, removed3) = ChatContentFilter.sanitizeLiveInput("f*ck")
        assertTrue(removed3)
        assertEquals("", clean3)

        val (clean4, removed4) = ChatContentFilter.sanitizeLiveInput("f u c k")
        assertTrue(removed4)
        assertEquals("", clean4)

        val (clean5, removed5) = ChatContentFilter.sanitizeLiveInput("ass ")
        assertTrue(removed5)
        assertEquals("", clean5)

        val (clean6, removed6) = ChatContentFilter.sanitizeLiveInput("assume")
        assertFalse(removed6)
        assertEquals("assume", clean6)

        val (clean7, removed7) = ChatContentFilter.sanitizeLiveInput("hello")
        assertFalse(removed7)
        assertEquals("hello", clean7)
    }

    @Test
    fun allowsNormalStudyMessagesWithoutFalsePositives() {
        assertFalse(ChatContentFilter.containsInappropriateLanguage("Hi teman-teman, yuk belajar matematika!"))
        assertFalse(ChatContentFilter.containsInappropriateLanguage("Saya suka cokelat dan pergi ke pantai."))
        assertFalse(ChatContentFilter.containsInappropriateLanguage("Silakan masuk ke class Math grade 6!"))
        assertFalse(ChatContentFilter.containsInappropriateLanguage("Can we assume hello world works in Python?"))
        assertFalse(ChatContentFilter.containsInappropriateLanguage("Can someone help explain fractions and sixth grade physics?"))
        // Cross-language false-positive safety checks (school vocabulary)
        assertFalse(ChatContentFilter.containsInappropriateLanguage("Let's study computation, curriculum, and reputation!"))
        assertFalse(ChatContentFilter.containsInappropriateLanguage("This unique technique helps calculate geometry with a cone (un cono)."))
        assertFalse(ChatContentFilter.containsInappropriateLanguage("Angkat tangan dan lihat gambar pic ini, stars shine bright!"))
        assertFalse(ChatContentFilter.containsInappropriateLanguage("Jangan bakar sampah di halaman sekolah, take a mosquito bite pill."))
    }

    @Test
    fun detectsAndDeletesHarshWordsAcrossOtherLanguages() {
        // Spanish & Portuguese (including accents & spaced evasions)
        assertTrue(ChatContentFilter.containsInappropriateLanguage("eres un pendejo"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("cabrón"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("m i e r d a"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("coño"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("vai se foder caralho"))

        // French, German (ß), Italian, Dutch, Polish, Turkish
        assertTrue(ChatContentFilter.containsInappropriateLanguage("putain de merde"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("scheiße arschloch"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("vaffanculo stronzo"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("klootzak godverdomme"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("kurwa mać"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("siktir orospu piç"))

        // Tagalog, Vietnamese, Hindi, Arabic, Russian
        assertTrue(ChatContentFilter.containsInappropriateLanguage("putangina mo gago"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("đụ má duma"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("madarchod bhenchod"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("كسمك sharmouta"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("сука блядь"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("cyka blyat"))

        // Japanese, Korean, Chinese, Thai
        assertTrue(ChatContentFilter.containsInappropriateLanguage("バカ死ね"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("kuso bakayaro"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("씨발 개새끼"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("操你妈 傻逼"))
        assertTrue(ChatContentFilter.containsInappropriateLanguage("เหี้ย"))

        // Live auto-deletion in multiple languages while preserving clean accented words
        val (cleanEs, remEs) = ChatContentFilter.sanitizeLiveInput("Hola señor pendejo")
        assertTrue(remEs)
        assertEquals("Hola señor ", cleanEs)

        val (cleanDe, remDe) = ChatContentFilter.sanitizeLiveInput("Hallo scheiße")
        assertTrue(remDe)
        assertEquals("Hallo ", cleanDe)

        val (cleanKo, remKo) = ChatContentFilter.sanitizeLiveInput("안녕 씨발")
        assertTrue(remKo)
        assertEquals("안녕 ", cleanKo)

        val (cleanZh, remZh) = ChatContentFilter.sanitizeLiveInput("你好傻逼")
        assertTrue(remZh)
        assertEquals("你好", cleanZh)

        val (cleanRu, remRu) = ChatContentFilter.sanitizeLiveInput("привет сука")
        assertTrue(remRu)
        assertEquals("привет ", cleanRu)

        val (cleanSafe, remSafe) = ChatContentFilter.sanitizeLiveInput("Café señorita bạn học toán")
        assertFalse(remSafe)
        assertEquals("Café señorita bạn học toán", cleanSafe)
    }
}
