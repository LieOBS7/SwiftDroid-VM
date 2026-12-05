package app.aemu.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.aemu.R
import app.aemu.ui.hypericon.MiuixIcons
import app.aemu.ui.hypericon.icons.AppSettings
import app.aemu.ui.hypericon.icons.HomeScreen
import app.aemu.ui.hypericon.icons.Link
import app.aemu.ui.hypericon.icons.MemoryFunction
import kotlinx.coroutines.launch

private data class Page(
    val icon: ImageVector,
    val hyperSymbol: app.aemu.ui.hypericon.VariableSymbol,
    val title: String,
    val body: String,
)

/**
 * First-run onboarding for SwiftDroid VM. Glacier gradient, Material 3
 * expressive shapes and light typography (inherited from [SwiftTheme]).
 */
@Composable
fun Onboarding(onFinished: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val H = app.aemu.ui.hypericon.MiuixIcons.Symbol
    val pages = listOf(
        Page(Icons.Rounded.Android, H.AppSettings, stringResource(R.string.onb_welcome_title), stringResource(R.string.onb_welcome_body)),
        Page(Icons.Rounded.Memory, H.MemoryFunction, stringResource(R.string.onb_arch_title), stringResource(R.string.onb_arch_body)),
        Page(Icons.Rounded.Palette, H.HomeScreen, stringResource(R.string.onb_style_title), stringResource(R.string.onb_style_body)),
        Page(Icons.Rounded.FolderOpen, H.Link, stringResource(R.string.onb_permission_title), stringResource(R.string.onb_permission_body)),
    )
    val pager = rememberPagerState(pageCount = { pages.size })
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val hyper = isHyperOS()
    val gradient = if (hyper) {
        if (dark) listOf(Color(0xFF12151C), Color(0xFF171C26), Color(0xFF1A1A1A))
        else listOf(Color(0xFFE8F0FF), Color(0xFFF2F6FF), Color(0xFFF7F7F7))
    } else if (dark) {
        listOf(Color(0xFF071A22), Color(0xFF0B2833), Color(0xFF0B1418))
    } else {
        listOf(Color(0xFFDFF4FB), Color(0xFFEAF8FD), Color(0xFFF5FCFF))
    }

    fun grantStorage() {
        runCatching {
            ctx.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:${ctx.packageName}")
                )
            )
        }.onFailure { ctx.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(gradient))) {
        Column(Modifier.fillMaxSize()) {

            // Skip button (hidden on the last page)
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.End) {
                if (pager.currentPage < pages.lastIndex) {
                    TextButton(onClick = onFinished) { Text(stringResource(R.string.onb_skip)) }
                }
            }

            HorizontalPager(
                state = pager,
                modifier = Modifier.fillMaxWidth().weight(1f),
            ) { index ->
                val p = pages[index]
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        shape = if (isHyperOS()) androidx.compose.foundation.shape.RoundedCornerShape(36.dp) else CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(160.dp),
                        shadowElevation = if (isHyperOS()) 2.dp else 8.dp,
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            if (hyper) {
                                app.aemu.ui.hypericon.Symbol(
                                    symbol = p.hyperSymbol,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(80.dp),
                                )
                            } else {
                                Icon(
                                    p.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(80.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(40.dp))
                    Text(
                        p.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        p.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Bottom controls
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(pages.size) { i ->
                        val selected = pager.currentPage == i
                        val color by animateColorAsState(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                        Surface(
                            modifier = Modifier.size(if (selected) 10.dp else 8.dp),
                            shape = CircleShape,
                            color = color,
                        ) {}
                        if (i < pages.lastIndex) Spacer(Modifier.width(8.dp))
                    }
                }
                Spacer(Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (pager.currentPage == pages.lastIndex && Build.VERSION.SDK_INT >= 30) {
                        FilledTonalButton(
                            onClick = { grantStorage() },
                            modifier = Modifier.weight(1f),
                        ) { Text(stringResource(R.string.onb_grant)) }
                    }
                    Button(
                        onClick = {
                            if (pager.currentPage < pages.lastIndex) {
                                scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                            } else {
                                onFinished()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Icon(
                            if (pager.currentPage == pages.lastIndex) Icons.Rounded.Check else Icons.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (pager.currentPage == pages.lastIndex)
                                stringResource(R.string.onb_start)
                            else stringResource(R.string.onb_next)
                        )
                    }
                }
            }
        }
    }
}
