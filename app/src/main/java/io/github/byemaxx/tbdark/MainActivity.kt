package io.github.byemaxx.tbdark

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.byemaxx.tbdark.resolver.ResolverCacheProvider
import io.github.byemaxx.tbdark.resolver.TaobaoCompatibility
import io.github.byemaxx.tbdark.settings.DarkModeMode
import io.github.byemaxx.tbdark.settings.ModuleStatus
import io.github.byemaxx.tbdark.settings.SettingsRepository
import io.github.byemaxx.tbdark.ui.theme.TBDarkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TBDarkTheme { TBDarkApp() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TBDarkApp() {
    var showAbout by remember { mutableStateOf(false) }
    BackHandler(enabled = showAbout) { showAbout = false }
    Scaffold(
        topBar = {
            if (showAbout) {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.about)) },
                    navigationIcon = {
                        TextButton(onClick = { showAbout = false }) { Text(stringResource(R.string.back)) }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            } else {
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name)) },
                    actions = {
                        TextButton(onClick = { showAbout = true }) { Text(stringResource(R.string.info)) }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        }
    ) { padding ->
        if (showAbout) AboutScreen(Modifier.padding(padding)) else MainScreen(Modifier.padding(padding))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember { SettingsRepository.get(context) }
    var mode by remember { mutableStateOf(repository.getMode()) }
    var changed by remember { mutableStateOf(false) }
    val moduleStatus = remember { repository.moduleStatus }
    val packageInfo = remember {
        runCatching { context.packageManager.getPackageInfo(ResolverCacheProvider.TARGET_PACKAGE, 0) }.getOrNull()
    }
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ModuleStatusCard(moduleStatus)
        if (packageInfo != null && !TaobaoCompatibility.isSupported(packageInfo.longVersionCode)) {
            TaobaoCompatibilityWarning(packageInfo.versionName ?: "—", packageInfo.longVersionCode)
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(stringResource(R.string.taobao_dark_mode), style = MaterialTheme.typography.titleLarge)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    DarkModeMode.entries.forEachIndexed { index, item ->
                        SegmentedButton(
                            modifier = Modifier.weight(1f).height(52.dp),
                            selected = mode == item,
                            onClick = { mode = item; repository.setMode(item); changed = true },
                            shape = SegmentedButtonDefaults.itemShape(index, DarkModeMode.entries.size),
                            icon = {},
                            label = { Text(modeTitle(item), maxLines = 1, fontSize = 12.sp) }
                        )
                    }
                }
                Text(modeDescription(mode), style = MaterialTheme.typography.bodyMedium)
                if (changed) Text(
                    stringResource(R.string.restart_taobao),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoRow(stringResource(R.string.target_app), stringResource(R.string.taobao))
                InfoRow(stringResource(R.string.package_label), ResolverCacheProvider.TARGET_PACKAGE)
                if (packageInfo == null) Text(stringResource(R.string.taobao_not_installed), color = MaterialTheme.colorScheme.error)
                else {
                    InfoRow(stringResource(R.string.version), packageInfo.versionName ?: "—")
                    InfoRow(stringResource(R.string.version_code), packageInfo.longVersionCode.toString())
                }
            }
        }
    }
}

@Composable
private fun TaobaoCompatibilityWarning(versionName: String, versionCode: Long) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.taobao_version_unsupported), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(
                    R.string.taobao_version_unsupported_description,
                    versionName,
                    versionCode,
                    TaobaoCompatibility.MIN_SUPPORTED_VERSION_NAME,
                    TaobaoCompatibility.MIN_SUPPORTED_VERSION_CODE
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun AboutScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.version_value, BuildConfig.VERSION_NAME))
                Text(stringResource(R.string.project_description_short))
                TextButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PROJECT_URL)))
                }) { Text(stringResource(R.string.github)) }
            }
        }
        Text(stringResource(R.string.disclaimer), Modifier.padding(horizontal = 8.dp), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ModuleStatusCard(status: ModuleStatus) {
    val active = status == ModuleStatus.ACTIVE
    val indicator = when (status) {
        ModuleStatus.ACTIVE -> MaterialTheme.colorScheme.primary
        ModuleStatus.INACTIVE -> MaterialTheme.colorScheme.error
    }
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(12.dp).background(indicator, CircleShape))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(
                        when (status) {
                            ModuleStatus.ACTIVE -> R.string.module_active
                            ModuleStatus.INACTIVE -> R.string.module_inactive
                        }
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    stringResource(if (active) R.string.module_active_description else R.string.module_inactive_description),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, Modifier.width(112.dp), style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable private fun modeTitle(mode: DarkModeMode) = stringResource(when (mode) {
    DarkModeMode.DEFAULT -> R.string.mode_default
    DarkModeMode.FOLLOW_SYSTEM -> R.string.mode_follow_system
    DarkModeMode.ALWAYS_DARK -> R.string.mode_always_dark
})

@Composable private fun modeDescription(mode: DarkModeMode) = stringResource(when (mode) {
    DarkModeMode.DEFAULT -> R.string.mode_default_description
    DarkModeMode.FOLLOW_SYSTEM -> R.string.mode_follow_system_description
    DarkModeMode.ALWAYS_DARK -> R.string.mode_always_dark_description
})
