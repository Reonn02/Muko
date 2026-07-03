package org.example.project

import androidx.compose.runtime.*

/**
 * Supported languages for the app UI.
 */
enum class Language {
    ENGLISH,
    INDONESIAN
}

/**
 * Global app state holding dark-mode and language preferences.
 * Passed through CompositionLocal so every screen can read / toggle.
 */
class AppState {
    var isDarkMode by mutableStateOf(false)
    var language by mutableStateOf(Language.ENGLISH)

    /** Toggle dark-mode on/off. */
    fun toggleDarkMode() {
        isDarkMode = !isDarkMode
    }

    /** Toggle language between English and Indonesian. */
    fun toggleLanguage() {
        language = if (language == Language.ENGLISH) Language.INDONESIAN else Language.ENGLISH
    }
}

/** CompositionLocal for providing [AppState] down the tree. */
val LocalAppState = staticCompositionLocalOf { AppState() }

/**
 * Minimal localisation helper.
 * Maps a key to its English / Indonesian translation.
 */
object Strings {
    private val translations = mapOf(
        //Splash

        "muko_open" to ("muko" to "muko"),
        // MainMenu
        "subtitle" to ("Manage your task in fun way" to "Kelola tugasmu dengan cara yang menyenangkan"),
        "take_notes" to ("Take some Notes" to "Buat Catatan"),
        "setup_timer" to ("Setup your Timer" to "Atur Timer-mu"),
        "credit" to ("CREDIT" to "KREDIT"),
        "language" to ("Bahasa" to "English"),
        "dark_mode" to ("Dark Mode" to "Mode Gelap"),
        "about" to ("About" to "Tentang"),
        "guide" to ("Guide" to "Panduan"),

        // Timer
        "start" to ("Start" to "Mulai"),
        "edit" to ("Edit" to "Ubah"),
        "okay" to ("Okay" to "Oke"),
        "cancel" to ("Cancel" to "Batal"),
        "upload" to ("Upload" to "Unggah"),

        // Notes overlay
        "open" to ("Open" to "Buka"),
        "save" to ("Save" to "Simpan"),

        // Credit
        "our_team" to ("OUR TEAM" to "TIM KAMI"),
        "special_thanks" to ("Special Thanks" to "Terima Kasih Khusus"),
        "font_credit" to ("Font Style made    by    Kimberly Geswein" to "Font style dibuat    oleh    Kimberly Geswein"),
        "bg_credit" to ("Textured Background made    by    Zolee" to "Latar Bertekstur aplikasi dibuat    oleh    Zolee"),

        // About & Guide
        "about_title" to ("About Muko" to "Tentang Muko"),
        "about_desc" to (
            "Muko is a desktop timer application designed to help you stay focused and productive. " +
            "With customizable timers, note-taking, and media support, Muko makes work sessions enjoyable."
                    to
            "Muko adalah aplikasi timer desktop yang dirancang untuk membantu kamu tetap fokus dan produktif. " +
            "Dengan timer yang dapat disesuaikan, pencatatan, dan dukungan media, Muko membuat sesi kerja menyenangkan."
        ),
        "guide_title" to ("How to Use Muko" to "Cara Menggunakan Muko"),
        "guide_step1" to ("Set your timer duration" to "Atur durasi timer"),
        "guide_step2" to ("Choose your music & animation" to "Pilih musik & animasi"),
        "guide_step3" to ("Press Start to begin countdown" to "Tekan Mulai untuk memulai hitungan mundur"),
        "guide_step4" to ("Use Notes to jot down ideas" to "Gunakan Catatan untuk mencatat ide"),
        "guide_step5" to ("Enjoy focused work sessions!" to "Nikmati sesi kerja yang fokus!"),

        // Timer play
        "pause" to ("Pause" to "Jeda"),
        "resume" to ("Resume" to "Lanjut"),
        "stop" to ("Stop" to "Berhenti"),
        "done" to ("Done" to "Selesai"),
        "times_up" to ("Time's Up!" to "Waktu Habis!"),
    )

    /**
     * Return the translated string for [key] in the given [language].
     * Falls back to English if key is missing.
     */
    fun get(key: String, language: Language): String {
        val pair = translations[key] ?: return key
        return if (language == Language.ENGLISH) pair.first else pair.second
    }
}
