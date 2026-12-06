package com.localcast.core.network.update

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class AppRole(val assetPrefix: String, val displayName: String) {
    SERVER(assetPrefix = "localcast-server-", displayName = "My TV Server (Phone)"),
    CLIENT(assetPrefix = "localcast-client-", displayName = "My TV Client (TV)")
}

@Serializable
data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String,
    val name: String = "",
    val body: String = "",
    val prerelease: Boolean = false,
    val draft: Boolean = false,
    @SerialName("published_at") val publishedAt: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    val assets: List<GitHubAssetDto> = emptyList()
)

@Serializable
data class GitHubAssetDto(
    val name: String,
    @SerialName("browser_download_url") val browserDownloadUrl: String,
    val size: Long = 0L,
    @SerialName("content_type") val contentType: String = ""
)

data class AppUpdateInfo(
    val versionName: String,
    val versionCode: Long,
    val tagName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val assetName: String,
    val sizeBytes: Long,
    val expectedSha256: String? = null,
    val publishedAt: String = "",
    val htmlUrl: String = ""
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val update: AppUpdateInfo) : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data object NoReleasesFound : UpdateCheckResult
}

sealed interface AppUpdateState {
    data object Idle : AppUpdateState
    data object Checking : AppUpdateState
    data class UpToDate(
        val currentVersionName: String,
        val currentVersionCode: Long
    ) : AppUpdateState
    data class NoReleasesFound(
        val currentVersionName: String,
        val currentVersionCode: Long
    ) : AppUpdateState
    data class UpdateAvailable(
        val update: AppUpdateInfo,
        val currentVersionName: String,
        val currentVersionCode: Long
    ) : AppUpdateState
    data class Downloading(
        val update: AppUpdateInfo,
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : AppUpdateState
    data class Verifying(val update: AppUpdateInfo) : AppUpdateState
    data class ReadyToInstall(
        val update: AppUpdateInfo,
        val apkFilePath: String,
        val needsUnknownSourcePermission: Boolean
    ) : AppUpdateState
    data class Error(val message: String) : AppUpdateState
}
