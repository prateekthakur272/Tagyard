package io.github.prateekthakur272.tagyard.data.mapper

import io.github.prateekthakur272.tagyard.data.remote.dto.AppRowDto
import io.github.prateekthakur272.tagyard.data.remote.dto.ProfileDto
import io.github.prateekthakur272.tagyard.data.remote.dto.ReleaseDto
import io.github.prateekthakur272.tagyard.data.remote.dto.ScreenshotDto
import io.github.prateekthakur272.tagyard.domain.model.Apk
import io.github.prateekthakur272.tagyard.domain.model.App
import io.github.prateekthakur272.tagyard.domain.model.Developer
import io.github.prateekthakur272.tagyard.domain.model.Language
import io.github.prateekthakur272.tagyard.domain.model.Link
import io.github.prateekthakur272.tagyard.domain.model.Release
import io.github.prateekthakur272.tagyard.domain.rules.Version
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private const val MAX_SCREENSHOTS = 5
private val imageExtensions = listOf(".png", ".jpg", ".jpeg", ".webp", ".gif")

/** Null when no release carries an APK: Tagyard lists Android apps only. */
fun AppRowDto.toDomain(): App? {
    val releases = releases.mapNotNull { it.toDomain() }.sortedWith(newestFirst)
    if (releases.isEmpty()) return null
    val info = marketplace?.info ?: JsonObject(emptyMap())
    return App(
        id = repo.name,
        name = info.text("name") ?: repo.name,
        tagline = info.text("tagline") ?: repo.description.orEmpty(),
        description = info.text("description") ?: repo.description.orEmpty(),
        category = info.text("category"),
        tags = info.strings("tags").ifEmpty { repo.topics },
        developer = info.text("developer"),
        iconUrl = marketplace?.iconUrl ?: repo.owner?.avatarUrl,
        screenshots = screenshotUrls(marketplace?.screenshots.orEmpty()),
        repoUrl = repo.htmlUrl,
        website = info.text("website"),
        supportUrl = info.text("support_url"),
        privacyPolicy = info.text("privacy_policy"),
        license = info.text("license"),
        minAndroid = (info["min_os"] as? JsonObject)?.text("android"),
        packageName = info.text("android_package"),
        releases = releases,
    )
}

private fun ReleaseDto.toDomain(): Release? {
    if (draft) return null
    val apks = assets
        .filter { it.name.endsWith(".apk", ignoreCase = true) && it.url.startsWith("https://") }
        .map { Apk(it.name, it.url, it.size, it.downloads) }
    if (apks.isEmpty()) return null
    return Release(
        tag = tag,
        title = name?.takeIf { it.isNotBlank() } ?: tag,
        notes = body.orEmpty(),
        publishedAt = publishedAt?.let(::parseDate),
        prerelease = prerelease,
        apks = apks,
    )
}

fun ProfileDto.toDomain(): Developer {
    val website = blog?.takeIf { it.isNotBlank() }?.let { if (it.startsWith("http")) it else "https://$it" }
    val socialLinks = socials.mapNotNull { social ->
        val url = social.url ?: return@mapNotNull null
        val provider = social.provider?.lowercase()?.takeIf { it != "generic" }
        Link(provider?.let(::providerName) ?: url.substringAfter("://").trimEnd('/'), url)
    }
    return Developer(
        login = login,
        name = name?.takeIf { it.isNotBlank() },
        avatarUrl = avatarUrl,
        bio = bio?.takeIf { it.isNotBlank() },
        company = company?.takeIf { it.isNotBlank() },
        location = location?.takeIf { it.isNotBlank() },
        profileUrl = htmlUrl ?: "https://github.com/$login",
        links = (listOfNotNull(website?.let { Link("Website", it) }) + socialLinks).distinctBy { it.url },
        languages = languages.mapNotNull { l -> l.name?.let { Language(it, l.percent) } },
        followers = followers,
        publicRepos = publicRepos,
    )
}

private fun providerName(provider: String) = when (provider) {
    "linkedin" -> "LinkedIn"
    "youtube" -> "YouTube"
    else -> provider.replaceFirstChar { it.uppercase() }
}

private val newestFirst = Comparator<Release> { a, b ->
    val x = Version.parse(a.tag)
    val y = Version.parse(b.tag)
    val byVersion = if (x != null && y != null) y.compareTo(x) else 0
    if (byVersion != 0) byVersion else (b.publishedAt ?: 0).compareTo(a.publishedAt ?: 0)
}

private fun screenshotUrls(screenshots: List<ScreenshotDto>): List<String> =
    screenshots
        .filter { s -> imageExtensions.any { s.name.endsWith(it, ignoreCase = true) } }
        .sortedWith { a, b -> naturalCompare(a.name, b.name) }
        .mapNotNull { it.url }
        .take(MAX_SCREENSHOTS)

/** `2.png` sorts before `10.png`. */
private fun naturalCompare(a: String, b: String): Int {
    val chunk = Regex("\\d+|\\D+")
    val x = chunk.findAll(a.lowercase()).map { it.value }.toList()
    val y = chunk.findAll(b.lowercase()).map { it.value }.toList()
    for (i in 0 until minOf(x.size, y.size)) {
        val l = x[i].toBigIntegerOrNull()
        val r = y[i].toBigIntegerOrNull()
        val c = if (l != null && r != null) l.compareTo(r) else x[i].compareTo(y[i])
        if (c != 0) return c
    }
    return x.size - y.size
}

private fun parseDate(text: String): Long? = runCatching {
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssX", Locale.US).parse(text)?.time
}.getOrNull()

private fun JsonObject.text(key: String): String? =
    (this[key] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

private fun JsonObject.strings(key: String): List<String> =
    (this[key] as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
