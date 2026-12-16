package io.github.kkoshin.muse.repo

import kotlin.test.Test
import kotlin.test.assertEquals

class VoiceRelativePathTest {

    @Test
    fun testPhrasePathDoesNotAddExtraMusicSegment() {
        assertEquals(
            "Music/μ's/voice1",
            buildVoiceRelativePath("Music/μ's", "voice1", VoiceAudioKind.PHRASE),
        )
    }

    @Test
    fun testReadingPathUsesReadingSubdirectory() {
        assertEquals(
            "Music/μ's/reading/voice1",
            buildVoiceRelativePath("Music/μ's", "voice1", VoiceAudioKind.READING),
        )
    }
}
