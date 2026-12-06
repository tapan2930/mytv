package pro.tapan.mytv.core.network.update

import java.util.Locale

data class SemVer(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val prerelease: List<String> = emptyList()
) : Comparable<SemVer> {
    override fun compareTo(other: SemVer): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)

        // Stable release has higher precedence than prerelease
        if (prerelease.isEmpty() && other.prerelease.isEmpty()) return 0
        if (prerelease.isEmpty()) return 1
        if (other.prerelease.isEmpty()) return -1

        val count = maxOf(prerelease.size, other.prerelease.size)
        for (i in 0 until count) {
            if (i >= prerelease.size) return -1
            if (i >= other.prerelease.size) return 1
            val a = prerelease[i]
            val b = other.prerelease[i]
            val aNum = a.toLongOrNull()
            val bNum = b.toLongOrNull()
            val cmp = when {
                aNum != null && bNum != null -> aNum.compareTo(bNum)
                aNum != null -> -1 // Numeric identifiers always have lower precedence than non-numeric
                bNum != null -> 1
                else -> a.compareTo(b)
            }
            if (cmp != 0) return cmp
        }
        return 0
    }
}

object AppVersionComparator {
    private val SEMVER_REGEX = Regex("""^[vV]?(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)(?:-([0-9A-Za-z.-]+))?(?:\+[0-9A-Za-z.-]+)?$""")
    private val BUILD_NUMBER_REGEX = Regex("""-b(\d+)\.apk$""", RegexOption.IGNORE_CASE)
    private val SHA256_LINE_REGEX = Regex("""^([0-9a-fA-F]{64})\s+\*?(.+)$""")
    private const val CI_VERSION_CODE_THRESHOLD = 1_000_000L

    fun parseSemVer(raw: String): SemVer? {
        val match = SEMVER_REGEX.matchEntire(raw.trim()) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minor = match.groupValues[2].toIntOrNull() ?: return null
        val patch = match.groupValues[3].toIntOrNull() ?: return null
        val pre = match.groupValues[4]
            .takeIf { it.isNotBlank() }
            ?.split('.')
            ?.filter { it.isNotEmpty() }
            ?: emptyList()
        return SemVer(major, minor, patch, pre)
    }

    fun extractBuildNumber(assetName: String): Long? {
        val match = BUILD_NUMBER_REGEX.find(assetName.trim()) ?: return null
        return match.groupValues[1].toLongOrNull()
    }

    fun isRemoteNewer(
        remoteTagOrVersion: String,
        remoteVersionCode: Long?,
        currentVersionName: String,
        currentVersionCode: Long
    ): Boolean {
        val remoteSemVer = parseSemVer(remoteTagOrVersion)
        val currentSemVer = parseSemVer(currentVersionName)

        if (remoteSemVer != null && currentSemVer != null) {
            val cmp = remoteSemVer.compareTo(currentSemVer)
            if (cmp != 0) return cmp > 0
            // Same SemVer: only treat a higher build code as newer when the installed app
            // already uses the CI monotonic versionCode scheme (>= 1_000_000).
            return remoteVersionCode != null &&
                currentVersionCode >= CI_VERSION_CODE_THRESHOLD &&
                remoteVersionCode > currentVersionCode
        }

        return remoteVersionCode != null && remoteVersionCode > currentVersionCode
    }

    fun parseSha256ForAsset(sha256SumsText: String, assetName: String): String? {
        sha256SumsText.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach
            val match = SHA256_LINE_REGEX.matchEntire(line) ?: return@forEach
            val digest = match.groupValues[1].lowercase(Locale.US)
            val fileName = match.groupValues[2].trim().substringAfterLast('/')
            if (fileName == assetName) {
                return digest
            }
        }
        return null
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }
}
