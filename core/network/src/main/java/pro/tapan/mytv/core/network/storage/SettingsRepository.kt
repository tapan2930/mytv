package pro.tapan.mytv.core.network.storage

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

data class LastPlayedMedia(
    val id: String,
    val title: String,
    val streamUrl: String,
    val positionMs: Long,
    val durationMs: Long,
    val mimeType: String
)

@Serializable
data class PlayedMediaItem(
    val id: String,
    val title: String,
    val streamUrl: String,
    val positionMs: Long,
    val durationMs: Long,
    val mimeType: String,
    val serverId: String = "",
    val serverHost: String = "",
    val serverName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
)

object PlayedMediaHistoryHelper {
    const val MAX_PER_SERVER = 30
    const val COMPLETED_THRESHOLD = 0.92f

    /**
     * Returns true when [item] has a valid duration and playback reached at least [threshold].
     */
    fun isCompleted(item: PlayedMediaItem, threshold: Float = COMPLETED_THRESHOLD): Boolean {
        if (item.durationMs <= 0L) return false
        return (item.positionMs.toFloat() / item.durationMs.toFloat()) >= threshold
    }

    /**
     * Inserts or updates [item] at the front of [history], deduplicating by `(id, serverId)`,
     * preserving `isPinned`, and capping unpinned entries per `serverId` so pinned favorites
     * and other servers' history are never evicted.
     */
    fun upsert(
        history: List<PlayedMediaItem>,
        item: PlayedMediaItem,
        maxPerServer: Int = MAX_PER_SERVER
    ): List<PlayedMediaItem> {
        if (item.serverId.isBlank()) return history
        val existingMatch = history.firstOrNull { it.id == item.id && it.serverId == item.serverId }
        val mergedItem = if (existingMatch?.isPinned == true && !item.isPinned) {
            item.copy(isPinned = true)
        } else {
            item
        }
        val remaining = history.filterNot { it.id == item.id && it.serverId == item.serverId }
        val pinnedCountForServer = remaining.count { it.serverId == item.serverId && it.isPinned } +
            if (mergedItem.isPinned) 1 else 0
        val unpinnedBudget = (maxPerServer - pinnedCountForServer).coerceAtLeast(0)

        val result = ArrayList<PlayedMediaItem>(remaining.size + 1)
        result.add(mergedItem)
        var unpinnedKept = if (mergedItem.isPinned) 0 else 1
        for (existing in remaining) {
            if (existing.serverId == item.serverId) {
                if (existing.isPinned) {
                    result.add(existing)
                } else if (unpinnedKept < unpinnedBudget) {
                    result.add(existing)
                    unpinnedKept++
                }
            } else {
                result.add(existing)
            }
        }
        return result
    }

    /**
     * Removes a single history entry matching `(id, serverId)`.
     */
    fun removeItem(
        history: List<PlayedMediaItem>,
        id: String,
        serverId: String?
    ): List<PlayedMediaItem> {
        if (id.isBlank() || serverId.isNullOrBlank()) return history
        return history.filterNot { it.id == id && it.serverId == serverId }
    }

    /**
     * Toggles `isPinned` on the entry matching `(id, serverId)`.
     */
    fun togglePin(
        history: List<PlayedMediaItem>,
        id: String,
        serverId: String?
    ): List<PlayedMediaItem> {
        if (id.isBlank() || serverId.isNullOrBlank()) return history
        return history.map { entry ->
            if (entry.id == id && entry.serverId == serverId) {
                entry.copy(isPinned = !entry.isPinned)
            } else {
                entry
            }
        }
    }

    /**
     * Removes completed unpinned entries for [serverId].
     */
    fun clearCompleted(
        history: List<PlayedMediaItem>,
        serverId: String?,
        threshold: Float = COMPLETED_THRESHOLD
    ): List<PlayedMediaItem> {
        if (serverId.isNullOrBlank()) return history
        return history.filterNot { entry ->
            entry.serverId == serverId && !entry.isPinned && isCompleted(entry, threshold)
        }
    }

    /**
     * Returns only history entries owned by [serverId], or an empty list when no server is selected.
     */
    fun filterByServer(history: List<PlayedMediaItem>, serverId: String?): List<PlayedMediaItem> {
        if (serverId.isNullOrBlank()) return emptyList()
        return history.filter { it.serverId == serverId }
    }

    /**
     * Removes only history entries owned by [serverId]; a blank [serverId] is a safe no-op.
     */
    fun clearByServer(history: List<PlayedMediaItem>, serverId: String?): List<PlayedMediaItem> {
        if (serverId.isNullOrBlank()) return history
        return history.filterNot { it.serverId == serverId }
    }
}

private val Context.dataStore by preferencesDataStore(name = "local_cast_prefs")

class SettingsRepository(private val context: Context) {

    companion object {
        val KEY_PORT = intPreferencesKey("server_port")
        val KEY_PASSWORD = stringPreferencesKey("server_password")
        val KEY_AUTH_TOKEN = stringPreferencesKey("auth_token")
        val KEY_SAVED_SERVER_HOST = stringPreferencesKey("saved_server_host")
        val KEY_SAVED_SERVER_PORT = intPreferencesKey("saved_server_port")
        val KEY_SAVED_SERVER_NAME = stringPreferencesKey("saved_server_name")
        val KEY_SAVED_SERVER_ID = stringPreferencesKey("saved_server_id")
        val KEY_DEVICE_ID = stringPreferencesKey("device_id")

        private const val INVALID_ANDROID_ID = "9774d56d682e549c"
        val KEY_DEVICE_NAME = stringPreferencesKey("device_name")

        val KEY_AUTO_FULLSCREEN = booleanPreferencesKey("auto_fullscreen")
        val KEY_PREFERRED_PLAYER = stringPreferencesKey("preferred_player") // "builtin" or "external"

        val KEY_LAST_PLAYED_ID = stringPreferencesKey("last_played_id")
        val KEY_LAST_PLAYED_TITLE = stringPreferencesKey("last_played_title")
        val KEY_LAST_PLAYED_URL = stringPreferencesKey("last_played_url")
        val KEY_LAST_PLAYED_POS = longPreferencesKey("last_played_pos")
        val KEY_LAST_PLAYED_DURATION = longPreferencesKey("last_played_duration")
        val KEY_LAST_PLAYED_MIME = stringPreferencesKey("last_played_mime")

        val KEY_PLAYED_MEDIA_HISTORY = stringPreferencesKey("played_media_history_json")

        val KEY_MEDIA_SCAN_DIR_PATH = stringPreferencesKey("media_scan_dir_path")
        val KEY_MEDIA_SCAN_DIR_NAME = stringPreferencesKey("media_scan_dir_name")
        val KEY_MEDIA_SCAN_DIR_URI = stringPreferencesKey("media_scan_dir_uri")
        val KEY_HAS_CONFIGURED_DIR = booleanPreferencesKey("has_configured_dir")
        val KEY_SCAN_VIDEOS = booleanPreferencesKey("scan_videos")
        val KEY_SCAN_AUDIOS = booleanPreferencesKey("scan_audios")
        val KEY_SCAN_PHOTOS = booleanPreferencesKey("scan_photos")
        val KEY_SCAN_DOCS = booleanPreferencesKey("scan_docs")

        const val DEFAULT_PORT = 8844
        const val DEFAULT_PASSWORD = "cast123"
        const val PLAYER_BUILTIN = "builtin"
        const val PLAYER_EXTERNAL = "external"
    }

    val serverPort: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_PORT] ?: DEFAULT_PORT
    }

    val serverPassword: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_PASSWORD] ?: DEFAULT_PASSWORD
    }

    val authToken: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_AUTH_TOKEN]
    }

    val savedServerHost: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_SAVED_SERVER_HOST]
    }

    val savedServerPort: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_SAVED_SERVER_PORT] ?: DEFAULT_PORT
    }

    val savedServerName: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_SAVED_SERVER_NAME]
    }

    val savedServerId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_SAVED_SERVER_ID]
    }

    suspend fun getServerPort(): Int = serverPort.first()
    suspend fun getServerPassword(): String = serverPassword.first()
    suspend fun getAuthToken(): String? = authToken.first()

    suspend fun saveServerPort(port: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_PORT] = port
        }
    }

    suspend fun saveServerPassword(password: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_PASSWORD] = password
        }
    }

    suspend fun saveAuthToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AUTH_TOKEN] = token
        }
    }

    suspend fun clearAuthToken() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_AUTH_TOKEN)
        }
    }

    suspend fun savePairedServer(
        host: String,
        port: Int,
        deviceName: String? = null,
        serverId: String? = null
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SAVED_SERVER_HOST] = host
            prefs[KEY_SAVED_SERVER_PORT] = port
            if (!deviceName.isNullOrBlank()) {
                prefs[KEY_SAVED_SERVER_NAME] = deviceName
            }
            if (!serverId.isNullOrBlank()) {
                prefs[KEY_SAVED_SERVER_ID] = serverId
            }
        }
    }

    suspend fun clearPairedServer() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_SAVED_SERVER_HOST)
            prefs.remove(KEY_SAVED_SERVER_PORT)
            prefs.remove(KEY_SAVED_SERVER_NAME)
            prefs.remove(KEY_SAVED_SERVER_ID)
        }
    }

    /**
     * Returns the device's `ANDROID_ID` when valid, falling back to a DataStore-persisted UUID
     * if `ANDROID_ID` is unavailable or matches the known emulator constant.
     */
    @SuppressLint("HardwareIds")
    suspend fun getOrCreateDeviceId(): String {
        val androidId = try {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        } catch (_: Exception) {
            null
        }
        if (!androidId.isNullOrBlank() && androidId != INVALID_ANDROID_ID) {
            return androidId
        }
        val current = context.dataStore.data.map { it[KEY_DEVICE_ID] }.first()
        if (!current.isNullOrBlank()) return current
        val newId = UUID.randomUUID().toString()
        context.dataStore.edit { it[KEY_DEVICE_ID] = newId }
        return newId
    }

    suspend fun getDeviceName(default: String): String {
        return context.dataStore.data.map { it[KEY_DEVICE_NAME] ?: default }.first()
    }

    val autoFullscreen: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_AUTO_FULLSCREEN] ?: true
    }

    val preferredPlayer: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_PREFERRED_PLAYER] ?: PLAYER_BUILTIN
    }

    val lastPlayedMedia: Flow<LastPlayedMedia?> = context.dataStore.data.map { prefs ->
        val id = prefs[KEY_LAST_PLAYED_ID]
        val title = prefs[KEY_LAST_PLAYED_TITLE]
        val url = prefs[KEY_LAST_PLAYED_URL]
        val pos = prefs[KEY_LAST_PLAYED_POS] ?: 0L
        val dur = prefs[KEY_LAST_PLAYED_DURATION] ?: 0L
        val mime = prefs[KEY_LAST_PLAYED_MIME] ?: "video/mp4"

        if (!id.isNullOrBlank() && !title.isNullOrBlank() && !url.isNullOrBlank()) {
            LastPlayedMedia(id, title, url, pos, dur, mime)
        } else {
            null
        }
    }

    suspend fun saveAutoFullscreen(enabled: Boolean) {
        context.dataStore.edit { it[KEY_AUTO_FULLSCREEN] = enabled }
    }

    suspend fun savePreferredPlayer(player: String) {
        context.dataStore.edit { it[KEY_PREFERRED_PLAYER] = player }
    }

    suspend fun savePlaybackProgress(item: PlayedMediaItem) {
        context.dataStore.edit { prefs ->
            // Save last played
            prefs[KEY_LAST_PLAYED_ID] = item.id
            prefs[KEY_LAST_PLAYED_TITLE] = item.title
            prefs[KEY_LAST_PLAYED_URL] = item.streamUrl
            prefs[KEY_LAST_PLAYED_POS] = item.positionMs
            prefs[KEY_LAST_PLAYED_DURATION] = item.durationMs
            prefs[KEY_LAST_PLAYED_MIME] = item.mimeType

            if (item.serverId.isBlank()) return@edit
            val currentList = decodeHistoryList(prefs[KEY_PLAYED_MEDIA_HISTORY])
            val updated = PlayedMediaHistoryHelper.upsert(currentList, item)
            prefs[KEY_PLAYED_MEDIA_HISTORY] = jsonHelper.encodeToString(updated)
        }
    }

    suspend fun saveLastPlayed(id: String, title: String, url: String, pos: Long, duration: Long, mime: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_PLAYED_ID] = id
            prefs[KEY_LAST_PLAYED_TITLE] = title
            prefs[KEY_LAST_PLAYED_URL] = url
            prefs[KEY_LAST_PLAYED_POS] = pos
            prefs[KEY_LAST_PLAYED_DURATION] = duration
            prefs[KEY_LAST_PLAYED_MIME] = mime
        }
    }

    suspend fun clearLastPlayed() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_LAST_PLAYED_ID)
            prefs.remove(KEY_LAST_PLAYED_TITLE)
            prefs.remove(KEY_LAST_PLAYED_URL)
            prefs.remove(KEY_LAST_PLAYED_POS)
            prefs.remove(KEY_LAST_PLAYED_DURATION)
            prefs.remove(KEY_LAST_PLAYED_MIME)
        }
    }

    private val jsonHelper = Json { ignoreUnknownKeys = true; isLenient = true }

    private fun decodeHistoryList(jsonStr: String?): List<PlayedMediaItem> {
        if (jsonStr.isNullOrBlank()) return emptyList()
        return try {
            jsonHelper.decodeFromString<List<PlayedMediaItem>>(jsonStr)
        } catch (_: Exception) {
            emptyList()
        }
    }

    val allPlayedMediaHistory: Flow<List<PlayedMediaItem>> = context.dataStore.data.map { prefs ->
        decodeHistoryList(prefs[KEY_PLAYED_MEDIA_HISTORY])
    }

    fun getPlayedMediaHistory(serverId: String?): Flow<List<PlayedMediaItem>> {
        return allPlayedMediaHistory.map { list ->
            PlayedMediaHistoryHelper.filterByServer(list, serverId)
        }
    }

    suspend fun savePlayedMediaItem(item: PlayedMediaItem) {
        if (item.serverId.isBlank()) return
        context.dataStore.edit { prefs ->
            val currentList = decodeHistoryList(prefs[KEY_PLAYED_MEDIA_HISTORY])
            val updated = PlayedMediaHistoryHelper.upsert(currentList, item)
            prefs[KEY_PLAYED_MEDIA_HISTORY] = jsonHelper.encodeToString(updated)
        }
    }

    suspend fun clearPlayedMediaHistory(serverId: String?) {
        if (serverId.isNullOrBlank()) return
        context.dataStore.edit { prefs ->
            val jsonStr = prefs[KEY_PLAYED_MEDIA_HISTORY] ?: return@edit
            val currentList = decodeHistoryList(jsonStr)
            val filtered = PlayedMediaHistoryHelper.clearByServer(currentList, serverId)
            if (filtered.isEmpty()) {
                prefs.remove(KEY_PLAYED_MEDIA_HISTORY)
            } else {
                prefs[KEY_PLAYED_MEDIA_HISTORY] = jsonHelper.encodeToString(filtered)
            }
        }
    }

    suspend fun removePlayedMediaItem(id: String, serverId: String?) {
        if (id.isBlank() || serverId.isNullOrBlank()) return
        context.dataStore.edit { prefs ->
            val currentList = decodeHistoryList(prefs[KEY_PLAYED_MEDIA_HISTORY])
            val updated = PlayedMediaHistoryHelper.removeItem(currentList, id, serverId)
            if (updated.isEmpty()) {
                prefs.remove(KEY_PLAYED_MEDIA_HISTORY)
            } else {
                prefs[KEY_PLAYED_MEDIA_HISTORY] = jsonHelper.encodeToString(updated)
            }
        }
    }

    suspend fun togglePinMediaItem(id: String, serverId: String?) {
        if (id.isBlank() || serverId.isNullOrBlank()) return
        context.dataStore.edit { prefs ->
            val currentList = decodeHistoryList(prefs[KEY_PLAYED_MEDIA_HISTORY])
            val updated = PlayedMediaHistoryHelper.togglePin(currentList, id, serverId)
            prefs[KEY_PLAYED_MEDIA_HISTORY] = jsonHelper.encodeToString(updated)
        }
    }

    suspend fun clearCompletedMediaHistory(serverId: String?) {
        if (serverId.isNullOrBlank()) return
        context.dataStore.edit { prefs ->
            val currentList = decodeHistoryList(prefs[KEY_PLAYED_MEDIA_HISTORY])
            val updated = PlayedMediaHistoryHelper.clearCompleted(currentList, serverId)
            if (updated.isEmpty()) {
                prefs.remove(KEY_PLAYED_MEDIA_HISTORY)
            } else {
                prefs[KEY_PLAYED_MEDIA_HISTORY] = jsonHelper.encodeToString(updated)
            }
        }
    }

    val mediaScanDirPath: Flow<String> = context.dataStore.data.map { it[KEY_MEDIA_SCAN_DIR_PATH] ?: "" }
    val mediaScanDirName: Flow<String> = context.dataStore.data.map { it[KEY_MEDIA_SCAN_DIR_NAME] ?: "Entire Device" }
    val mediaScanDirUri: Flow<String> = context.dataStore.data.map { it[KEY_MEDIA_SCAN_DIR_URI] ?: "" }
    val hasConfiguredDir: Flow<Boolean> = context.dataStore.data.map { it[KEY_HAS_CONFIGURED_DIR] ?: false }
    val scanVideos: Flow<Boolean> = context.dataStore.data.map { it[KEY_SCAN_VIDEOS] ?: true }
    val scanAudios: Flow<Boolean> = context.dataStore.data.map { it[KEY_SCAN_AUDIOS] ?: true }
    val scanPhotos: Flow<Boolean> = context.dataStore.data.map { it[KEY_SCAN_PHOTOS] ?: true }
    val scanDocs: Flow<Boolean> = context.dataStore.data.map { it[KEY_SCAN_DOCS] ?: true }

    suspend fun saveMediaScanDir(path: String, name: String, uri: String = "") {
        context.dataStore.edit { prefs ->
            prefs[KEY_MEDIA_SCAN_DIR_PATH] = path
            prefs[KEY_MEDIA_SCAN_DIR_NAME] = name
            prefs[KEY_MEDIA_SCAN_DIR_URI] = uri
            prefs[KEY_HAS_CONFIGURED_DIR] = true
        }
    }

    suspend fun saveScanPreferences(videos: Boolean, audios: Boolean, photos: Boolean, docs: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SCAN_VIDEOS] = videos
            prefs[KEY_SCAN_AUDIOS] = audios
            prefs[KEY_SCAN_PHOTOS] = photos
            prefs[KEY_SCAN_DOCS] = docs
            prefs[KEY_HAS_CONFIGURED_DIR] = true
        }
    }

    suspend fun setHasConfiguredDir(configured: Boolean) {
        context.dataStore.edit { it[KEY_HAS_CONFIGURED_DIR] = configured }
    }

    suspend fun saveDeviceName(name: String) {
        context.dataStore.edit { it[KEY_DEVICE_NAME] = name }
    }
}
