package app.aemu.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import app.aemu.AppPrefs
import app.aemu.BuildConfig
import app.aemu.R
import app.aemu.ui.hypericon.MiuixIcons
import app.aemu.ui.hypericon.Symbol
import app.aemu.ui.hypericon.icons.AccountsSync
import app.aemu.ui.hypericon.icons.AppSettings
import app.aemu.ui.hypericon.icons.Back
import app.aemu.ui.hypericon.icons.Flashlight
import app.aemu.ui.hypericon.icons.HomeScreen
import app.aemu.ui.hypericon.icons.Info
import app.aemu.ui.hypericon.icons.Link
import app.aemu.ui.hypericon.icons.LockScreen
import app.aemu.ui.hypericon.icons.MemoryFunction
import app.aemu.ui.hypericon.icons.MobileNetwork
import app.aemu.ui.hypericon.icons.Share

/** Ссылки проекта — одни и те же в приложении, README и на сайте. */
object Links {
    const val SITE = "https://aemulator.gt.tc"
    const val GITHUB = "https://github.com/uxazu/aemulator"
    const val CHANNEL = "https://t.me/aemulatorofficial"
    const val AUTHOR = "https://github.com/uxazu"
    const val ORIGINAL = "https://t.me/istratii_tech1"
    const val DONATE = "https://dalink.to/uxazu"
    // SwiftDroid VM open-source repository (fork of Aemulator). Owner filled in at release time.
    const val OPEN_SOURCE = "https://github.com/LieOBS7/SwiftDroid-VM"
    const val OPEN_SOURCE_LABEL = "github.com/LieOBS7/SwiftDroid-VM"
}

class AppSettingsActivity : ComponentActivity() {
    override fun attachBaseContext(base: Context) = super.attachBaseContext(AppPrefs.wrap(base))

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { AemuTheme { AppSettings(onBack = ::finish, onRestyle = ::restart) } }
    }

    /** Язык применяется пересозданием активности для применения нового ContextWrapper с локалью. */
    private fun restart() {
        recreate()
    }
}

@Composable
private fun AppSettings(onBack: () -> Unit, onRestyle: () -> Unit) {
    if (isHyperOS()) HyperSettings(onBack, onRestyle) else Md3Settings(onBack, onRestyle)
}

/** HyperOS / miuix styled settings page. */
@Composable
private fun HyperSettings(onBack: () -> Unit, onRestyle: () -> Unit) {
    val ctx = LocalContext.current
    var defaults by remember { mutableStateOf(AppPrefs.defaults(ctx)) }
    var theme by remember { mutableStateOf(AppPrefs.theme(ctx)) }
    var uiStyle by remember { mutableStateOf(AppPrefs.uiStyle(ctx)) }
    fun open(url: String) = runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    val blue = Color(0xFF3482FF); val orange = Color(0xFFFF690F); val green = Color(0xFF2E9E5B)
    val purple = Color(0xFF8A63D2); val teal = Color(0xFF0097A7); val gray = Color(0xFF757575)

    LazyColumn(
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                androidx.compose.material3.IconButton(onClick = onBack) {
                    Symbol(
                        symbol = MiuixIcons.Symbol.Back,
                        contentDescription = stringResource(R.string.back),
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.settings), style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground)
            }
        }

        item { HyperAboutCard() }

        item {
            HyperGroupLabel(stringResource(R.string.as_appearance))
            HyperCard {
                Text(stringResource(R.string.as_ui_style), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 6.dp))
                val styles = listOf(AppPrefs.STYLE_MD3 to stringResource(R.string.as_style_md3),
                    AppPrefs.STYLE_MIUIX to stringResource(R.string.as_style_miuix))
                Box(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                    HyperSegmented(items = styles, selected = uiStyle, onSelect = { v -> uiStyle = v; AppPrefs.setUiStyle(ctx, v) })
                }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.as_theme), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 14.dp, bottom = 6.dp))
                val themes = listOf(0 to stringResource(R.string.as_theme_system), 1 to stringResource(R.string.as_theme_light), 2 to stringResource(R.string.as_theme_dark))
                Box(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                    HyperSegmented(items = themes, selected = theme, onSelect = { v -> theme = v; AppPrefs.setTheme(ctx, v) })
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        item {
            HyperGroupLabel(stringResource(R.string.as_defaults))
            HyperCard {
                fun set(s: app.aemu.core.VmSettings) { defaults = s; AppPrefs.setDefaults(ctx, s) }
                HyperSwitchRow(MiuixIcons.Symbol.MemoryFunction, blue, stringResource(R.string.vs_gpu), defaults.gpu,
                    { set(defaults.copy(gpu = it)) }, summary = stringResource(R.string.vs_gpu_sub))
                HyperDivider()
                HyperSwitchRow(MiuixIcons.Symbol.AppSettings, orange, stringResource(R.string.vs_jit), defaults.jit,
                    { set(defaults.copy(jit = it)) }, summary = stringResource(R.string.vs_jit_sub))
                HyperDivider()
                HyperSwitchRow(MiuixIcons.Symbol.MobileNetwork, teal, stringResource(R.string.vs_proxy), defaults.netProxy,
                    { set(defaults.copy(netProxy = it)) }, summary = stringResource(R.string.vs_proxy_sub))
                HyperDivider()
                HyperSwitchRow(MiuixIcons.Symbol.HomeScreen, green, stringResource(R.string.vs_nav), defaults.showNavBar,
                    { set(defaults.copy(showNavBar = it)) }, summary = stringResource(R.string.vs_nav_sub))
                HyperDivider()
                HyperSwitchRow(MiuixIcons.Symbol.LockScreen, purple, stringResource(R.string.vs_awake), defaults.keepScreenOn,
                    { set(defaults.copy(keepScreenOn = it)) }, summary = stringResource(R.string.vs_awake_sub))
                HyperDivider()
                HyperSwitchRow(MiuixIcons.Symbol.Flashlight, gray, stringResource(R.string.as_led), defaults.showLed,
                    { set(defaults.copy(showLed = it)) }, summary = stringResource(R.string.as_led_sub))
            }
        }

        item {
            HyperGroupLabel(stringResource(R.string.as_links))
            HyperCard {
                HyperInfoRow(MiuixIcons.Symbol.AccountsSync, blue, stringResource(R.string.as_author), "神人忧天")
                HyperDivider()
                HyperInfoRow(MiuixIcons.Symbol.Link, green, stringResource(R.string.as_opensource), Links.OPEN_SOURCE_LABEL) { open(Links.OPEN_SOURCE) }
                HyperDivider()
                HyperInfoRow(MiuixIcons.Symbol.Share, orange, stringResource(R.string.as_orig), "t.me/istratii_tech1") { open(Links.ORIGINAL) }
                HyperDivider()
                HyperInfoRow(MiuixIcons.Symbol.Info, teal, stringResource(R.string.as_github), "github.com/uxazu/aemulator") { open(Links.GITHUB) }
            }
        }
    }
}

/** Material You (MD3) styled settings page — original layout. */
@Composable
private fun Md3Settings(onBack: () -> Unit, onRestyle: () -> Unit) {
    val ctx = LocalContext.current
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var defaults by remember { mutableStateOf(AppPrefs.defaults(ctx)) }
    var theme by remember { mutableStateOf(AppPrefs.theme(ctx)) }
    var dynamic by remember { mutableStateOf(AppPrefs.dynamicColor(ctx)) }
    var uiStyle by remember { mutableStateOf(AppPrefs.uiStyle(ctx)) }

    fun open(url: String) = runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back)) } },
                scrollBehavior = scroll,
            )
        },
    ) { pad ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = pad.calculateTopPadding() + 8.dp, bottom = pad.calculateBottomPadding() + 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { AboutCard() }

            item {
                Section(stringResource(R.string.as_appearance)) {
                    Text(stringResource(R.string.as_ui_style), style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp))
                    val styles = listOf(
                        AppPrefs.STYLE_MD3 to R.string.as_style_md3,
                        AppPrefs.STYLE_MIUIX to R.string.as_style_miuix,
                    )
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
                        styles.forEachIndexed { i, (value, res) ->
                            ToggleButton(
                                checked = uiStyle == value,
                                onCheckedChange = { if (uiStyle != value) { uiStyle = value; AppPrefs.setUiStyle(ctx, value) } },
                                shapes = when (i) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    styles.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                            ) {
                                Text(stringResource(res), maxLines = 1, softWrap = false,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    Text(stringResource(R.string.as_theme), style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp))
                    val options = listOf(R.string.as_theme_system, R.string.as_theme_light, R.string.as_theme_dark)
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
                        options.forEachIndexed { i, res ->
                            ToggleButton(
                                checked = theme == i,
                                onCheckedChange = { if (theme != i) { theme = i; AppPrefs.setTheme(ctx, i) } },
                                shapes = when (i) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                            ) {
                                Text(stringResource(res), maxLines = 1, softWrap = false,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    if (Build.VERSION.SDK_INT >= 31) {
                        Toggle(stringResource(R.string.as_dynamic), stringResource(R.string.as_dynamic_sub), dynamic) {
                            dynamic = it; AppPrefs.setDynamicColor(ctx, it)
                        }
                    }
                }
            }

            item {
                Section(stringResource(R.string.as_defaults), stringResource(R.string.as_defaults_sub)) {
                    fun set(s: app.aemu.core.VmSettings) { defaults = s; AppPrefs.setDefaults(ctx, s) }
                    Toggle(stringResource(R.string.vs_gpu), stringResource(R.string.vs_gpu_sub), defaults.gpu) { set(defaults.copy(gpu = it)) }
                    Toggle(stringResource(R.string.vs_jit), stringResource(R.string.vs_jit_sub), defaults.jit) { set(defaults.copy(jit = it)) }
                    Toggle(stringResource(R.string.vs_proxy), stringResource(R.string.vs_proxy_sub), defaults.netProxy) { set(defaults.copy(netProxy = it)) }
                    Toggle(stringResource(R.string.vs_nav), stringResource(R.string.vs_nav_sub), defaults.showNavBar) { set(defaults.copy(showNavBar = it)) }
                    Toggle(stringResource(R.string.vs_awake), stringResource(R.string.vs_awake_sub), defaults.keepScreenOn) { set(defaults.copy(keepScreenOn = it)) }
                    Toggle(stringResource(R.string.as_led), stringResource(R.string.as_led_sub), defaults.showLed) { set(defaults.copy(showLed = it)) }
                }
            }

            item {
                Section(stringResource(R.string.as_links)) {
                    Row_(Icons.Rounded.Person, stringResource(R.string.as_author), "神人忧天") { }
                    Row_(Icons.Rounded.Language, stringResource(R.string.as_opensource), Links.OPEN_SOURCE_LABEL, true) { open(Links.OPEN_SOURCE) }
                    Row_(Icons.Rounded.History, stringResource(R.string.as_orig), "t.me/istratii_tech1") { open(Links.ORIGINAL) }
                    Row_(Icons.Rounded.Code, stringResource(R.string.as_github), "github.com/uxazu/aemulator") { open(Links.GITHUB) }
                }
            }
        }
    }
}

@Composable
private fun AboutCard() {
    Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.logo), null, Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text("SwiftDroid VM", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(stringResource(R.string.as_version, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.as_about), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

/** HyperOS-styled "about" hero card: tinted gradient surface, logo and app name. */
@Composable
private fun HyperAboutCard() {
    val tint = Color(0xFF3482FF)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(tint.copy(alpha = 0.16f), tint.copy(alpha = 0.05f)))),
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.logo), null, Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text("SwiftDroid VM", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(stringResource(R.string.as_version, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.as_about), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Section(title: String, subtitle: String? = null, content: @Composable () -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp, bottom = if (subtitle == null) 8.dp else 0.dp))
        subtitle?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
        }
        Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(Modifier.padding(vertical = 8.dp)) { content() }
        }
    }
}

@Composable
private fun Row_(icon: ImageVector, title: String, sub: String, mono: Boolean = false, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(sub, fontFamily = if (mono) FontFamily.Monospace else null, maxLines = 2) },
        leadingContent = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    )
}
