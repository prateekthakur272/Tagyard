package io.github.prateekthakur272.tagyard.domain.rules

import io.github.prateekthakur272.tagyard.domain.model.Apk

/** Picks the APK for a device from a release that may ship one file per ABI. */
object ApkSelector {
    // Order matters: "x86_64" must be tested before "x86".
    private val abiTokens = listOf(
        "arm64-v8a" to Regex("arm64|aarch64"),
        "armeabi-v7a" to Regex("armeabi|armv7|arm32"),
        "x86_64" to Regex("x86[_-]64|(?<![a-z0-9])x64(?![a-z0-9])"),
        "x86" to Regex("(?<![a-z0-9])x86(?![a-z0-9])"),
    )

    /** The ABI named in [fileName], or null for a universal build. */
    fun abiOf(fileName: String): String? {
        val name = fileName.lowercase()
        return abiTokens.firstOrNull { (_, regex) -> regex.containsMatchIn(name) }?.first
    }

    /** [deviceAbis] is ordered by preference, as in `Build.SUPPORTED_ABIS`. */
    fun select(apks: List<Apk>, deviceAbis: List<String>): Apk? {
        val byAbi = apks.sortedBy { it.fileName.contains("debug", ignoreCase = true) }
            .groupBy { abiOf(it.fileName) }
        val preference: List<String?> =
            listOf(deviceAbis.firstOrNull(), null) + deviceAbis.drop(1)
        return preference.firstNotNullOfOrNull { byAbi[it]?.firstOrNull() }
    }
}
