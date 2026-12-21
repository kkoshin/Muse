package io.github.kkoshin.muse.screenshot

import io.github.kkoshin.muse.core.provider.Voice
import io.github.kkoshin.muse.repo.model.Script
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Deterministic sample data shared by the screenshot tests. The scripts, voices
 * and texts mirror the sample state used by the Open Design prototype, so the
 * rendered screens can be compared side by side with the design mockups.
 */
@OptIn(ExperimentalUuidApi::class)
object MuseSampleData {
    val scripts: List<Script> = listOf(
        Script(
            id = Uuid.parse("00000000-0000-0000-0000-000000000001"),
            text = "Welcome to Muse. Tap the edit button to create your first project and turn any text into natural speech.",
            createAt = epochMillis(2026, 12, 18, 21, 14, 9),
        ),
        Script(
            id = Uuid.parse("00000000-0000-0000-0000-000000000002"),
            text = "Good morning, everyone. Today we'll walk through the December product update and what's coming next quarter.",
            createAt = epochMillis(2026, 12, 19, 9, 5, 42),
        ),
        Script(
            id = Uuid.parse("00000000-0000-0000-0000-000000000003"),
            text = "The quick brown fox jumps over the lazy dog.",
            createAt = epochMillis(2026, 12, 20, 16, 32, 18),
        ),
    )

    const val CREATOR_TEXT =
        "Welcome to Muse. Turn any text into natural speech, then export it as an audiobook or use it to practise a new language."

    const val SOUND_PROMPT = "Rain on a tin roof, gentle distant thunder"

    const val API_KEY = "sk_test_1234567890"

    val selectedVoiceIds: Set<String> = setOf("rachel", "adam", "charlotte")

    val voices: List<Voice> = listOf(
        voice("rachel", "Rachel", Voice.Accent.American, Voice.Gender.Female, Voice.Age.Young, "calm"),
        voice("adam", "Adam", Voice.Accent.American, Voice.Gender.Male, Voice.Age.MiddleAged, "deep"),
        voice("bella", "Bella", Voice.Accent.American, Voice.Gender.Female, Voice.Age.Young, "soft"),
        voice("charlotte", "Charlotte", Voice.Accent.British, Voice.Gender.Female, Voice.Age.Young, "soothing"),
        voice("daniel", "Daniel", Voice.Accent.British, Voice.Gender.Male, Voice.Age.MiddleAged, "news"),
        voice("nicole", "Nicole", Voice.Accent.Australian, Voice.Gender.Female, Voice.Age.Young, "whisper"),
        voice("connor", "Connor", Voice.Accent.Irish, Voice.Gender.Male, Voice.Age.MiddleAged, "warm"),
    )

    private fun voice(
        id: String,
        name: String,
        accent: Voice.Accent,
        gender: Voice.Gender,
        age: Voice.Age,
        descriptive: String,
    ) = Voice(
        voiceId = id,
        name = name,
        description = null,
        previewUrl = "https://example.invalid/voices/$id.mp3",
        accent = accent,
        useCase = null,
        gender = gender,
        age = age,
        descriptive = descriptive,
    )

    private fun epochMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int): Long =
        LocalDateTime.of(year, month, day, hour, minute, second)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
}
