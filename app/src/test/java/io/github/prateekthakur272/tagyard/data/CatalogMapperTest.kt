package io.github.prateekthakur272.tagyard.data

import io.github.prateekthakur272.tagyard.data.mapper.toDomain
import io.github.prateekthakur272.tagyard.data.remote.dto.AppRowDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogMapperTest {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }
    private val rows = """[
      {"repo":{"name":"tool","description":"Repo text","html_url":"https://github.com/o/tool",
               "owner":{"avatar_url":"https://a/avatar.png"},"topics":["cli"],"language":null},
       "releases":[
         {"tag_name":"v1.0.0","name":null,"published_at":"2026-01-01T10:00:00Z","draft":false,"assets":[
            {"name":"tool.apk","browser_download_url":"https://g/1.apk","size":5,"download_count":2},
            {"name":"tool.dmg","browser_download_url":"https://g/1.dmg","size":5,"download_count":9}]},
         {"tag_name":"v1.2.0","body":null,"published_at":"2026-02-01T10:00:00Z","assets":[
            {"name":"tool.apk","browser_download_url":"https://g/2.apk","size":6,"download_count":3}]},
         {"tag_name":"v9.0.0","draft":true,"assets":[
            {"name":"tool.apk","browser_download_url":"https://g/9.apk"}]}],
       "marketplace":{"info":{"name":"Tool","min_os":{"android":8},"android_package":"com.o.tool"},
         "icon_url":null,
         "screenshots":[{"name":"10.png","download_url":"https://s/10"},
                        {"name":"2.png","download_url":"https://s/2"},
                        {"name":"notes.txt","download_url":"https://s/n"}]}},
      {"repo":{"name":"desktop"},"releases":[{"tag_name":"v1","assets":[
         {"name":"d.exe","browser_download_url":"https://g/d.exe"}]}],"marketplace":null}
    ]"""

    @Test fun keepsOnlyApksAndAndroidApps() {
        val app = json.decodeFromString<List<AppRowDto>>(rows).mapNotNull { it.toDomain() }.single()
        assertEquals("Tool", app.name)
        assertEquals("com.o.tool", app.packageName)
        assertEquals("8", app.minAndroid)
        assertEquals(listOf("v1.2.0", "v1.0.0"), app.releases.map { it.tag })
        assertEquals(5L, app.downloads)
        assertEquals("https://a/avatar.png", app.iconUrl)
        assertEquals(listOf("https://s/2", "https://s/10"), app.screenshots)
    }
}
