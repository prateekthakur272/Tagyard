package io.github.prateekthakur272.tagyard.domain.model

/** A repository that publishes at least one installable APK. */
data class App(
    /** Repository name; stable identifier. */
    val id: String,
    val name: String,
    val tagline: String,
    val description: String,
    val category: String?,
    val tags: List<String>,
    val developer: String?,
    val iconUrl: String?,
    val screenshots: List<String>,
    val repoUrl: String,
    val website: String?,
    val supportUrl: String?,
    val privacyPolicy: String?,
    val license: String?,
    val minAndroid: String?,
    /** `android_package` from app-info.yaml, when the author declares it. */
    val packageName: String?,
    /** Only releases that carry an APK, newest first. */
    val releases: List<Release>,
) {
    val downloads: Long get() = releases.sumOf { r -> r.apks.sumOf { it.downloads } }
    val updatedAt: Long get() = releases.maxOfOrNull { it.publishedAt ?: 0L } ?: 0L
}

data class Release(
    val tag: String,
    val title: String,
    val notes: String,
    /** Epoch milliseconds. */
    val publishedAt: Long?,
    val prerelease: Boolean,
    val apks: List<Apk>,
)

data class Apk(
    val fileName: String,
    val url: String,
    val size: Long,
    val downloads: Long,
)

/** The APK of one release that fits this device. */
data class Offer(val release: Release, val apk: Apk)
