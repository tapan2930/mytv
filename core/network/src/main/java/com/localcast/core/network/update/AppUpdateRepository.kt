package com.localcast.core.network.update

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentLength
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

class AppUpdateRepository(
    private val owner: String = DEFAULT_OWNER,
    private val repo: String = DEFAULT_REPO,
    providedHttpClient: HttpClient? = null
) {
    companion object {
        const val DEFAULT_OWNER = "tapan2930"
        const val DEFAULT_REPO = "mytv"
        private const val SHA256_SUMS_ASSET = "SHA256SUMS.txt"
        private const val USER_AGENT = "LocalCast-Android-Updater"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val ownsHttpClient = providedHttpClient == null
    private val httpClient: HttpClient = providedHttpClient ?: HttpClient(CIO) {
        followRedirects = true
        install(ContentNegotiation) {
            json(json)
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 15_000L
            socketTimeoutMillis = 30_000L
            requestTimeoutMillis = HttpTimeoutConfig.INFINITE_TIMEOUT_MS
        }
    }

    suspend fun checkForUpdate(
        role: AppRole,
        currentVersionName: String,
        currentVersionCode: Long
    ): Result<UpdateCheckResult> = withContext(Dispatchers.IO) {
        try {
            val apiUrl = "https://api.github.com/repos/$owner/$repo/releases/latest"
            val response = httpClient.get(apiUrl) {
                header(HttpHeaders.Accept, "application/vnd.github+json")
                header(HttpHeaders.UserAgent, USER_AGENT)
                timeout { requestTimeoutMillis = 15_000L }
            }

            if (response.status == HttpStatusCode.NotFound) {
                return@withContext Result.success(UpdateCheckResult.NoReleasesFound)
            }
            if (!response.status.isSuccess()) {
                return@withContext Result.failure(
                    IllegalStateException("Update check failed (HTTP ${response.status.value})")
                )
            }

            val release = json.decodeFromString<GitHubReleaseDto>(response.bodyAsText())
            if (release.draft) {
                return@withContext Result.success(UpdateCheckResult.NoReleasesFound)
            }

            val apkAsset = release.assets.firstOrNull {
                it.name.startsWith(role.assetPrefix) && it.name.endsWith(".apk", ignoreCase = true)
            } ?: return@withContext Result.failure(
                IllegalStateException("No ${role.displayName} APK found in release ${release.tagName}")
            )

            val remoteVersionName = release.tagName.removePrefix("v").removePrefix("V")
            val remoteVersionCode = AppVersionComparator.extractBuildNumber(apkAsset.name) ?: 0L

            if (!AppVersionComparator.isRemoteNewer(
                    remoteTagOrVersion = release.tagName,
                    remoteVersionCode = remoteVersionCode.takeIf { it > 0L },
                    currentVersionName = currentVersionName,
                    currentVersionCode = currentVersionCode
                )
            ) {
                return@withContext Result.success(UpdateCheckResult.UpToDate)
            }

            val expectedSha256 = fetchExpectedSha256(release, apkAsset.name)

            val updateInfo = AppUpdateInfo(
                versionName = remoteVersionName,
                versionCode = remoteVersionCode,
                tagName = release.tagName,
                releaseTitle = release.name.ifBlank { "LocalCast ${release.tagName}" },
                releaseNotes = release.body.trim(),
                downloadUrl = apkAsset.browserDownloadUrl,
                assetName = apkAsset.name,
                sizeBytes = apkAsset.size,
                expectedSha256 = expectedSha256,
                publishedAt = release.publishedAt,
                htmlUrl = release.htmlUrl
            )
            Result.success(UpdateCheckResult.UpdateAvailable(updateInfo))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun fetchExpectedSha256(release: GitHubReleaseDto, assetName: String): String? {
        val sumsAsset = release.assets.firstOrNull { it.name.equals(SHA256_SUMS_ASSET, ignoreCase = true) }
            ?: return null
        return try {
            val response = httpClient.get(sumsAsset.browserDownloadUrl) {
                header(HttpHeaders.UserAgent, USER_AGENT)
                timeout { requestTimeoutMillis = 10_000L }
            }
            if (!response.status.isSuccess()) return null
            AppVersionComparator.parseSha256ForAsset(response.bodyAsText(), assetName)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun downloadUpdate(
        update: AppUpdateInfo,
        targetDir: File,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
        onVerifying: () -> Unit = {}
    ): Result<File> = withContext(Dispatchers.IO) {
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }
        // Remove previous update files so stale APKs do not accumulate in cache
        targetDir.listFiles()?.forEach { existing ->
            if (existing.isFile) {
                existing.delete()
            }
        }

        val targetFile = File(targetDir, update.assetName)
        val tempFile = File(targetDir, "${update.assetName}.${System.currentTimeMillis()}.tmp")

        try {
            httpClient.prepareGet(update.downloadUrl) {
                header(HttpHeaders.UserAgent, USER_AGENT)
                timeout { requestTimeoutMillis = HttpTimeoutConfig.INFINITE_TIMEOUT_MS }
            }.execute { response ->
                if (!response.status.isSuccess()) {
                    throw IllegalStateException("Download failed (HTTP ${response.status.value})")
                }

                val totalBytes = response.contentLength()?.takeIf { it > 0L } ?: update.sizeBytes
                val digest = MessageDigest.getInstance("SHA-256")
                val buffer = ByteArray(16 * 1024)
                var downloaded = 0L
                var lastEmitTime = 0L

                response.bodyAsChannel().toInputStream().use { input ->
                    FileOutputStream(tempFile).use { fos ->
                        var read = input.read(buffer)
                        while (read != -1) {
                            fos.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            downloaded += read

                            val now = System.currentTimeMillis()
                            if (now - lastEmitTime >= 150L) {
                                lastEmitTime = now
                                onProgress(downloaded, totalBytes)
                            }
                            read = input.read(buffer)
                        }
                        fos.flush()
                    }
                }
                onProgress(downloaded, totalBytes.coerceAtLeast(downloaded))

                onVerifying()
                val actualSha256 = digest.digest().joinToString("") { "%02x".format(it) }
                val expected = update.expectedSha256
                if (!expected.isNullOrBlank() && !expected.equals(actualSha256, ignoreCase = true)) {
                    tempFile.delete()
                    throw IllegalStateException("Downloaded APK checksum verification failed.")
                }
            }

            if (targetFile.exists()) {
                targetFile.delete()
            }
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            Result.success(targetFile)
        } catch (e: CancellationException) {
            try { tempFile.delete() } catch (_: Exception) {}
            throw e
        } catch (e: Exception) {
            try { tempFile.delete() } catch (_: Exception) {}
            Result.failure(e)
        }
    }

    fun close() {
        if (ownsHttpClient) {
            try {
                httpClient.close()
            } catch (_: Exception) {}
        }
    }
}
