package pro.tapan.mytv.core.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class PlaylistSocketMessageTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun `PlaylistUpdate serializes and deserializes with items and currentIndex`() {
        val items = listOf(
            MediaItem(
                id = "101",
                title = "Episode 1",
                uri = "file:///storage/emulated/0/Movies/ep1.mp4",
                mimeType = "video/mp4",
                mediaType = MediaType.VIDEO,
                durationMs = 120_000L
            ),
            MediaItem(
                id = "102",
                title = "Episode 2",
                uri = "file:///storage/emulated/0/Movies/ep2.mkv",
                mimeType = "video/x-matroska",
                mediaType = MediaType.VIDEO,
                durationMs = 240_000L
            )
        )
        val message: SocketMessage = SocketMessage.PlaylistUpdate(items = items, currentIndex = 1)
        val encoded = json.encodeToString(message)
        val decoded = json.decodeFromString<SocketMessage>(encoded)

        val update = assertIs<SocketMessage.PlaylistUpdate>(decoded)
        assertEquals(items, update.items)
        assertEquals(1, update.currentIndex)
    }

    @Test
    fun `PlaylistAction round trips all PlaylistCommand variants`() {
        val actions = listOf(
            SocketMessage.PlaylistAction(PlaylistCommand.PLAY_INDEX, 3),
            SocketMessage.PlaylistAction(PlaylistCommand.REMOVE_INDEX, 0),
            SocketMessage.PlaylistAction(PlaylistCommand.REQUEST_SYNC, -1),
            SocketMessage.PlaylistAction(PlaylistCommand.CAST_MEDIA_ID, -1, mediaId = "vid_42"),
            SocketMessage.PlaylistAction(PlaylistCommand.ADD_MEDIA_ID, -1, mediaId = "aud_99")
        )

        actions.forEach { action ->
            val encoded = json.encodeToString<SocketMessage>(action)
            val decoded = json.decodeFromString<SocketMessage>(encoded)
            val parsed = assertIs<SocketMessage.PlaylistAction>(decoded)
            assertEquals(action, parsed)
        }
    }
}
