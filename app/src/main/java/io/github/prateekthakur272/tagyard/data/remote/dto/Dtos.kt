package io.github.prateekthakur272.tagyard.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

// Shapes written by the marketplace's sync-github function.

@Serializable
data class AppRowDto(
    val repo: RepoDto,
    val releases: List<ReleaseDto> = emptyList(),
    val marketplace: MarketplaceDto? = null,
)

@Serializable
data class RepoDto(
    val name: String,
    val description: String? = null,
    @SerialName("html_url") val htmlUrl: String = "",
    val topics: List<String> = emptyList(),
    val owner: OwnerDto? = null,
)

@Serializable
data class OwnerDto(@SerialName("avatar_url") val avatarUrl: String? = null)

@Serializable
data class ReleaseDto(
    @SerialName("tag_name") val tag: String,
    val name: String? = null,
    val body: String? = null,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    @SerialName("published_at") val publishedAt: String? = null,
    val assets: List<AssetDto> = emptyList(),
)

@Serializable
data class AssetDto(
    val name: String,
    @SerialName("browser_download_url") val url: String,
    val size: Long = 0,
    @SerialName("download_count") val downloads: Long = 0,
)

@Serializable
data class MarketplaceDto(
    /** Parsed app-info.yaml. Authors write it by hand, so it stays untyped. */
    val info: JsonObject? = null,
    @SerialName("icon_url") val iconUrl: String? = null,
    val screenshots: List<ScreenshotDto> = emptyList(),
)

@Serializable
data class ScreenshotDto(
    val name: String,
    @SerialName("download_url") val url: String? = null,
)

@Serializable
data class ProfileRowDto(val data: ProfileDto)

@Serializable
data class ProfileDto(
    val login: String,
    val name: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("html_url") val htmlUrl: String? = null,
    val bio: String? = null,
    val company: String? = null,
    val location: String? = null,
    val blog: String? = null,
    @SerialName("social_accounts") val socials: List<SocialDto> = emptyList(),
    @SerialName("top_languages") val languages: List<LanguageDto> = emptyList(),
    val followers: Int = 0,
    @SerialName("public_repos") val publicRepos: Int = 0,
)

@Serializable
data class SocialDto(val provider: String? = null, val url: String? = null)

@Serializable
data class LanguageDto(val name: String? = null, val percent: Float = 0f)
