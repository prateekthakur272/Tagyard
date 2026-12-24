package io.github.prateekthakur272.tagyard.domain

import io.github.prateekthakur272.tagyard.domain.model.Apk
import io.github.prateekthakur272.tagyard.domain.model.App
import io.github.prateekthakur272.tagyard.domain.model.AppStatus
import io.github.prateekthakur272.tagyard.domain.model.InstallRecord
import io.github.prateekthakur272.tagyard.domain.model.InstalledPackage
import io.github.prateekthakur272.tagyard.domain.model.Release
import io.github.prateekthakur272.tagyard.domain.rules.ApkSelector
import io.github.prateekthakur272.tagyard.domain.rules.StatusResolver
import io.github.prateekthakur272.tagyard.domain.rules.Version
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private val arm64 = listOf("arm64-v8a", "armeabi-v7a", "armeabi")

private fun apk(name: String) = Apk(name, "https://example.com/$name", 1, 0)

private fun release(tag: String, pre: Boolean = false, date: Long = 0, vararg names: String) =
    Release(tag, tag, "", date, pre, names.ifEmpty { arrayOf("app.apk") }.map(::apk))

private fun app(vararg releases: Release) = App(
    "a", "A", "", "", null, emptyList(), null, null, emptyList(), "", null, null, null, null,
    null, "p", releases.toList(),
)

private fun installed(name: String?, code: Long = 1) = InstalledPackage("p", name, code)

class VersionTest {
    private fun v(s: String) = Version.parse(s)!!

    @Test fun ordersNumerically() {
        assertTrue(v("v1.10.0") > v("v1.9.9"))
        assertTrue(v("2025.10.6") > v("2025.10.5"))
        assertEquals(v("v1.0"), v("1.0.0"))
    }

    @Test fun preReleaseRanksBelowStable() {
        assertTrue(v("1.0.0") > v("1.0.0-rc.1"))
        assertTrue(v("1.0.0-rc.2") > v("1.0.0-beta"))
    }

    @Test fun flavourSuffixAndBuildMetadataAreIgnored() {
        assertEquals(v("1.2.0"), v("1.2.0-release"))
        assertEquals(v("1.2.0"), v("1.2.0+45"))
        assertNull(Version.parse("nightly"))
    }
}

class ApkSelectorTest {
    private val split = listOf(
        apk("x-arm64-v8a-release.apk"),
        apk("x-armeabi-v7a-release.apk"),
        apk("x-universal-release.apk"),
    )

    @Test fun prefersTheDeviceAbi() {
        assertEquals("x-arm64-v8a-release.apk", ApkSelector.select(split, arm64)?.fileName)
    }

    @Test fun universalBeatsASecondaryAbi() {
        assertEquals("x-universal-release.apk", ApkSelector.select(split.drop(1), arm64)?.fileName)
    }

    @Test fun nothingForAnUnsupportedDevice() {
        assertNull(ApkSelector.select(split.take(2), listOf("x86_64")))
    }

    @Test fun tellsX86FromX8664() {
        assertEquals("x86_64", ApkSelector.abiOf("a-x86_64.apk"))
        assertEquals("x86", ApkSelector.abiOf("a-x86.apk"))
    }
}

class StatusResolverTest {
    private val app = app(release("v2.0.0", date = 2), release("v1.0.0", date = 1))

    private fun status(app: App, have: InstalledPackage?, record: InstallRecord? = null) =
        StatusResolver.resolve(app, have, record, arm64)

    @Test fun notInstalled() {
        assertTrue(status(app, null) is AppStatus.NotInstalled)
    }

    @Test fun updateByVersionName() {
        assertTrue(status(app, installed("1.0.0")) is AppStatus.UpdateAvailable)
        assertTrue(status(app, installed("2.0")) is AppStatus.Installed)
        assertTrue(status(app, installed("3.0.0")) is AppStatus.Installed)
    }

    @Test fun recordBeatsAStaleVersionName() {
        val record = InstallRecord("a", "p", "v2.0.0", 7, "1.0.0")
        assertTrue(status(app, installed("1.0.0", code = 7), record) is AppStatus.Installed)
        // Reinstalled from elsewhere: the record no longer applies.
        assertTrue(status(app, installed("1.0.0", code = 3), record) is AppStatus.UpdateAvailable)
        // Same versionCode on every release: the name still gives it away.
        assertTrue(status(app, installed("0.9.0", code = 7), record) is AppStatus.UpdateAvailable)
    }

    @Test fun stableUsersAreNotOfferedPreReleases() {
        val mixed = app(release("v2.0.0-beta", pre = true), release("v1.0.0"))
        assertTrue(status(mixed, installed("1.0.0")) is AppStatus.Installed)
    }

    @Test fun preReleaseOnlyAppsAreStillOffered() {
        assertTrue(status(app(release("v1.0", pre = true)), null) is AppStatus.NotInstalled)
    }

    @Test fun unsupportedDevice() {
        val armOnly = app(release("v1.0.0", names = arrayOf("a-arm64-v8a.apk")))
        assertEquals(AppStatus.Unsupported, StatusResolver.resolve(armOnly, null, null, listOf("x86")))
    }
}
