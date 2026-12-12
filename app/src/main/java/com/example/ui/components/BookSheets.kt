package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BookmarkCollection
import com.example.model.CollectionAccent
import com.example.model.NotificationSettings
import com.example.model.ReaderPreferences
import com.example.model.ScriptMode
import com.example.notifications.DailyHadithNotifier
import com.example.ui.theme.LocalKunuzColors
import com.example.ui.theme.ReadingTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisplaySettingsSheet(
    preferences: ReaderPreferences,
    onDismiss: () -> Unit,
    onSelectTheme: (ReadingTheme) -> Unit,
    onSelectScript: (ScriptMode) -> Unit,
    onChangeFontScale: (Float) -> Unit,
    onToggleReflections: (Boolean) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = stringResource(R.string.display_settings),
                style = MaterialTheme.typography.headlineSmall
            )

            // Reading Theme
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.reading_theme),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val themes = listOf(
                        Triple(ReadingTheme.PARCHMENT, R.string.theme_parchment, Color(0xFFFAF6EE)),
                        Triple(ReadingTheme.SEPIA, R.string.theme_sepia, Color(0xFFF2E6CE)),
                        Triple(ReadingTheme.EMERALD_NIGHT, R.string.theme_emerald_night, Color(0xFF0A1714))
                    )
                    themes.forEach { (theme, labelRes, swatch) ->
                        val selected = preferences.readingTheme == theme
                        Surface(
                            onClick = { onSelectTheme(theme) },
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_option_${theme.key}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                )
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            // Script Display Mode
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.script_display),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val scripts = listOf(
                        ScriptMode.BILINGUAL to R.string.script_bilingual,
                        ScriptMode.ARABIC_ONLY to R.string.script_arabic,
                        ScriptMode.ENGLISH_ONLY to R.string.script_english
                    )
                    scripts.forEach { (mode, labelRes) ->
                        FilterChip(
                            selected = preferences.scriptMode == mode,
                            onClick = { onSelectScript(mode) },
                            label = { Text(stringResource(labelRes)) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("script_mode_${mode.key}")
                        )
                    }
                }
            }

            // Font Scale Slider
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.text_size),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${(preferences.fontScale * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = preferences.fontScale,
                    onValueChange = onChangeFontScale,
                    valueRange = 0.85f..1.45f,
                    steps = 5,
                    modifier = Modifier.testTag("font_scale_slider")
                )
            }

            // Reflections Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.show_reflections),
                    style = MaterialTheme.typography.titleMedium
                )
                Switch(
                    checked = preferences.showReflections,
                    onCheckedChange = onToggleReflections,
                    modifier = Modifier.testTag("reflections_switch")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MorningReminderSheet(
    settings: NotificationSettings,
    onDismiss: () -> Unit,
    onUpdateSettings: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onSendSampleNotification: () -> Boolean
) {
    val context = LocalContext.current
    val kunuzColors = LocalKunuzColors.current
    var selectedHour by remember(settings.hour) { mutableIntStateOf(settings.hour) }
    var selectedMinute by remember(settings.minute) { mutableIntStateOf(settings.minute) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val deniedText = stringResource(R.string.morning_reminder_permission_denied)
    val sentText = stringResource(R.string.morning_reminder_preview_sent)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            feedbackMessage = null
            pendingAction?.invoke()
        } else {
            feedbackMessage = deniedText
        }
        pendingAction = null
    }

    fun ensurePermissionAndRun(action: () -> Unit) {
        if (DailyHadithNotifier.hasNotificationPermission(context) || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            action()
        } else {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = kunuzColors.goldContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = kunuzColors.goldAccent
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.morning_reminder_title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = stringResource(R.string.morning_reminder_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Master Toggle
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.morning_reminder_toggle),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (settings.enabled) {
                                stringResource(
                                    R.string.morning_reminder_enabled_status,
                                    DailyHadithNotifier.formatTime(selectedHour, selectedMinute)
                                )
                            } else {
                                stringResource(R.string.morning_reminder_disabled_status)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Switch(
                        checked = settings.enabled,
                        onCheckedChange = { enable ->
                            if (enable) {
                                ensurePermissionAndRun {
                                    onUpdateSettings(true, selectedHour, selectedMinute)
                                }
                            } else {
                                onUpdateSettings(false, selectedHour, selectedMinute)
                            }
                        },
                        modifier = Modifier.testTag("morning_reminder_switch")
                    )
                }
            }

            // Delivery Time Presets & Stepper
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.morning_reminder_time_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val presets = listOf(
                    5 to 30,
                    6 to 30,
                    7 to 0,
                    8 to 0
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { (h, m) ->
                        val isPicked = selectedHour == h && selectedMinute == m
                        FilterChip(
                            selected = isPicked,
                            onClick = {
                                selectedHour = h
                                selectedMinute = m
                                if (settings.enabled) {
                                    onUpdateSettings(true, h, m)
                                }
                            },
                            label = { Text(DailyHadithNotifier.formatTime(h, m)) },
                            modifier = Modifier.testTag("time_preset_${h}_$m")
                        )
                    }
                }

                // Custom Time Stepper (adjust by 15 minutes)
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                val totalMin = (selectedHour * 60 + selectedMinute - 15 + 1440) % 1440
                                selectedHour = totalMin / 60
                                selectedMinute = totalMin % 60
                                if (settings.enabled) {
                                    onUpdateSettings(true, selectedHour, selectedMinute)
                                }
                            },
                            modifier = Modifier.testTag("time_decrease_button")
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "15 minutes earlier")
                        }

                        Text(
                            text = DailyHadithNotifier.formatTime(selectedHour, selectedMinute),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        IconButton(
                            onClick = {
                                val totalMin = (selectedHour * 60 + selectedMinute + 15) % 1440
                                selectedHour = totalMin / 60
                                selectedMinute = totalMin % 60
                                if (settings.enabled) {
                                    onUpdateSettings(true, selectedHour, selectedMinute)
                                }
                            },
                            modifier = Modifier.testTag("time_increase_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "15 minutes later")
                        }
                    }
                }
            }

            if (feedbackMessage != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feedbackMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Send Preview Notification Button
            OutlinedButton(
                onClick = {
                    ensurePermissionAndRun {
                        val delivered = onSendSampleNotification()
                        feedbackMessage = if (delivered) sentText else deniedText
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("send_sample_notification_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.morning_reminder_preview_btn))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaveToListsSheet(
    hadithId: String,
    hadithTitle: String,
    collections: List<BookmarkCollection>,
    onDismiss: () -> Unit,
    onToggleCollection: (collectionId: String) -> Unit,
    onOpenCreateList: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.save_to_lists_title),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = hadithTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            collections.forEach { collection ->
                val isIncluded = hadithId in collection.hadithIds
                val swatch = collectionAccentColor(collection.accent)
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isIncluded) {
                        swatch.copy(alpha = 0.12f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    border = if (isIncluded) BorderStroke(1.dp, swatch.copy(alpha = 0.45f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleCollection(collection.id) }
                        .testTag("list_option_${collection.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(swatch)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = collection.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.list_item_count, collection.hadithIds.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Checkbox(
                            checked = isIncluded,
                            onCheckedChange = { onToggleCollection(collection.id) }
                        )
                    }
                }
            }

            Button(
                onClick = onOpenCreateList,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sheet_create_list_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.create_list))
            }
        }
    }
}

@Composable
fun CreateOrEditListDialog(
    existingCollection: BookmarkCollection? = null,
    onDismiss: () -> Unit,
    onConfirm: (name: String, description: String, accent: CollectionAccent) -> Unit
) {
    var name by remember(existingCollection) { mutableStateOf(existingCollection?.name.orEmpty()) }
    var description by remember(existingCollection) { mutableStateOf(existingCollection?.description.orEmpty()) }
    var accent by remember(existingCollection) { mutableStateOf(existingCollection?.accent ?: CollectionAccent.EMERALD) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (existingCollection == null) R.string.create_list_title else R.string.rename_list_title
                ),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.list_name_label)) },
                    placeholder = { Text(stringResource(R.string.list_name_placeholder)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_list_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.list_desc_label)) },
                    placeholder = { Text(stringResource(R.string.list_desc_placeholder)) },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_list_desc_input")
                )
                Text(
                    text = stringResource(R.string.list_color_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CollectionAccent.entries.forEach { option ->
                        val color = collectionAccentColor(option)
                        val selected = accent == option
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { accent = option }
                                .testTag("list_accent_${option.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = option.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, description, accent) },
                enabled = name.trim().isNotEmpty(),
                modifier = Modifier.testTag("confirm_list_button")
            ) {
                Text(stringResource(R.string.save_note))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun StudyNoteDialog(
    hadithTitle: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember(initialNote) { mutableStateOf(initialNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = stringResource(R.string.personal_note),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = hadithTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text(stringResource(R.string.note_placeholder)) },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("study_note_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(text) },
                modifier = Modifier.testTag("save_study_note_button")
            ) {
                Text(stringResource(R.string.save_note))
            }
        },
        dismissButton = {
            Row {
                if (initialNote.isNotBlank()) {
                    TextButton(onClick = { onSave("") }) {
                        Text(stringResource(R.string.delete_note))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    )
}
