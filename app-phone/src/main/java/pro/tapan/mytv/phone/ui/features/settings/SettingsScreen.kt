package pro.tapan.mytv.phone.ui

import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import pro.tapan.mytv.core.model.InstallStatus
import pro.tapan.mytv.core.model.MediaItem
import pro.tapan.mytv.core.model.MediaType
import pro.tapan.mytv.core.model.PlaybackCommand
import pro.tapan.mytv.core.network.update.AppUpdateState
import pro.tapan.mytv.core.network.update.AppVersionComparator
import pro.tapan.mytv.phone.ui.theme.AccentBlue
import pro.tapan.mytv.phone.ui.theme.AccentCyan
import pro.tapan.mytv.phone.ui.theme.AccentGreen
import pro.tapan.mytv.phone.ui.theme.AccentPrimary
import pro.tapan.mytv.phone.ui.theme.AccentRed
import pro.tapan.mytv.phone.ui.theme.BrandGradient
import pro.tapan.mytv.phone.ui.theme.DarkBackground
import pro.tapan.mytv.phone.ui.theme.DarkSurface
import pro.tapan.mytv.phone.ui.theme.DarkSurfaceVariant
import pro.tapan.mytv.phone.ui.theme.TextPrimary
import pro.tapan.mytv.phone.ui.theme.TextSecondary
import java.io.File


@Composable
fun SettingsScreen(viewModel: PhoneMainViewModel) {
    val currentPort by viewModel.serverPort.collectAsState()
    val currentPassword by viewModel.serverPassword.collectAsState()
    val currentDirName by viewModel.mediaScanDirName.collectAsState("Entire Device")
    val currentDirPath by viewModel.mediaScanDirPath.collectAsState("")
    val doVideos by viewModel.scanVideos.collectAsState(true)
    val doAudios by viewModel.scanAudios.collectAsState(true)
    val doPhotos by viewModel.scanPhotos.collectAsState(true)
    val doDocs by viewModel.scanDocs.collectAsState(true)
    val updateState by viewModel.appUpdateState.collectAsState()
    val installedVersion = viewModel.installedAppVersion
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var portText by remember(currentPort) { mutableStateOf(currentPort.toString()) }
    var passwordText by remember(currentPassword) { mutableStateOf(currentPassword) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Media Library Settings Card
        Text("Media Library & Scanning", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Folder, contentDescription = null, tint = AccentPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Current Scan Directory:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentDirName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentCyan
                )
                if (currentDirPath.isNotBlank()) {
                    Text(
                        text = currentDirPath,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Enabled Categories:", fontSize = 13.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                val enabledCategories = buildList {
                    if (doVideos) add("Videos")
                    if (doAudios) add("Music")
                    if (doPhotos) add("Photos")
                    if (doDocs) add("Documents")
                }
                Text(
                    text = if (enabledCategories.isEmpty()) "None selected" else enabledCategories.joinToString(" • "),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = AccentGreen
                )

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.openDirectoryConfigDialog() },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Change Folder & Media Types")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Server & Security Settings
        Text("Server & Security Settings", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = portText,
            onValueChange = { portText = it },
            label = { Text("Server Port (persists)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = passwordText,
            onValueChange = { passwordText = it },
            label = { Text("Pairing Password / PIN (persists)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val p = portText.toIntOrNull() ?: 8844
                viewModel.saveServerSettings(p, passwordText)
            },
            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save & Persist Settings")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // App Updates Section
        Text("App Updates", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "My TV Server",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                    Surface(
                        color = DarkSurfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "v${installedVersion.versionName} (Build ${installedVersion.versionCode})",
                            fontSize = 12.sp,
                            color = AccentCyan,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (val state = updateState) {
                    AppUpdateState.Idle -> {
                        Text(
                            text = "Check GitHub Releases for the latest server update.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    AppUpdateState.Checking -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = AccentCyan
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Checking for updates...", fontSize = 13.sp, color = AccentCyan)
                        }
                    }
                    is AppUpdateState.UpToDate -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = AccentGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "You're up to date (v${state.currentVersionName}).",
                                fontSize = 13.sp,
                                color = AccentGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    is AppUpdateState.NoReleasesFound -> {
                        Text(
                            text = "No published releases found on GitHub yet.",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                    is AppUpdateState.UpdateAvailable -> {
                        Text(
                            text = "New version ${state.update.tagName} is available (${AppVersionComparator.formatFileSize(state.update.sizeBytes)}).",
                            fontSize = 13.sp,
                            color = AccentCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    is AppUpdateState.Downloading -> {
                        val pct = (state.progress * 100).toInt()
                        Text(
                            text = "Downloading ${state.update.tagName} • $pct% (${AppVersionComparator.formatFileSize(state.downloadedBytes)} / ${AppVersionComparator.formatFileSize(state.totalBytes)})",
                            fontSize = 12.sp,
                            color = AccentCyan
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = AccentCyan,
                            trackColor = DarkSurfaceVariant
                        )
                    }
                    is AppUpdateState.Verifying -> {
                        Text(
                            text = "Verifying package checksum...",
                            fontSize = 12.sp,
                            color = AccentCyan
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = AccentCyan,
                            trackColor = DarkSurfaceVariant
                        )
                    }
                    is AppUpdateState.ReadyToInstall -> {
                        Text(
                            text = "Update ${state.update.tagName} is downloaded and verified.",
                            fontSize = 13.sp,
                            color = AccentGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    is AppUpdateState.Error -> {
                        Text(
                            text = state.message,
                            fontSize = 12.sp,
                            color = AccentRed
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (val state = updateState) {
                    is AppUpdateState.Downloading, is AppUpdateState.Verifying -> {
                        OutlinedButton(
                            onClick = { viewModel.dismissAppUpdate() },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cancel Download", color = TextPrimary)
                        }
                    }
                    is AppUpdateState.ReadyToInstall -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.installReadyAppUpdate() },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (state.needsUnknownSourcePermission) "Allow & Install" else "Install Update",
                                    color = DarkBackground,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = { viewModel.checkForAppUpdate() },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Recheck", color = TextPrimary)
                            }
                        }
                    }
                    else -> {
                        Button(
                            onClick = { viewModel.checkForAppUpdate() },
                            enabled = updateState !is AppUpdateState.Checking,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (updateState is AppUpdateState.Checking) "Checking..." else "Check for Updates")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Local Wi-Fi Security Notice", fontWeight = FontWeight.Bold, color = AccentCyan)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Data transfers occur directly over your Wi-Fi router. No files or media are ever uploaded to cloud servers. The password above prevents unauthorized devices on your network from connecting.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }

    PhoneUpdatePromptDialog(
        updateState = updateState,
        onDownload = { viewModel.downloadAppUpdate(it) },
        onInstall = { viewModel.installReadyAppUpdate() },
        onDismiss = { viewModel.dismissAppUpdate() }
    )
}

@Composable
private fun PhoneUpdatePromptDialog(
    updateState: AppUpdateState,
    onDownload: (pro.tapan.mytv.core.network.update.AppUpdateInfo) -> Unit,
    onInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    when (updateState) {
        is AppUpdateState.UpdateAvailable -> {
            val update = updateState.update
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = DarkSurface,
                title = {
                    Text(
                        text = "Update Available (${update.tagName})",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "Installed: v${updateState.currentVersionName}  •  New: ${update.tagName}",
                            fontSize = 13.sp,
                            color = AccentCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (update.sizeBytes > 0L) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Download size: ${AppVersionComparator.formatFileSize(update.sizeBytes)}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        if (update.releaseNotes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "What's New",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = update.releaseNotes,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onDownload(update) },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                    ) {
                        Text("Download Update")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Later", color = TextSecondary)
                    }
                }
            )
        }
        is AppUpdateState.Downloading -> {
            val pct = (updateState.progress * 100).toInt()
            AlertDialog(
                onDismissRequest = {},
                containerColor = DarkSurface,
                title = {
                    Text(
                        text = "Downloading ${updateState.update.tagName}",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        LinearProgressIndicator(
                            progress = { updateState.progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = AccentCyan,
                            trackColor = DarkSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "$pct% • ${AppVersionComparator.formatFileSize(updateState.downloadedBytes)} / ${AppVersionComparator.formatFileSize(updateState.totalBytes)}",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = AccentRed)
                    }
                }
            )
        }
        is AppUpdateState.Verifying -> {
            AlertDialog(
                onDismissRequest = {},
                containerColor = DarkSurface,
                title = {
                    Text(
                        text = "Verifying Update",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = AccentCyan,
                            trackColor = DarkSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Checking APK integrity and signature...",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = AccentRed)
                    }
                }
            )
        }
        is AppUpdateState.ReadyToInstall -> {
            val needsPermission = updateState.needsUnknownSourcePermission
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = DarkSurface,
                title = {
                    Text(
                        text = if (needsPermission) "Allow App Updates" else "Update Ready to Install",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = if (needsPermission) {
                            "${updateState.update.tagName} has been downloaded and verified. Enable 'Allow from this source' in Settings to install the update."
                        } else {
                            "${updateState.update.tagName} has been downloaded and verified. Tap Install Now to update My TV Server."
                        },
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onInstall,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
                    ) {
                        Text(
                            text = if (needsPermission) "Open Settings" else "Install Now",
                            color = DarkBackground,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Later", color = TextSecondary)
                    }
                }
            )
        }
        else -> Unit
    }
}
