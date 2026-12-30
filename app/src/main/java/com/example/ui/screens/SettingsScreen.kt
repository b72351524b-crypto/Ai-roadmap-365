package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.PersianUtils
import com.example.data.model.MainUiState
import com.example.data.model.UserSettings
import com.example.ui.components.ObsidianCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBorder
import com.example.ui.theme.BrandOrangeHover
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.SubjectGerman
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSubtle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    onSaveSettings: (UserSettings) -> Unit,
    onBuildBackupJson: () -> String,
    onImportBackupJson: (String) -> Unit,
    onRequestFullReset: () -> Unit,
    onToast: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = state.settings

    var displayName by remember(s.displayName) { mutableStateOf(s.displayName) }
    var startDateIso by remember(s.startDateIso) { mutableStateOf(s.startDateIso.ifBlank { PersianUtils.getTodayIso() }) }
    var mathMin by remember(s.mathDurationMin) { mutableStateOf(s.mathDurationMin.toString()) }
    var pythonMin by remember(s.pythonDurationMin) { mutableStateOf(s.pythonDurationMin.toString()) }
    var englishMin by remember(s.englishDurationMin) { mutableStateOf(s.englishDurationMin.toString()) }
    var reviewMin by remember(s.reviewDurationMin) { mutableStateOf(s.reviewDurationMin.toString()) }
    var optionalMin by remember(s.optionalDurationMin) { mutableStateOf(s.optionalDurationMin.toString()) }
    var enableGerman by remember(s.enableGermanOptional) { mutableStateOf(s.enableGermanOptional) }

    var showDatePicker by remember { mutableStateOf(false) }

    // SAF JSON Export Launcher
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val json = onBuildBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                onToast("فایل پشتیبان با موفقیت ذخیره شد.", false)
            } catch (e: Exception) {
                onToast("خطا در ذخیره فایل پشتیبان.", true)
            }
        }
    }

    // SAF JSON Import Launcher
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                if (!content.isNullOrBlank()) {
                    onImportBackupJson(content)
                } else {
                    onToast("فایل انتخاب‌شده خالی است.", true)
                }
            } catch (e: Exception) {
                onToast("امکان خواندن فایل انتخاب‌شده وجود نداشت.", true)
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            SectionHeader(
                title = "تنظیمات و پشتیبان‌گیری",
                subtitle = "شخصی‌سازی نام، تاریخ شروع، مدت مطالعه و مدیریت فایل پشتیبان JSON."
            )
        }

        // Profile & Schedule
        item(key = "profile") {
            ObsidianCard {
                Text(
                    text = "مشخصات و برنامه زمانی",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(50) },
                    label = { Text("نام نمایشی", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandOrange,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianCardElevated,
                        unfocusedContainerColor = ObsidianCardElevated,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = BrandOrange
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_name_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    border = BorderStroke(1.dp, ObsidianBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("settings_start_date_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = BrandOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تاریخ شروع: ${PersianUtils.getFormattedStartDateOffset(startDateIso, 1)}",
                        style = MaterialTheme.typography.bodyMedium.merge(TabularNumberStyle),
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "مدت مطالعه روزانه (دقیقه)",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DurationField("ریاضی", mathMin, { mathMin = it }, Modifier.weight(1f))
                    DurationField("پایتون", pythonMin, { pythonMin = it }, Modifier.weight(1f))
                    DurationField("انگلیسی", englishMin, { englishMin = it }, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DurationField("مرور", reviewMin, { reviewMin = it }, Modifier.weight(1f))
                    DurationField("اختیاری", optionalMin, { optionalMin = it }, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "فعال‌سازی بخش اختیاری زبان آلمانی",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "نمایش گزینه آلمانی در داشبورد و درس‌های روزانه",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSubtle
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = enableGerman,
                        onCheckedChange = { enableGerman = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextPrimary,
                            checkedTrackColor = SubjectGerman,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = ObsidianCardElevated
                        ),
                        modifier = Modifier.testTag("settings_german_switch")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onSaveSettings(
                            UserSettings(
                                displayName = displayName.trim().ifBlank { "دانش‌آموز پرتلاش" },
                                startDateIso = startDateIso,
                                mathDurationMin = mathMin.toIntOrNull()?.coerceIn(5, 180) ?: 35,
                                pythonDurationMin = pythonMin.toIntOrNull()?.coerceIn(5, 180) ?: 45,
                                englishDurationMin = englishMin.toIntOrNull()?.coerceIn(5, 180) ?: 25,
                                reviewDurationMin = reviewMin.toIntOrNull()?.coerceIn(5, 120) ?: 15,
                                optionalDurationMin = optionalMin.toIntOrNull()?.coerceIn(5, 120) ?: 20,
                                enableGermanOptional = enableGerman
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange, contentColor = TextPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_save_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ذخیره تنظیمات", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Backup & Restore JSON
        item(key = "backup") {
            ObsidianCard {
                Text(
                    text = "پشتیبان‌گیری و بازیابی (JSON)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "همه تیک‌ها، یادداشت‌ها، آزمون‌ها و پروژه‌ها به صورت یک فایل JSON سازگار با نسخه وب ذخیره و بازیابی می‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            exportLauncher.launch("hosh_masir_365_backup.json")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandOrangeSoft,
                            contentColor = BrandOrangeHover
                        ),
                        border = BorderStroke(1.dp, BrandOrangeBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_export_json_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ذخیره فایل", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val json = onBuildBackupJson()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_SUBJECT, "پشتیبان مسیر هوش ۳۶۵")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "اشتراک‌گذاری پشتیبان JSON"))
                        },
                        border = BorderStroke(1.dp, ObsidianBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("settings_share_json_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Share, contentDescription = "اشتراک‌گذاری", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                    border = BorderStroke(1.dp, ObsidianBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_import_json_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Upload, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("بازیابی از فایل پشتیبان JSON", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Danger Zone
        item(key = "reset") {
            ObsidianCard(borderColor = StatusDanger.copy(alpha = 0.4f)) {
                Text(
                    text = "منطقه حساس",
                    style = MaterialTheme.typography.titleMedium,
                    color = StatusDanger,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "پاک‌سازی کامل همه اطلاعات ذخیره‌شده و بازگشت به روز اول.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onRequestFullReset,
                    border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_full_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        tint = StatusDanger,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("بازنشانی کامل اطلاعات برنامه", color = StatusDanger, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        startDateIso = PersianUtils.formatMillisToIso(millis)
                    }
                    showDatePicker = false
                }) {
                    Text("انتخاب", color = BrandOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("انصراف", color = TextMuted)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun DurationField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw -> onValueChange(raw.filter { it.isDigit() }.take(3)) },
        label = { Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.merge(TabularNumberStyle),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BrandOrange,
            unfocusedBorderColor = ObsidianBorder,
            focusedContainerColor = ObsidianCardElevated,
            unfocusedContainerColor = ObsidianCardElevated,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = BrandOrange
        ),
        modifier = modifier
    )
}
