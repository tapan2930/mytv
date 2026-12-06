package pro.tapan.mytv.core.network.storage

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlayedMediaHistoryHelperTest {

    private fun item(
        id: String,
        serverId: String,
        serverHost: String = "192.168.1.10",
        serverName: String = "Pixel 8",
        posMs: Long = 1000L,
        durMs: Long = 10_000L,
        isPinned: Boolean = false
    ) = PlayedMediaItem(
        id = id,
        title = "Title $id",
        streamUrl = "http://$serverHost:8844/api/media/stream/$id",
        positionMs = posMs,
        durationMs = durMs,
        mimeType = "video/mp4",
        serverId = serverId,
        serverHost = serverHost,
        serverName = serverName,
        isPinned = isPinned
    )

    @Test
    fun `upsert ignores items with blank serverId`() {
        val existing = listOf(item("m1", serverId = "android-id-1"))
        val updated = PlayedMediaHistoryHelper.upsert(existing, item("m2", serverId = ""))
        assertEquals(existing, updated)
    }

    @Test
    fun `upsert deduplicates by id and serverId even when host or name changes`() {
        val oldEntry = item("m1", serverId = "android-id-1", serverHost = "192.168.1.10", serverName = "Phone Old", posMs = 1000L)
        val otherServerSameMediaId = item("m1", serverId = "android-id-2", serverHost = "192.168.1.20", serverName = "Phone Old", posMs = 2000L)
        val newEntry = item("m1", serverId = "android-id-1", serverHost = "192.168.1.99", serverName = "Phone Renamed", posMs = 5000L)

        val updated = PlayedMediaHistoryHelper.upsert(listOf(oldEntry, otherServerSameMediaId), newEntry)

        assertEquals(2, updated.size)
        assertEquals(newEntry, updated[0])
        assertEquals(otherServerSameMediaId, updated[1])
    }

    @Test
    fun `upsert caps entries per server without evicting other servers`() {
        var history = emptyList<PlayedMediaItem>()
        for (i in 1..5) {
            history = PlayedMediaHistoryHelper.upsert(history, item("a-$i", serverId = "server-a"), maxPerServer = 3)
        }
        for (i in 1..4) {
            history = PlayedMediaHistoryHelper.upsert(history, item("b-$i", serverId = "server-b"), maxPerServer = 3)
        }

        val serverA = PlayedMediaHistoryHelper.filterByServer(history, "server-a")
        val serverB = PlayedMediaHistoryHelper.filterByServer(history, "server-b")

        assertEquals(listOf("a-5", "a-4", "a-3"), serverA.map { it.id })
        assertEquals(listOf("b-4", "b-3", "b-2"), serverB.map { it.id })
    }

    @Test
    fun `filterByServer returns empty list when serverId is null or blank`() {
        val history = listOf(
            item("m1", serverId = "server-a"),
            item("m2", serverId = "server-b")
        )
        assertTrue(PlayedMediaHistoryHelper.filterByServer(history, null).isEmpty())
        assertTrue(PlayedMediaHistoryHelper.filterByServer(history, "  ").isEmpty())
    }

    @Test
    fun `filterByServer separates servers with identical host or model name`() {
        val history = listOf(
            item("m1", serverId = "android-id-a", serverHost = "192.168.1.10", serverName = "Pixel 8"),
            item("m2", serverId = "android-id-b", serverHost = "192.168.1.10", serverName = "Pixel 8")
        )

        val aHistory = PlayedMediaHistoryHelper.filterByServer(history, "android-id-a")
        val bHistory = PlayedMediaHistoryHelper.filterByServer(history, "android-id-b")

        assertEquals(listOf("m1"), aHistory.map { it.id })
        assertEquals(listOf("m2"), bHistory.map { it.id })
    }

    @Test
    fun `clearByServer removes only target server and is no-op for blank serverId`() {
        val history = listOf(
            item("m1", serverId = "server-a"),
            item("m2", serverId = "server-b")
        )

        assertEquals(history, PlayedMediaHistoryHelper.clearByServer(history, null))
        assertEquals(history, PlayedMediaHistoryHelper.clearByServer(history, ""))

        val afterClearA = PlayedMediaHistoryHelper.clearByServer(history, "server-a")
        assertEquals(listOf("m2"), afterClearA.map { it.id })
    }

    @Test
    fun `isCompleted checks 92 percent threshold and ignores zero duration`() {
        assertFalse(PlayedMediaHistoryHelper.isCompleted(item("m0", "s1", posMs = 5000L, durMs = 0L)))
        assertFalse(PlayedMediaHistoryHelper.isCompleted(item("m1", "s1", posMs = 9100L, durMs = 10_000L)))
        assertTrue(PlayedMediaHistoryHelper.isCompleted(item("m2", "s1", posMs = 9200L, durMs = 10_000L)))
    }

    @Test
    fun `upsert preserves isPinned and never evicts pinned items`() {
        var history = listOf(
            item("pinned-1", serverId = "s1", posMs = 1000L, isPinned = true)
        )
        for (i in 1..4) {
            history = PlayedMediaHistoryHelper.upsert(history, item("u-$i", serverId = "s1"), maxPerServer = 3)
        }
        // Update progress on pinned item without explicitly setting isPinned = true
        history = PlayedMediaHistoryHelper.upsert(history, item("pinned-1", serverId = "s1", posMs = 7000L), maxPerServer = 3)

        val s1 = PlayedMediaHistoryHelper.filterByServer(history, "s1")
        assertEquals(3, s1.size)
        assertTrue(s1.first { it.id == "pinned-1" }.isPinned)
        assertEquals(7000L, s1.first { it.id == "pinned-1" }.positionMs)
        assertEquals(listOf("pinned-1", "u-4", "u-3"), s1.map { it.id })
    }

    @Test
    fun `togglePin removeItem and clearCompleted operate cleanly per server`() {
        val initial = listOf(
            item("m1", "s1", posMs = 9500L, durMs = 10_000L, isPinned = false),
            item("m2", "s1", posMs = 9600L, durMs = 10_000L, isPinned = true),
            item("m3", "s1", posMs = 4000L, durMs = 10_000L, isPinned = false),
            item("m1", "s2", posMs = 9500L, durMs = 10_000L, isPinned = false)
        )

        val toggled = PlayedMediaHistoryHelper.togglePin(initial, "m1", "s1")
        assertTrue(toggled.first { it.id == "m1" && it.serverId == "s1" }.isPinned)
        assertFalse(toggled.first { it.id == "m1" && it.serverId == "s2" }.isPinned)

        val clearedCompleted = PlayedMediaHistoryHelper.clearCompleted(initial, "s1")
        assertEquals(listOf("m2", "m3", "m1"), clearedCompleted.map { it.id })
        assertEquals(listOf("m2", "m3"), PlayedMediaHistoryHelper.filterByServer(clearedCompleted, "s1").map { it.id })

        val removedOne = PlayedMediaHistoryHelper.removeItem(clearedCompleted, "m3", "s1")
        assertEquals(listOf("m2"), PlayedMediaHistoryHelper.filterByServer(removedOne, "s1").map { it.id })
    }
}
