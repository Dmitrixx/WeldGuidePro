package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weldguide.pro.R
import com.weldguide.pro.data.AppSettings
import com.weldguide.pro.ui.theme.*
import com.weldguide.pro.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    settings: AppSettings,
    settingsVm: SettingsViewModel,
    onBack: () -> Unit
) {
    val minTouch = if (settings.gloveMode) 56.dp else 48.dp
    val context = LocalContext.current
    val versionName = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.8.2"
    } catch (_: Exception) { "1.8.2" }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = BgPanel, shadowElevation = 2.dp) {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(minTouch)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), tint = TextPrimary)
                }
                Text(stringResource(R.string.settings), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsGroup("ОТОБРАЖЕНИЕ") {
                SettingsSwitch(stringResource(R.string.large_text), stringResource(R.string.large_text_desc), settings.largeText, minTouch) { settingsVm.setLargeText(it) }
                SettingsSwitch(stringResource(R.string.high_contrast), stringResource(R.string.high_contrast_desc), settings.highContrast, minTouch) { settingsVm.setHighContrast(it) }
                SettingsSwitch(stringResource(R.string.show_captions), stringResource(R.string.show_captions_desc), settings.showCaptions, minTouch) { settingsVm.setShowCaptions(it) }
            }
            SettingsGroup("ОРИЕНТАЦИЯ ПРИЛОЖЕНИЯ") {
                Column(Modifier.selectableGroup()) {
                    SettingsRadioOption(
                        "Автоматически",
                        "Следовать настройкам поворота устройства",
                        settings.orientationMode == "system",
                        minTouch
                    ) { settingsVm.setOrientationMode("system") }
                    SettingsRadioOption(
                        "Вертикально",
                        "Закрепить все экраны приложения в портретной ориентации",
                        settings.orientationMode == "portrait",
                        minTouch
                    ) { settingsVm.setOrientationMode("portrait") }
                    SettingsRadioOption(
                        "Горизонтально",
                        "Закрепить все экраны приложения в альбомной ориентации",
                        settings.orientationMode == "landscape",
                        minTouch
                    ) { settingsVm.setOrientationMode("landscape") }
                }
            }
            SettingsGroup("РАБОТА В ЦЕХЕ") {
                SettingsSwitch(stringResource(R.string.glove_mode), stringResource(R.string.glove_mode_desc), settings.gloveMode, minTouch) { settingsVm.setGloveMode(it) }
            }
            SettingsGroup(stringResource(R.string.about)) {
                Surface(shape = RoundedCornerShape(12.dp), color = BgCard) {
                    Column(Modifier.padding(16.dp)) {
                        Text("WeldGuide Pro", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(stringResource(R.string.version, versionName), color = TextSecondary, fontSize = 13.sp)
                        Text(
                            "Офлайн-справочник по KUKA KR C2 (KR2210), WAGO 750-334 INTERBUS и SKS / Leipold Q8p. Не является официальным продуктом KUKA.",
                            color = TextMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp, modifier = Modifier.padding(bottom = 6.dp))
        Surface(shape = RoundedCornerShape(12.dp), color = BgCard) {
            Column(Modifier.padding(vertical = 4.dp), content = content)
        }
    }
}

@Composable
private fun SettingsSwitch(title: String, subtitle: String, checked: Boolean, minTouch: androidx.compose.ui.unit.Dp, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = minTouch).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(subtitle, color = TextSecondary, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = KukaOrange,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = BgElevated
            )
        )
    }
}


@Composable
private fun SettingsRadioOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    minTouch: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = minTouch)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(subtitle, color = TextSecondary, fontSize = 12.sp)
        }
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = KukaOrange,
                unselectedColor = TextSecondary
            )
        )
    }
}
