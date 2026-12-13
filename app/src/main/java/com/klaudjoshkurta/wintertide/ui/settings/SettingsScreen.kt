package com.klaudjoshkurta.wintertide.ui.settings

import android.Manifest
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.wintertide.R
import com.klaudjoshkurta.wintertide.domain.model.ThemeMode
import com.klaudjoshkurta.wintertide.notifications.ReminderNotifier
import com.klaudjoshkurta.wintertide.ui.theme.ArchivoBlackFamily
import com.klaudjoshkurta.wintertide.ui.theme.HollyRed
import com.klaudjoshkurta.wintertide.ui.theme.LocalNeoBrutalColors
import com.klaudjoshkurta.wintertide.ui.theme.MintFrost
import com.klaudjoshkurta.wintertide.ui.theme.NeoBrutalBox
import com.klaudjoshkurta.wintertide.ui.theme.NeoBrutalButton
import com.klaudjoshkurta.wintertide.ui.theme.PinePop
import com.klaudjoshkurta.wintertide.ui.theme.PitchInk
import com.klaudjoshkurta.wintertide.ui.theme.PureSnow
import com.klaudjoshkurta.wintertide.ui.theme.TinselYellow
import com.klaudjoshkurta.wintertide.ui.theme.neoBrutal
import com.klaudjoshkurta.wintertide.ui.util.uppercaseForDisplay
import java.util.Calendar

@Composable
fun SettingsRoute(
    onShowSnackbar: suspend (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val resources = LocalResources.current
    val currentOnShowSnackbar by rememberUpdatedState(onShowSnackbar)

    uiState.userMessage?.let { messageRes ->
        LaunchedEffect(messageRes) {
            viewModel.onMessageShown()
            currentOnShowSnackbar(resources.getString(messageRes))
        }
    }

    SettingsScreen(
        uiState = uiState,
        onSetReminderEnabled = viewModel::onReminderEnabledChange,
        onSetReminderTime = viewModel::onReminderTimeChange,
        onSetSnowfallEnabled = viewModel::onSnowfallEnabledChange,
        onSetPreviewAllDoors = viewModel::onPreviewAllDoorsChange,
        onSetThemeMode = viewModel::onThemeModeChange,
        onResetProgress = viewModel::onResetProgress,
        onSendTestNotification = viewModel::onSendTestNotification,
        onNotificationPermissionDenied = viewModel::onNotificationPermissionDenied,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onSetReminderEnabled: (Boolean) -> Unit,
    onSetReminderTime: (Int, Int) -> Unit,
    onSetSnowfallEnabled: (Boolean) -> Unit,
    onSetPreviewAllDoors: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onResetProgress: () -> Unit,
    onSendTestNotification: () -> Unit,
    onNotificationPermissionDenied: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val brutal = LocalNeoBrutalColors.current
    val prefs = uiState.settings

    var hasPermission by remember {
        mutableStateOf(ReminderNotifier.hasNotificationPermission(context))
    }
    // Re-check when returning from system settings, where the user may have changed it.
    LifecycleResumeEffect(Unit) {
        hasPermission = ReminderNotifier.hasNotificationPermission(context)
        onPauseOrDispose { }
    }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var showResetConfirm by rememberSaveable { mutableStateOf(false) }
    var pendingEnableReminder by rememberSaveable { mutableStateOf(false) }
    var pendingTestNotif by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted || ReminderNotifier.hasNotificationPermission(context)
        if (granted) {
            if (pendingEnableReminder) onSetReminderEnabled(true)
            if (pendingTestNotif) onSendTestNotification()
        } else {
            onNotificationPermissionDenied()
        }
        pendingEnableReminder = false
        pendingTestNotif = false
    }

    val is24Hour = DateFormat.is24HourFormat(context)
    val formattedTime = remember(prefs.reminderHour, prefs.reminderMinute, is24Hour) {
        val time = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, prefs.reminderHour)
            set(Calendar.MINUTE, prefs.reminderMinute)
        }
        DateFormat.getTimeFormat(context).format(time.time)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.settings_title).uppercaseForDisplay(),
                    fontFamily = ArchivoBlackFamily,
                    fontSize = 28.sp,
                    lineHeight = 32.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            // Daily Notifications Section
            item {
                StickerSectionLabel(
                    text = stringResource(R.string.settings_notifications_section),
                    bgColor = HollyRed,
                    textColor = PureSnow,
                )
                Spacer(modifier = Modifier.height(8.dp))
                NeoBrutalBox(
                    backgroundColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    cornerRadius = 14.dp,
                    borderWidth = 2.5.dp,
                    shadowOffset = 5.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (prefs.reminderEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                contentDescription = null,
                                tint = HollyRed,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_reminder_toggle),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = stringResource(R.string.settings_reminder_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = prefs.reminderEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
                                        pendingEnableReminder = true
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onSetReminderEnabled(enable)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = PinePop,
                                    checkedBorderColor = brutal.ink,
                                    uncheckedBorderColor = brutal.ink,
                                ),
                                modifier = Modifier.testTag("reminder_toggle_switch"),
                            )
                        }

                        HorizontalDivider(thickness = 2.dp, color = brutal.ink)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTimePicker = true }
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                .testTag("reminder_time_row"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.settings_reminder_time),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(TinselYellow)
                                    .border(2.dp, PitchInk, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = formattedTime,
                                    fontFamily = ArchivoBlackFamily,
                                    fontSize = 12.sp,
                                    color = PitchInk,
                                )
                            }
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFFCFD5))
                                    .border(2.dp, PitchInk, RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_permission_needed),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PitchInk,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    modifier = Modifier.testTag("grant_notif_permission_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_permission_button).uppercaseForDisplay(),
                                        fontFamily = ArchivoBlackFamily,
                                        fontSize = 11.sp,
                                        color = HollyRed,
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.padding(14.dp)) {
                            NeoBrutalButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
                                        pendingTestNotif = true
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onSendTestNotification()
                                    }
                                },
                                backgroundColor = TinselYellow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("send_test_notification_button"),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = null,
                                        tint = PitchInk,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.settings_send_test).uppercaseForDisplay(),
                                        fontFamily = ArchivoBlackFamily,
                                        fontSize = 12.sp,
                                        color = PitchInk,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Atmosphere & Theme Section
            item {
                StickerSectionLabel(
                    text = stringResource(R.string.settings_appearance_section),
                    bgColor = PinePop,
                    textColor = PureSnow,
                )
                Spacer(modifier = Modifier.height(8.dp))
                NeoBrutalBox(
                    backgroundColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    cornerRadius = 14.dp,
                    borderWidth = 2.5.dp,
                    shadowOffset = 5.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(vertical = 12.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.settings_theme_label),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val options = listOf(
                                ThemeMode.SYSTEM to stringResource(R.string.settings_theme_option_system),
                                ThemeMode.LIGHT to stringResource(R.string.settings_theme_option_light),
                                ThemeMode.DARK to stringResource(R.string.settings_theme_option_dark),
                            )
                            options.forEach { (mode, label) ->
                                val selected = prefs.themeMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 2.dp, bottom = 2.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .neoBrutal(
                                                backgroundColor = if (selected) TinselYellow else MaterialTheme.colorScheme.surfaceContainer,
                                                cornerRadius = 8.dp,
                                                borderWidth = 2.dp,
                                                shadowOffset = 2.dp,
                                            )
                                            .testTag("theme_option_${mode.key}")
                                            .clickable { onSetThemeMode(mode) }
                                            .padding(vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = label.uppercaseForDisplay(),
                                            fontFamily = ArchivoBlackFamily,
                                            fontSize = 11.sp,
                                            color = if (selected) PitchInk else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(thickness = 2.dp, color = brutal.ink)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AcUnit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_snowfall_toggle),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = stringResource(R.string.settings_snowfall_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = prefs.snowfallEnabled,
                                onCheckedChange = onSetSnowfallEnabled,
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = MintFrost,
                                    checkedThumbColor = PitchInk,
                                    checkedBorderColor = brutal.ink,
                                    uncheckedBorderColor = brutal.ink,
                                ),
                                modifier = Modifier.testTag("snowfall_toggle_switch"),
                            )
                        }
                    }
                }
            }

            // Calendar Options Section
            item {
                StickerSectionLabel(
                    text = stringResource(R.string.settings_calendar_section),
                    bgColor = TinselYellow,
                    textColor = PitchInk,
                )
                Spacer(modifier = Modifier.height(8.dp))
                NeoBrutalBox(
                    backgroundColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    cornerRadius = 14.dp,
                    borderWidth = 2.5.dp,
                    shadowOffset = 5.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_preview_toggle),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = stringResource(R.string.settings_preview_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = prefs.previewAllDoors,
                                onCheckedChange = onSetPreviewAllDoors,
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = PinePop,
                                    checkedBorderColor = brutal.ink,
                                    uncheckedBorderColor = brutal.ink,
                                ),
                                modifier = Modifier.testTag("preview_all_toggle_switch"),
                            )
                        }

                        HorizontalDivider(thickness = 2.dp, color = brutal.ink)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showResetConfirm = true }
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                .testTag("reset_doors_row"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                tint = HollyRed,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_reset_doors),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = HollyRed,
                                )
                                Text(
                                    text = stringResource(R.string.settings_reset_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = prefs.reminderHour,
            initialMinute = prefs.reminderMinute,
            is24Hour = is24Hour,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.border(3.dp, brutal.ink, RoundedCornerShape(14.dp)),
            title = { Text(stringResource(R.string.settings_reminder_time).uppercaseForDisplay()) },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                NeoBrutalButton(
                    onClick = {
                        onSetReminderTime(timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    },
                    backgroundColor = PinePop,
                    shadowOffset = 3.dp,
                    modifier = Modifier.testTag("confirm_time_picker_button"),
                ) {
                    Text(
                        text = stringResource(R.string.settings_save_time).uppercaseForDisplay(),
                        fontFamily = ArchivoBlackFamily,
                        fontSize = 12.sp,
                        color = PureSnow,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.settings_cancel).uppercaseForDisplay())
                }
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.border(3.dp, brutal.ink, RoundedCornerShape(14.dp)),
            icon = {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    tint = HollyRed,
                    modifier = Modifier.size(32.dp),
                )
            },
            title = { Text(stringResource(R.string.settings_reset_confirm_title).uppercaseForDisplay()) },
            text = { Text(stringResource(R.string.settings_reset_confirm_body)) },
            confirmButton = {
                NeoBrutalButton(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                    },
                    backgroundColor = HollyRed,
                    shadowOffset = 3.dp,
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text(
                        text = stringResource(R.string.settings_reset_confirm_yes).uppercaseForDisplay(),
                        fontFamily = ArchivoBlackFamily,
                        fontSize = 12.sp,
                        color = PureSnow,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(stringResource(R.string.settings_cancel).uppercaseForDisplay())
                }
            },
        )
    }
}

@Composable
private fun StickerSectionLabel(
    text: String,
    bgColor: Color,
    textColor: Color,
) {
    val brutal = LocalNeoBrutalColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(2.dp, brutal.ink, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text.uppercaseForDisplay(),
            fontFamily = ArchivoBlackFamily,
            fontSize = 11.sp,
            color = textColor,
        )
    }
}
