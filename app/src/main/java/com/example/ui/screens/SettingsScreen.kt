package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AgeGroup
import com.example.ui.components.Cartoon3DButton
import com.example.ui.components.CartoonCard
import com.example.ui.components.OfflineReadyChip
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyRoyal
import com.example.ui.theme.SunshineGold
import com.example.viewmodel.WonderUiState
import kotlin.random.Random

@Composable
fun SettingsScreen(
    uiState: WonderUiState,
    onSetAgeGroup: (AgeGroup) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetMusic: (Boolean) -> Unit,
    onSetPlayerName: (String) -> Unit,
    onSetScreenTime: (Int) -> Unit,
    onResetAll: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var nameInput by remember(uiState.preferences.playerName) { mutableStateOf(uiState.preferences.playerName) }
    var parentUnlocked by remember { mutableStateOf(false) }
    var showGateDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    var gateA by remember { mutableIntStateOf(Random.nextInt(11, 19)) }
    var gateB by remember { mutableIntStateOf(Random.nextInt(3, 8)) }
    var gateAnswer by remember { mutableStateOf("") }
    var gateError by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 560.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = SkyRoyal)
                    }
                }
                Column {
                    Text("Settings & Safety", style = MaterialTheme.typography.headlineMedium, color = InkDeep)
                    OfflineReadyChip()
                }
            }
        }

        // Player Profile (Local only, no personal info)
        item {
            CartoonCard(containerColor = CardWhite) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Explorer Nickname (Stored Locally)", style = MaterialTheme.typography.titleMedium, color = InkDeep)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { if (it.length <= 18) nameInput = it },
                            singleLine = true,
                            label = { Text("Nickname") },
                            modifier = Modifier.weight(1f).testTag("player_name_input"),
                            shape = RoundedCornerShape(16.dp),
                        )
                        Cartoon3DButton(
                            text = "Save",
                            color = SkyRoyal,
                            onClick = { onSetPlayerName(nameInput) },
                        )
                    }
                }
            }
        }

        // Age-Adaptive Difficulty Picker
        item {
            CartoonCard(containerColor = CardWhite) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Age Group Difficulty", style = MaterialTheme.typography.titleMedium, color = InkDeep)
                    Text(
                        "All 1,000 levels stay unlocked for every age. This adjusts vocabulary, number ranges, and hints.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                    )
                    AgeGroup.entries.forEach { age ->
                        val selected = age == uiState.preferences.ageGroup
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) Color(0xFFDBEAFE) else Color(0xFFF8FAFC))
                                .border(
                                    2.dp,
                                    if (selected) SkyRoyal else Color(0xFFE2E8F0),
                                    RoundedCornerShape(16.dp),
                                )
                                .clickable { onSetAgeGroup(age) }
                                .padding(12.dp)
                                .testTag("age_option_${age.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(age.label, style = MaterialTheme.typography.titleSmall, color = InkDeep)
                                Text(age.description, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                            }
                            Text(if (selected) "✅" else "⚪", fontSize = 20.sp)
                        }
                    }
                }
            }
        }

        // Audio Preferences (Default OFF)
        item {
            CartoonCard(containerColor = CardWhite) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Sound & Music", style = MaterialTheme.typography.titleMedium, color = InkDeep)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sound Effects", style = MaterialTheme.typography.titleSmall, color = InkDeep)
                            Text("Play pops, chimes & victory notes", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                        }
                        Switch(
                            checked = uiState.preferences.soundEnabled,
                            onCheckedChange = onSetSound,
                            modifier = Modifier.testTag("switch_sound_fx"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Background Melody", style = MaterialTheme.typography.titleSmall, color = InkDeep)
                            Text("Soft cheerful offline synth loop", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                        }
                        Switch(
                            checked = uiState.preferences.musicEnabled,
                            onCheckedChange = onSetMusic,
                            modifier = Modifier.testTag("switch_music"),
                        )
                    }
                }
            }
        }

        // Parent Settings Section (Protected by Adult Confirmation Gate)
        item {
            CartoonCard(containerColor = Color(0xFFFFFBEB), borderColor = SunshineGold) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFD97706))
                        Text("Parent Settings", style = MaterialTheme.typography.titleMedium, color = InkDeep)
                    }
                    if (!parentUnlocked) {
                        Text(
                            "Protected for grown-ups. Solve a quick check to manage screen-time notes or reset saved progress.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                        )
                        Cartoon3DButton(
                            text = "Unlock Parent Area",
                            leadingEmoji = "🔐",
                            color = SunshineGold,
                            contentColor = InkDeep,
                            onClick = {
                                gateA = Random.nextInt(11, 19)
                                gateB = Random.nextInt(3, 8)
                                gateAnswer = ""
                                gateError = false
                                showGateDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "parent_gate_open_button",
                        )
                    } else {
                        Text(
                            "Child Safety Promise: Zero ads, zero chat, zero tracking, zero purchases, zero external links, and zero AI/network calls.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF065F46),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Play Break Guide: ${uiState.preferences.screenTimeReminderMinutes} min", style = MaterialTheme.typography.titleSmall, color = InkDeep)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(20, 30, 45).forEach { m ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (uiState.preferences.screenTimeReminderMinutes == m) SkyRoyal else Color.White)
                                            .clickable { onSetScreenTime(m) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                    ) {
                                        Text("${m}m", style = MaterialTheme.typography.labelMedium, color = if (uiState.preferences.screenTimeReminderMinutes == m) Color.White else InkDeep)
                                    }
                                }
                            }
                        }
                        Cartoon3DButton(
                            text = "Reset All Local Progress",
                            leadingEmoji = "🗑️",
                            color = BerryCoral,
                            onClick = { showResetConfirm = true },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "reset_progress_button",
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showGateDialog) {
        AlertDialog(
            onDismissRequest = { showGateDialog = false },
            title = { Text("Grown-Up Check") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Please answer to unlock Parent Settings:")
                    Text("$gateA × $gateB = ?", style = MaterialTheme.typography.headlineMedium, color = SkyRoyal)
                    OutlinedTextField(
                        value = gateAnswer,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) gateAnswer = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = gateError,
                        supportingText = { if (gateError) Text("Incorrect — please try again.") },
                        modifier = Modifier.testTag("parent_gate_input"),
                    )
                }
            },
            confirmButton = {
                Cartoon3DButton(
                    text = "Unlock",
                    color = MintEmerald,
                    onClick = {
                        if (gateAnswer.toIntOrNull() == gateA * gateB) {
                            parentUnlocked = true
                            showGateDialog = false
                        } else {
                            gateError = true
                        }
                    },
                )
            },
            dismissButton = {
                Cartoon3DButton(text = "Cancel", color = SkyRoyal, onClick = { showGateDialog = false })
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Progress?") },
            text = { Text("This clears all saved stars, completed levels, achievements, and bookmarks on this device.") },
            confirmButton = {
                Cartoon3DButton(
                    text = "Reset",
                    color = BerryCoral,
                    onClick = {
                        onResetAll()
                        showResetConfirm = false
                    },
                )
            },
            dismissButton = {
                Cartoon3DButton(text = "Keep", color = MintEmerald, onClick = { showResetConfirm = false })
            },
        )
    }
}
