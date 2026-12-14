package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AerialSettings
import com.example.data.model.VideoQuality
import com.example.ui.components.tvFocusScale
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.GlacierDeep
import com.example.ui.theme.GlacierIce
import com.example.ui.theme.MutedCloud
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.SoftMist

@Composable
fun SettingsScreen(
    settings: AerialSettings,
    onQualityChange: (VideoQuality) -> Unit,
    onAutoShuffleChange: (Boolean) -> Unit,
    onLoopCurrentChange: (Boolean) -> Unit,
    onShowClockChange: (Boolean) -> Unit,
    onShowDateChange: (Boolean) -> Unit,
    onShowLocationCaptionsChange: (Boolean) -> Unit,
    onOledDriftChange: (Boolean) -> Unit,
    onRefreshFeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.nav_settings),
                    style = MaterialTheme.typography.headlineLarge,
                    color = SoftMist
                )
                Text(
                    text = "Use your TV remote D-pad to customize playback, overlays, and system screensaver",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedCloud
                )
            }
        }

        item {
            SectionTitle(text = stringResource(R.string.settings_system_section))
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CharcoalMist,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GlacierDeep,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Tv,
                                contentDescription = null,
                                tint = GlacierIce,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.dream_service_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftMist
                        )
                        Text(
                            text = stringResource(R.string.settings_system_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedCloud
                        )
                    }
                    val btnShape = RoundedCornerShape(50)
                    Button(
                        onClick = {
                            val intent = Intent(Settings.ACTION_DREAM_SETTINGS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            runCatching { context.startActivity(intent) }
                                .onFailure {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_DISPLAY_SETTINGS)
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                }
                        },
                        shape = btnShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlacierIce,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .tvFocusScale(
                                shape = btnShape,
                                focusedBorderColor = SoftMist,
                                unfocusedBorderColor = Color.Transparent,
                                scaleFocused = 1.07f
                            )
                            .testTag("open_dream_settings_button")
                    ) {
                        Text(text = stringResource(R.string.action_open_system_settings))
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        item {
            SectionTitle(text = stringResource(R.string.settings_quality_title))
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VideoQuality.entries.forEach { quality ->
                    val selected = settings.quality == quality
                    val cardShape = RoundedCornerShape(18.dp)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .tvFocusScale(
                                shape = cardShape,
                                focusedBorderColor = GlacierIce,
                                unfocusedBorderColor = if (selected) GlacierIce.copy(alpha = 0.7f) else BorderHairline,
                                scaleFocused = 1.04f
                            )
                            .clip(cardShape)
                            .focusable()
                            .clickable { onQualityChange(quality) }
                            .testTag("quality_option_${quality.name.lowercase()}"),
                        shape = cardShape,
                        color = if (selected) GlacierDeep else CharcoalMist
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = quality.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) GlacierIce else SoftMist
                                )
                                Text(
                                    text = quality.badge,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedCloud
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = GlacierIce
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionTitle(text = stringResource(R.string.settings_playback_section))
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = CharcoalMist,
                        border = BorderStroke(1.dp, BorderHairline)
                    ) {
                        Column {
                            SettingToggleRow(
                                title = stringResource(R.string.settings_shuffle_title),
                                subtitle = stringResource(R.string.settings_shuffle_subtitle),
                                checked = settings.autoShuffle,
                                onCheckedChange = onAutoShuffleChange,
                                testTag = "toggle_auto_shuffle"
                            )
                            HorizontalDivider(color = BorderHairline.copy(alpha = 0.6f))
                            SettingToggleRow(
                                title = stringResource(R.string.settings_loop_title),
                                subtitle = stringResource(R.string.settings_loop_subtitle),
                                checked = settings.loopCurrent,
                                onCheckedChange = onLoopCurrentChange,
                                testTag = "toggle_loop_current"
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    SectionTitle(text = stringResource(R.string.settings_overlays_section))
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = CharcoalMist,
                        border = BorderStroke(1.dp, BorderHairline)
                    ) {
                        Column {
                            SettingToggleRow(
                                title = stringResource(R.string.settings_clock_title),
                                subtitle = stringResource(R.string.settings_clock_subtitle),
                                checked = settings.showClock,
                                onCheckedChange = onShowClockChange,
                                testTag = "toggle_show_clock"
                            )
                            HorizontalDivider(color = BorderHairline.copy(alpha = 0.6f))
                            SettingToggleRow(
                                title = stringResource(R.string.settings_date_title),
                                subtitle = stringResource(R.string.settings_date_subtitle),
                                checked = settings.showDate,
                                enabled = settings.showClock,
                                onCheckedChange = onShowDateChange,
                                testTag = "toggle_show_date"
                            )
                            HorizontalDivider(color = BorderHairline.copy(alpha = 0.6f))
                            SettingToggleRow(
                                title = stringResource(R.string.settings_poi_title),
                                subtitle = stringResource(R.string.settings_poi_subtitle),
                                checked = settings.showLocationCaptions,
                                onCheckedChange = onShowLocationCaptionsChange,
                                testTag = "toggle_show_poi"
                            )
                            HorizontalDivider(color = BorderHairline.copy(alpha = 0.6f))
                            SettingToggleRow(
                                title = stringResource(R.string.settings_drift_title),
                                subtitle = stringResource(R.string.settings_drift_subtitle),
                                checked = settings.oledDrift,
                                onCheckedChange = onOledDriftChange,
                                testTag = "toggle_oled_drift"
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CharcoalMist,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.settings_about_text),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCloud,
                        modifier = Modifier.weight(1f)
                    )
                    val btnShape = RoundedCornerShape(50)
                    OutlinedButton(
                        onClick = onRefreshFeed,
                        shape = btnShape,
                        border = BorderStroke(1.dp, BorderHairline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftMist),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .tvFocusScale(
                                shape = btnShape,
                                focusedBorderColor = GlacierIce,
                                unfocusedBorderColor = Color.Transparent,
                                scaleFocused = 1.07f
                            )
                            .testTag("refresh_feed_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_refresh_feed))
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = GlacierIce,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    enabled: Boolean = true
) {
    val rowShape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tvFocusScale(
                shape = rowShape,
                focusedBorderColor = GlacierIce,
                unfocusedBorderColor = Color.Transparent,
                scaleFocused = 1.02f
            )
            .clip(rowShape)
            .focusable(enabled = enabled)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) SoftMist else MutedCloud
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedCloud
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = GlacierIce,
                uncheckedThumbColor = MutedCloud,
                uncheckedTrackColor = SlateGlass,
                uncheckedBorderColor = BorderHairline
            )
        )
    }
}
