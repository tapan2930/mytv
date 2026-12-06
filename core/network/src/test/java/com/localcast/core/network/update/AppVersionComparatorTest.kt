package com.localcast.core.network.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppVersionComparatorTest {

    @Test
    fun `parseSemVer handles standard and prerelease tags`() {
        assertEquals(SemVer(1, 0, 3), AppVersionComparator.parseSemVer("v1.0.3"))
        assertEquals(SemVer(2, 10, 0, listOf("rc", "1")), AppVersionComparator.parseSemVer("2.10.0-rc.1"))
        assertNull(AppVersionComparator.parseSemVer("invalid"))
    }

    @Test
    fun `isRemoteNewer compares SemVer versions accurately`() {
        assertTrue(AppVersionComparator.isRemoteNewer("v1.0.3", 1000399L, "1.0.2", 3L))
        assertTrue(AppVersionComparator.isRemoteNewer("v1.1.0", 1010099L, "1.0.9", 1000999L))
        assertTrue(AppVersionComparator.isRemoteNewer("v1.0.3", 1000399L, "1.0.3-rc.1", 1000301L))
        assertTrue(AppVersionComparator.isRemoteNewer("v1.0.3-rc.2", 1000302L, "1.0.3-rc.1", 1000301L))

        assertFalse(AppVersionComparator.isRemoteNewer("v1.0.2", 1000299L, "1.0.2", 3L))
        assertFalse(AppVersionComparator.isRemoteNewer("v1.0.2", 1000299L, "1.0.3", 1000399L))
        assertFalse(AppVersionComparator.isRemoteNewer("v1.0.3-rc.1", 1000301L, "1.0.3", 1000399L))
    }

    @Test
    fun `isRemoteNewer checks build number when CI builds share SemVer`() {
        assertTrue(AppVersionComparator.isRemoteNewer("v1.0.3", 1000399L, "1.0.3", 1000301L))
        assertFalse(AppVersionComparator.isRemoteNewer("v1.0.3", 1000399L, "1.0.3", 1000399L))
    }

    @Test
    fun `extractBuildNumber parses server and client APK filenames`() {
        assertEquals(1000399L, AppVersionComparator.extractBuildNumber("localcast-server-v1.0.3-b1000399.apk"))
        assertEquals(1010001L, AppVersionComparator.extractBuildNumber("localcast-client-v1.1.0-rc.1-b1010001.apk"))
        assertNull(AppVersionComparator.extractBuildNumber("localcast-client-v1.0.3.apk"))
    }

    @Test
    fun `parseSha256ForAsset extracts matching digest from SHA256SUMS`() {
        val shaServer = "a".repeat(64)
        val shaClient = "b".repeat(64)
        val text = """
            $shaServer  localcast-server-v1.0.3-b1000399.apk
            $shaClient  localcast-client-v1.0.3-b1000399.apk
        """.trimIndent()

        assertEquals(shaServer, AppVersionComparator.parseSha256ForAsset(text, "localcast-server-v1.0.3-b1000399.apk"))
        assertEquals(shaClient, AppVersionComparator.parseSha256ForAsset(text, "localcast-client-v1.0.3-b1000399.apk"))
        assertNull(AppVersionComparator.parseSha256ForAsset(text, "other.apk"))
    }
}
