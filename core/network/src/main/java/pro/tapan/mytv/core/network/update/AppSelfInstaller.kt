package pro.tapan.mytv.core.network.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File

data class InstalledAppVersion(
    val versionName: String,
    val versionCode: Long
)

object AppSelfInstaller {

    fun getUpdateCacheDir(context: Context): File =
        File(context.cacheDir, "app_updates")

    fun getInstalledVersion(context: Context): InstalledAppVersion {
        return try {
            val pi = context.packageManager.getPackageInfo(context.packageName, 0)
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pi.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pi.versionCode.toLong()
            }
            InstalledAppVersion(
                versionName = pi.versionName?.takeIf { it.isNotBlank() } ?: "0.0.0",
                versionCode = code
            )
        } catch (_: Exception) {
            InstalledAppVersion(versionName = "0.0.0", versionCode = 0L)
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun createUnknownSourcesSettingsIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return if (intent.resolveActivity(context.packageManager) != null) intent else null
    }

    fun validateDownloadedApk(context: Context, apkFile: File): Result<InstalledAppVersion> {
        if (!apkFile.exists() || apkFile.length() == 0L) {
            return Result.failure(IllegalStateException("Downloaded APK file is missing or empty."))
        }
        val pi = context.packageManager.getPackageArchiveInfo(apkFile.absolutePath, 0)
            ?: return Result.failure(IllegalStateException("Downloaded file is not a valid Android package."))

        if (pi.packageName != context.packageName) {
            return Result.failure(
                IllegalStateException("APK package (${pi.packageName}) does not match this app (${context.packageName}).")
            )
        }

        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pi.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            pi.versionCode.toLong()
        }
        val name = pi.versionName ?: ""
        return Result.success(InstalledAppVersion(versionName = name, versionCode = code))
    }

    fun launchSystemInstallPrompt(context: Context, apkFile: File): Result<Unit> {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
