package pro.tapan.mytv.core.network.update

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class AppUpdateController(
    private val context: Context,
    private val role: AppRole,
    private val scope: CoroutineScope,
    private val repository: AppUpdateRepository = AppUpdateRepository(),
    private val installInvoker: (File) -> Result<Unit> = { file ->
        AppSelfInstaller.launchSystemInstallPrompt(context, file)
    }
) {
    val installedVersion: InstalledAppVersion = AppSelfInstaller.getInstalledVersion(context)

    private val _updateState = MutableStateFlow<AppUpdateState>(AppUpdateState.Idle)
    val updateState: StateFlow<AppUpdateState> = _updateState.asStateFlow()

    private var activeJob: Job? = null
    private var pendingAutoInstallAfterPermission = false

    fun checkForUpdate() {
        val current = _updateState.value
        if (current is AppUpdateState.Checking ||
            current is AppUpdateState.Downloading ||
            current is AppUpdateState.Verifying
        ) {
            return
        }

        pendingAutoInstallAfterPermission = false
        activeJob?.cancel()
        activeJob = scope.launch {
            _updateState.value = AppUpdateState.Checking
            val result = repository.checkForUpdate(
                role = role,
                currentVersionName = installedVersion.versionName,
                currentVersionCode = installedVersion.versionCode
            )
            result.onSuccess { checkResult ->
                _updateState.value = when (checkResult) {
                    is UpdateCheckResult.UpdateAvailable -> AppUpdateState.UpdateAvailable(
                        update = checkResult.update,
                        currentVersionName = installedVersion.versionName,
                        currentVersionCode = installedVersion.versionCode
                    )
                    UpdateCheckResult.UpToDate -> AppUpdateState.UpToDate(
                        currentVersionName = installedVersion.versionName,
                        currentVersionCode = installedVersion.versionCode
                    )
                    UpdateCheckResult.NoReleasesFound -> AppUpdateState.NoReleasesFound(
                        currentVersionName = installedVersion.versionName,
                        currentVersionCode = installedVersion.versionCode
                    )
                }
            }.onFailure { error ->
                _updateState.value = AppUpdateState.Error(
                    error.localizedMessage ?: "Unable to check for updates."
                )
            }
        }
    }

    fun downloadUpdate(update: AppUpdateInfo) {
        val current = _updateState.value
        if (current is AppUpdateState.Downloading || current is AppUpdateState.Verifying) {
            return
        }

        pendingAutoInstallAfterPermission = false
        activeJob?.cancel()
        activeJob = scope.launch {
            _updateState.value = AppUpdateState.Downloading(
                update = update,
                progress = 0f,
                downloadedBytes = 0L,
                totalBytes = update.sizeBytes
            )

            val result = repository.downloadUpdate(
                update = update,
                targetDir = AppSelfInstaller.getUpdateCacheDir(context),
                onProgress = { downloaded, total ->
                    val progress = if (total > 0L) {
                        (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    _updateState.value = AppUpdateState.Downloading(
                        update = update,
                        progress = progress,
                        downloadedBytes = downloaded,
                        totalBytes = total
                    )
                },
                onVerifying = {
                    _updateState.value = AppUpdateState.Verifying(update)
                }
            )

            result.onSuccess { apkFile ->
                val validation = AppSelfInstaller.validateDownloadedApk(context, apkFile)
                validation.onSuccess { apkInfo ->
                    if (apkInfo.versionCode > 0L &&
                        installedVersion.versionCode > 0L &&
                        apkInfo.versionCode < installedVersion.versionCode
                    ) {
                        apkFile.delete()
                        _updateState.value = AppUpdateState.Error(
                            "Update package (Build ${apkInfo.versionCode}) is older than installed Build ${installedVersion.versionCode}."
                        )
                        return@onSuccess
                    }

                    val canInstall = AppSelfInstaller.canRequestPackageInstalls(context)
                    val settingsIntent = if (!canInstall) {
                        AppSelfInstaller.createUnknownSourcesSettingsIntent(context)
                    } else {
                        null
                    }
                    val needsPermission = !canInstall && settingsIntent != null

                    _updateState.value = AppUpdateState.ReadyToInstall(
                        update = update,
                        apkFilePath = apkFile.absolutePath,
                        needsUnknownSourcePermission = needsPermission
                    )

                    if (!needsPermission) {
                        installInvoker(apkFile).onFailure { err ->
                            _updateState.value = AppUpdateState.Error(
                                err.localizedMessage ?: "Failed to launch installer prompt."
                            )
                        }
                    }
                }.onFailure { err ->
                    apkFile.delete()
                    _updateState.value = AppUpdateState.Error(
                        err.localizedMessage ?: "Downloaded APK is invalid."
                    )
                }
            }.onFailure { error ->
                if (error !is CancellationException) {
                    _updateState.value = AppUpdateState.Error(
                        error.localizedMessage ?: "Failed to download update."
                    )
                }
            }
        }
    }

    fun installReadyUpdate() {
        val state = _updateState.value as? AppUpdateState.ReadyToInstall ?: return
        val apkFile = File(state.apkFilePath)
        if (!apkFile.exists()) {
            _updateState.value = AppUpdateState.Error("Downloaded update file is no longer available.")
            return
        }

        val canInstall = AppSelfInstaller.canRequestPackageInstalls(context)
        val settingsIntent = if (!canInstall) {
            AppSelfInstaller.createUnknownSourcesSettingsIntent(context)
        } else {
            null
        }

        if (!canInstall && settingsIntent != null) {
            pendingAutoInstallAfterPermission = true
            _updateState.value = state.copy(needsUnknownSourcePermission = true)
            try {
                context.startActivity(settingsIntent)
            } catch (e: Exception) {
                pendingAutoInstallAfterPermission = false
                _updateState.value = AppUpdateState.Error(
                    e.localizedMessage ?: "Unable to open install permission settings."
                )
            }
            return
        }

        pendingAutoInstallAfterPermission = false
        _updateState.value = state.copy(needsUnknownSourcePermission = false)
        installInvoker(apkFile).onFailure { err ->
            _updateState.value = AppUpdateState.Error(
                err.localizedMessage ?: "Failed to open update installer."
            )
        }
    }

    fun onAppResumed() {
        val state = _updateState.value as? AppUpdateState.ReadyToInstall ?: return
        val canInstall = AppSelfInstaller.canRequestPackageInstalls(context)
        val settingsIntent = if (!canInstall) {
            AppSelfInstaller.createUnknownSourcesSettingsIntent(context)
        } else {
            null
        }
        val needsPermission = !canInstall && settingsIntent != null
        _updateState.value = state.copy(needsUnknownSourcePermission = needsPermission)

        if (pendingAutoInstallAfterPermission && !needsPermission) {
            pendingAutoInstallAfterPermission = false
            installReadyUpdate()
        }
    }

    fun cancelOrDismiss() {
        pendingAutoInstallAfterPermission = false
        activeJob?.cancel()
        activeJob = null
        _updateState.value = AppUpdateState.Idle
    }

    fun close() {
        activeJob?.cancel()
        repository.close()
    }
}
