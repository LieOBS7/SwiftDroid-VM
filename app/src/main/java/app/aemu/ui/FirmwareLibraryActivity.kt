package app.aemu.ui

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.aemu.AppPrefs
import app.aemu.R
import app.aemu.data.RomRepository
import java.io.File
import java.util.Locale

/**
 * 固件库（全屏）：在线下载 MIUI 官方 ROM + 自己导入本地文件。
 * 从主页右下角"+"菜单的"固件库"入口进入。
 */
class FirmwareLibraryActivity : ComponentActivity() {
    override fun attachBaseContext(base: Context) = super.attachBaseContext(AppPrefs.wrap(base))

    private val model: LibraryModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { AemuTheme { FirmwareLibraryScreen(model = model, onBack = ::finish) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirmwareLibraryScreen(model: LibraryModel, onBack: () -> Unit) {
    var tab by remember { mutableStateOf(0) } // 0 在线下载, 1 自己导入
    val imp by model.import.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.lib_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
            )
        },
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            SecondaryTabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 },
                    text = { Text(stringResource(R.string.fwlib_online)) },
                    icon = { Icon(Icons.Rounded.Download, null) })
                Tab(selected = tab == 1, onClick = { tab = 1 },
                    text = { Text(stringResource(R.string.fwlib_local)) },
                    icon = { Icon(Icons.Rounded.FileOpen, null) })
            }
            if (tab == 0) {
                OnlineTab(model = model, onDownloaded = { tab = 1 })
            } else {
                LocalTab(model = model)
            }

            // 导入进行中/完成时给个全局提示条（在线下载触发的导入会切到"自己导入"页显示）
            if (tab == 1 && (imp.active || imp.error != null || imp.done != null)) {
                // 进度卡片已在 LocalTab 内展示
            }
        }
    }
}

/* ---------------- 在线下载 ---------------- */

private sealed interface DevicesState {
    data object Loading : DevicesState
    data class Ready(val groups: List<RomRepository.Group>) : DevicesState
    data class Error(val msg: String) : DevicesState
}

private sealed interface RomsState {
    data object Idle : RomsState
    data object Loading : RomsState
    data class Ready(val roms: List<RomRepository.Rom>) : RomsState
    data class Error(val msg: String) : RomsState
}

private data class DownloadState(val rom: RomRepository.Rom, val downloaded: Long, val total: Long)

@Composable
private fun OnlineTab(model: LibraryModel, onDownloaded: () -> Unit) {
    val ctx = LocalContext.current
    var devices by remember { mutableStateOf<DevicesState>(DevicesState.Loading) }
    var selectedDevice by remember { mutableStateOf<RomRepository.Device?>(null) }
    var roms by remember { mutableStateOf<RomsState>(RomsState.Idle) }
    var downloading by remember { mutableStateOf<DownloadState?>(null) }
    var confirmRom by remember { mutableStateOf<RomRepository.Rom?>(null) }

    fun loadDevices() {
        devices = DevicesState.Loading
        Thread {
            val r = runCatching { RomRepository.loadDevices() }
            devices = r.getOrNull()?.let { DevicesState.Ready(it) }
                ?: DevicesState.Error(r.exceptionOrNull()?.message ?: "error")
        }.apply { isDaemon = true }.start()
    }
    LaunchedEffect(Unit) { loadDevices() }

    fun loadRoms(d: RomRepository.Device) {
        selectedDevice = d
        roms = RomsState.Loading
        Thread {
            val r = runCatching { RomRepository.loadRoms(d.code) }
            roms = r.getOrNull()?.let { RomsState.Ready(it) }
                ?: RomsState.Error(r.exceptionOrNull()?.message ?: "error")
        }.apply { isDaemon = true }.start()
    }

    fun startDownload(rom: RomRepository.Rom) {
        confirmRom = null
        val safe = rom.fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val target = File(ctx.getExternalFilesDir(null) ?: ctx.cacheDir, "downloads/$safe")
        downloading = DownloadState(rom, 0, 0)
        Thread {
            try {
                RomRepository.download(rom.url, target,
                    onProgress = { d, t -> downloading = DownloadState(rom, d, t) },
                    checkCancelled = { false })
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    downloading = null
                    // 下载完成 → 用 LibraryModel 自动导入（Activity 作用域，不会被取消）
                    val contentUri = androidx.core.content.FileProvider.getUriForFile(
                        ctx, "${ctx.packageName}.provider", target)
                    model.import(contentUri)
                    onDownloaded()
                }
            } catch (t: Throwable) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    downloading = null
                    Toast.makeText(ctx, ctx.getString(R.string.fwlib_download_fail, t.message ?: ""), Toast.LENGTH_LONG).show()
                }
            }
        }.apply { isDaemon = true }.start()
    }

    Column(Modifier.fillMaxSize()) {
        downloading?.let { d ->
            Card(
                Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(d.rom.fileName, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    val pct = if (d.total > 0) d.downloaded.toFloat() / d.total else 0f
                    LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth())
                    Text(
                        if (d.total > 0) "${(pct * 100).toInt()}% · ${fmtSize(d.downloaded)} / ${fmtSize(d.total)}"
                        else fmtSize(d.downloaded),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        val device = selectedDevice
        if (device == null) {
            when (val s = devices) {
                is DevicesState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                is DevicesState.Error -> ErrorView(s.msg) { loadDevices() }
                is DevicesState.Ready -> LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(s.groups) { g ->
                        Text(g.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                        for (d in g.devices) {
                            Card(
                                Modifier.fillMaxWidth().clickable { loadRoms(d) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            ) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Android, null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(d.nameZh, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                        Text(d.code, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text(stringResource(R.string.fwlib_source), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp), textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedDevice = null; roms = RomsState.Idle }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back))
                }
                Column {
                    Text(device.nameZh, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.fwlib_rom_count,
                        if (roms is RomsState.Ready) (roms as RomsState.Ready).roms.size else 0),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            when (val s = roms) {
                is RomsState.Idle -> {}
                is RomsState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                is RomsState.Error -> ErrorView(s.msg) { loadRoms(device) }
                is RomsState.Ready -> LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(s.roms) { rom ->
                        Card(
                            Modifier.fillMaxWidth().clickable { confirmRom = rom },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${rom.bigver} · ${rom.miui}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    Text("${rom.branch} · Android ${rom.android}${if (rom.release.isNotEmpty()) " · ${rom.release}" else ""}",
                                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(rom.fileName, style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(Icons.Rounded.Download, null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    confirmRom?.let { rom ->
        AlertDialog(
            onDismissRequest = { confirmRom = null },
            title = { Text(stringResource(R.string.fwlib_download_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${rom.bigver} · ${rom.miui} · Android ${rom.android}")
                    Text(rom.fileName, style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.fwlib_download_hint), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { TextButton(onClick = { startDownload(rom) }) { Text(stringResource(R.string.fwlib_download)) } },
            dismissButton = { TextButton(onClick = { confirmRom = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

/* ---------------- 自己导入 ---------------- */

@Composable
private fun LocalTab(model: LibraryModel) {
    val imp by model.import.collectAsState()
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { model.import(it) } }

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            Modifier.fillMaxWidth().clickable { pick.launch(arrayOf("*/*")) },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Rounded.FileOpen, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(stringResource(R.string.add_import), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(stringResource(R.string.add_import_sub), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        if (imp.active || imp.error != null || imp.done != null) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(imp.file, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (imp.active) {
                        if (imp.progress >= 0) LinearProgressIndicator(progress = { imp.progress }, modifier = Modifier.fillMaxWidth())
                        else LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(imp.step, style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { model.cancelImport() }) { Text(stringResource(R.string.cancel)) }
                    }
                    imp.error?.let {
                        Text(stringResource(R.string.fwlib_import_fail, it), color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { model.dismissImport() }) { Text(stringResource(R.string.close)) }
                    }
                    imp.done?.let {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(it.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                        TextButton(onClick = { model.dismissImport() }) { Text(stringResource(R.string.close)) }
                    }
                }
            }
        }

        Text(stringResource(R.string.fwlib_local_hint), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Start)
    }
}

@Composable
private fun ErrorView(msg: String, retry: () -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(msg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp))
        TextButton(onClick = retry) {
            Icon(Icons.Rounded.Refresh, null); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.retry))
        }
    }
}

private fun fmtSize(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB")
    var v = bytes.toDouble(); var i = 0
    while (v >= 1024 && i < units.lastIndex) { v /= 1024; i++ }
    return String.format(Locale.getDefault(), "%.1f %s", v, units[i])
}
