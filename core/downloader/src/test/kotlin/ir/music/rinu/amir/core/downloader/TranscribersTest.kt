package ir.music.rinu.amir.core.downloader

import ir.music.rinu.amir.core.model.DownloaderPreferences
import ir.music.rinu.amir.core.model.TranscriptionService.GROQ
import ir.music.rinu.amir.core.model.TranscriptionService.SUPADATA
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TranscribersTest {
    @Test
    fun theChosenServiceGoesFirstAndOnlyThoseWithAKeyAreTried() {
        val both = DownloaderPreferences(supadataKey = "s", groqKey = "g")
        assertEquals(listOf(SUPADATA, GROQ), both.transcribers)
        assertEquals(listOf(GROQ, SUPADATA), both.copy(transcriptionService = GROQ).transcribers)
        assertEquals(listOf(SUPADATA), DownloaderPreferences(supadataKey = "s", transcriptionService = GROQ).transcribers)
        assertFalse(DownloaderPreferences(supadataKey = " ").transcribes)
    }
}
