package io.github.prateekthakur272.tagyard.domain.model

data class Developer(
    val login: String,
    val name: String?,
    val avatarUrl: String?,
    val bio: String?,
    val company: String?,
    val location: String?,
    val profileUrl: String,
    val links: List<Link>,
    val languages: List<Language>,
    val followers: Int,
    val publicRepos: Int,
)

data class Link(val label: String, val url: String)

data class Language(val name: String, val percent: Float)

data class Catalog(
    val apps: List<App>,
    val developer: Developer?,
)
