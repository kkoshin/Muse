package io.github.kkoshin.muse.repo

import okio.Path

expect class MusePathManager {
    // make sure the directory exists
    fun getVoiceDir(voiceId: String): Path

    companion object {
        fun getExportRelativePath(): String

        fun getMusicRelativePath(): String
    }
}

enum class VoiceAudioKind {
    /** 听写模式使用的短语音频 */
    PHRASE,

    /** 朗读模式使用的长文本音频 */
    READING,
}

internal fun buildVoiceRelativePath(
    musicRelativePath: String,
    voiceId: String,
    kind: VoiceAudioKind,
): String = when (kind) {
    VoiceAudioKind.PHRASE -> "$musicRelativePath/$voiceId"
    VoiceAudioKind.READING -> "$musicRelativePath/reading/$voiceId"
}

/**
 * 拼装某个 voice 下的音频目录。
 *
 * [MusePathManager.getMusicRelativePath] 是否包含 `Music/` 根由各平台决定，
 * 调用方不要再自己拼接 `Music/`。
 */
fun getVoiceRelativePath(voiceId: String, kind: VoiceAudioKind): String =
    buildVoiceRelativePath(MusePathManager.getMusicRelativePath(), voiceId, kind)