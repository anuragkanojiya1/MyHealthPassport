package com.anuragkanojiya.myhealthpassport.feature.medication.presentation.screen

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.anuragkanojiya.myhealthpassport.feature.medication.data.dto.MedicationEntity
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.MyHealthPassportTheme
import com.anuragkanojiya.myhealthpassport.feature.medication.util.MedicationTimeUtils
import com.anuragkanojiya.myhealthpassport.feature.medication.presentation.event.MedicationUiEvent
import com.anuragkanojiya.myhealthpassport.feature.medication.presentation.state.MedicationUiState
import com.anuragkanojiya.myhealthpassport.feature.medication.presentation.viewmodel.MedicationViewModel
import java.util.Calendar
import java.util.Locale

@Immutable
data class MedicationColors(
    val screenBackground: Color,
    val cardBackground: Color,
    val cardAdherenceBackground: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accentBlue: Color,
    val accentBlueContainer: Color,
    val successGreen: Color,
    val successContainer: Color,
    val successText: Color,
    val divider: Color,
    val snoozeBg: Color,
    val snoozeText: Color,
    val dialogBg: Color,
    val emojiBg: Color
)

@Composable
private fun rememberMedicationColors(): MedicationColors {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val isDark = remember(surfaceColor) { surfaceColor.luminance() < 0.5f }
    return remember(isDark) {
        if (isDark) {
            MedicationColors(
                screenBackground = Color(0xFF0F172A),
                cardBackground = Color(0xFF1E293B),
                cardAdherenceBackground = Color(0xFF0F2942),
                primaryText = Color(0xFFF8FAFC),
                secondaryText = Color(0xFF94A3B8),
                accentBlue = Color(0xFF38BDF8),
                accentBlueContainer = Color(0xFF033B5C),
                successGreen = Color(0xFF34D399),
                successContainer = Color(0xFF14532D),
                successText = Color(0xFF86EFAC),
                divider = Color(0xFF334155),
                snoozeBg = Color(0xFF334155),
                snoozeText = Color(0xFFE2E8F0),
                dialogBg = Color(0xFF1E293B),
                emojiBg = Color(0xFF332A15)
            )
        } else {
            MedicationColors(
                screenBackground = Color(0xFFF4F8FC),
                cardBackground = Color(0xFFFFFFFF),
                cardAdherenceBackground = Color(0xFFE0F2FE),
                primaryText = Color(0xFF0F172A),
                secondaryText = Color(0xFF64748B),
                accentBlue = Color(0xFF0284C7),
                accentBlueContainer = Color(0xFFE0F2FE),
                successGreen = Color(0xFF10B981),
                successContainer = Color(0xFFDCFCE7),
                successText = Color(0xFF166534),
                divider = Color(0xFFF1F5F9),
                snoozeBg = Color(0xFFF1F5F9),
                snoozeText = Color(0xFF334155),
                dialogBg = Color(0xFFFFFFFF),
                emojiBg = Color(0xFFFEF3C7)
            )
        }
    }
}

@Composable
fun MedicationScreen(
    navController: NavController,
    viewModel: MedicationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Android 13+ Notification Permission Prompt
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { _ -> }

        LaunchedEffect(Unit) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    MedicationContent(
        state = state,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun MedicationContent(
    state: MedicationUiState,
    onEvent: (MedicationUiEvent) -> Unit
) {
    val colors = rememberMedicationColors()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header section
            item {
                MedicationHeader(colors = colors)
            }

            // Card 1: Today's Adherence
            item {
                TodayAdherenceCard(
                    takenDoses = state.takenDoses,
                    totalDoses = state.totalDoses,
                    nextDoseTime = state.nextDoseTime,
                    colors = colors
                )
            }

            // Card 2: Up Next (if any active medication exists)
            state.upNextMedication?.let { upNext ->
                item {
                    UpNextCard(
                        medication = upNext,
                        onMarkAsTaken = { onEvent(MedicationUiEvent.MarkAsTaken(upNext)) },
                        onSnooze = { onEvent(MedicationUiEvent.Snooze(upNext)) },
                        colors = colors
                    )
                }
            }

            // Card 3: Today's schedule
            item {
                TodayScheduleCard(
                    medications = state.medications,
                    onItemClick = { med ->
                        if (!med.isTaken) {
                            onEvent(MedicationUiEvent.MarkAsTaken(med))
                        }
                    },
                    onDeleteClick = { med ->
                        onEvent(MedicationUiEvent.DeleteMedication(med))
                    },
                    colors = colors
                )
            }
        }

        // Floating Action Button anchored to bottom right
        FloatingActionButton(
            onClick = { onEvent(MedicationUiEvent.ToggleAddDialog) },
            containerColor = colors.accentBlue,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp)
                .size(56.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Medication",
                modifier = Modifier.size(28.dp)
            )
        }

        // Dialog for adding medications
        if (state.showAddDialog) {
            AddMedicationDialog(
                onDismiss = { onEvent(MedicationUiEvent.ToggleAddDialog) },
                onAddMedication = { name, dosage, time, instructions, iconType, days ->
                    onEvent(
                        MedicationUiEvent.AddMedication(
                            name = name,
                            dosage = dosage,
                            time = time,
                            instructions = instructions,
                            iconType = iconType,
                            days = days
                        )
                    )
                },
                colors = colors
            )
        }
    }
}

@Composable
private fun MedicationHeader(colors: MedicationColors = rememberMedicationColors()) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "MYHEALTHPASSPORT",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.accentBlue,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Medication reminders",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.primaryText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Stay on track with your daily care",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText
            )
        }

        // Circular decorative icon/avatar matching UI design
        Surface(
            shape = CircleShape,
            color = colors.accentBlueContainer,
            modifier = Modifier
                .padding(top = 4.dp)
                .size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Medication,
                    contentDescription = null,
                    tint = colors.accentBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun TodayAdherenceCard(
    takenDoses: Int,
    totalDoses: Int,
    nextDoseTime: String,
    colors: MedicationColors = rememberMedicationColors()
) {
    val progress = if (totalDoses > 0) takenDoses.toFloat() / totalDoses else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardAdherenceBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TODAY'S ADHERENCE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.secondaryText,
                    letterSpacing = 0.5.sp
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.successContainer
                ) {
                    Text(
                        text = "On track",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.successText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$takenDoses",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primaryText
                )
                Text(
                    text = "  / $totalDoses doses taken",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.secondaryText,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = colors.accentBlue,
                trackColor = colors.divider
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (nextDoseTime == "Completed for today" || nextDoseTime == "All done") {
                    "All doses completed for today!"
                } else {
                    "Your next dose is scheduled for $nextDoseTime"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.accentBlue
            )
        }
    }
}

@Composable
private fun UpNextCard(
    medication: MedicationEntity,
    onMarkAsTaken: () -> Unit,
    onSnooze: () -> Unit,
    colors: MedicationColors = rememberMedicationColors()
) {
    val timeRemaining = remember(medication.time) {
        MedicationTimeUtils.getTimeRemainingString(medication.time)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "UP NEXT",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentBlue,
                    letterSpacing = 0.5.sp
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.accentBlueContainer
                ) {
                    Text(
                        text = timeRemaining,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.accentBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = colors.emojiBg,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = getIconEmoji(medication.iconType), fontSize = 22.sp)
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = medication.medicationName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.primaryText
                    )

                    val subInfo = buildString {
                        if (medication.dosage.isNotBlank()) append(medication.dosage)
                        if (medication.instructions.isNotBlank()) {
                            if (isNotEmpty()) append(" · ")
                            append(medication.instructions)
                        }
                    }
                    if (subInfo.isNotBlank()) {
                        Text(
                            text = subInfo,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                    }

                    val daysSuffix = if (medication.days.isNotBlank()) " · ${medication.days}" else ""
                    Text(
                        text = "Today, ${medication.time}$daysSuffix",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.accentBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSnooze,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.snoozeBg,
                        contentColor = colors.snoozeText
                    ),
                    border = null
                ) {
                    Text(
                        text = "Snooze 10 min",
                        fontSize = 12.sp,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onMarkAsTaken,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.successGreen,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Mark as taken",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayScheduleCard(
    medications: List<MedicationEntity>,
    onItemClick: (MedicationEntity) -> Unit,
    onDeleteClick: (MedicationEntity) -> Unit,
    colors: MedicationColors = rememberMedicationColors()
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's schedule",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.primaryText
                )

                Text(
                    text = "View all →",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentBlue,
                    modifier = Modifier.clickable { /* View all action */ }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            medications.forEachIndexed { index, med ->
                MedicationScheduleRow(
                    medication = med,
                    onItemClick = { onItemClick(med) },
                    onDeleteClick = { onDeleteClick(med) },
                    colors = colors
                )
                if (index < medications.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = colors.divider
                    )
                }
            }
        }
    }
}

@Composable
private fun MedicationScheduleRow(
    medication: MedicationEntity,
    onItemClick: () -> Unit,
    onDeleteClick: () -> Unit,
    colors: MedicationColors = rememberMedicationColors()
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (medication.isTaken) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = colors.successGreen,
                modifier = Modifier.size(24.dp)
            )
        } else {
            Text(text = getIconEmoji(medication.iconType), fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = medication.medicationName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.primaryText
            )
            val detail = buildString {
                if (medication.dosage.isNotBlank()) append(medication.dosage)
                if (medication.time.isNotBlank()) {
                    if (isNotEmpty()) append(" · ")
                    append(medication.time)
                }
                if (medication.days.isNotBlank()) {
                    if (isNotEmpty()) append(" · ")
                    append(medication.days)
                }
            }
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText
            )
        }

        if (medication.isTaken) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.successContainer
            ) {
                Text(
                    text = "Taken",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.successText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.accentBlueContainer
            ) {
                Text(
                    text = "Upcoming",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.accentBlue,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        IconButton(onClick = onDeleteClick) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete",
                tint = colors.secondaryText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicationDialog(
    onDismiss: () -> Unit,
    onAddMedication: (name: String, dosage: String, time: String, instructions: String, iconType: String, days: String) -> Unit,
    colors: MedicationColors = rememberMedicationColors()
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var time by remember { mutableStateOf(MedicationTimeUtils.getCurrentFormattedTime()) }
    var instructions by remember { mutableStateOf("") }
    var iconType by remember { mutableStateOf("sun") }

    // Day selection mode: "Everyday" vs "Specific Days"
    var isEveryday by remember { mutableStateOf(true) }
    val allWeekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var selectedDays by remember { mutableStateOf(setOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")) }

    // Time picker dialog launcher
    val calendar = remember { Calendar.getInstance() }
    val timePickerDialog = remember {
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                val isPm = hourOfDay >= 12
                val displayHour = when {
                    hourOfDay == 0 -> 12
                    hourOfDay > 12 -> hourOfDay - 12
                    else -> hourOfDay
                }
                val amPm = if (isPm) "PM" else "AM"
                time = String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute, amPm)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        )
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.accentBlue,
        unfocusedBorderColor = colors.divider,
        focusedLabelColor = colors.accentBlue,
        unfocusedLabelColor = colors.secondaryText,
        focusedTextColor = colors.primaryText,
        unfocusedTextColor = colors.primaryText
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = colors.dialogBg,
        title = {
            Text(
                text = "Add Medication",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.primaryText
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Medication Name") },
                    placeholder = { Text("e.g. Vitamin D3") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("Dosage") },
                    placeholder = { Text("e.g. 1 capsule / 500 mg") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                // Time Picker Field
                OutlinedTextField(
                    value = time,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Scheduled Time") },
                    trailingIcon = {
                        IconButton(onClick = { timePickerDialog.show() }) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = "Select Time",
                                tint = colors.accentBlue
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { timePickerDialog.show() },
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors
                )

                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Instructions (Optional)") },
                    placeholder = { Text("e.g. after lunch") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors
                )

                // Day Selection Header
                Text(
                    text = "Reminder Days",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.secondaryText,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isEveryday,
                        onClick = {
                            isEveryday = true
                            selectedDays = allWeekDays.toSet()
                        },
                        label = { Text("Everyday", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentBlueContainer,
                            selectedLabelColor = colors.accentBlue,
                            containerColor = colors.snoozeBg,
                            labelColor = colors.secondaryText
                        )
                    )

                    FilterChip(
                        selected = !isEveryday,
                        onClick = { isEveryday = false },
                        label = { Text("Specific Days", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentBlueContainer,
                            selectedLabelColor = colors.accentBlue,
                            containerColor = colors.snoozeBg,
                            labelColor = colors.secondaryText
                        )
                    )
                }

                // Days Selection Chips when Specific Days is active
                if (!isEveryday) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(allWeekDays) { day ->
                            val isSelected = day in selectedDays
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedDays = if (isSelected) {
                                        if (selectedDays.size > 1) selectedDays - day else selectedDays
                                    } else {
                                        selectedDays + day
                                    }
                                },
                                label = { Text(day, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.accentBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = colors.snoozeBg,
                                    labelColor = colors.secondaryText
                                )
                            )
                        }
                    }
                }

                // Time of Day Icon Selection
                Text(
                    text = "Time of Day Icon",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.secondaryText,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val icons = listOf(
                        "sun" to "☀️ Morning",
                        "moon" to "🌙 Evening",
                        "pill" to "💊 Pill"
                    )

                    icons.forEach { (key, label) ->
                        FilterChip(
                            selected = iconType == key,
                            onClick = { iconType = key },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accentBlueContainer,
                                selectedLabelColor = colors.accentBlue,
                                containerColor = colors.snoozeBg,
                                labelColor = colors.secondaryText
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val computedDays = if (isEveryday || selectedDays.size == 7) {
                            "Everyday"
                        } else {
                            allWeekDays.filter { it in selectedDays }.joinToString(", ")
                        }
                        onAddMedication(name, dosage, time, instructions, iconType, computedDays)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Add Medication", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.secondaryText)
            }
        }
    )
}

private fun getIconEmoji(iconType: String): String {
    return when (iconType) {
        "sun" -> "☀️"
        "moon" -> "🌙"
        "pill" -> "💊"
        "check" -> "✓"
        else -> "☀️"
    }
}

@Preview(showBackground = true)
@Composable
fun MedicationScreenPreview() {
    val sampleMeds = listOf(
        MedicationEntity(1, "Metformin", "500 mg", "8:00 AM", "", true, "check"),
        MedicationEntity(2, "Vitamin D3", "1 capsule", "2:00 PM", "after lunch", false, "sun"),
        MedicationEntity(3, "Omega-3", "1 softgel", "8:00 PM", "", false, "moon"),
        MedicationEntity(4, "Aspirin", "100 mg", "10:00 PM", "", true, "pill")
    )
    val upNext = sampleMeds.firstOrNull { !it.isTaken } ?: sampleMeds.firstOrNull()

    MyHealthPassportTheme {
        MedicationContent(
            state = MedicationUiState(
                takenDoses = sampleMeds.count { it.isTaken },
                totalDoses = sampleMeds.size,
                nextDoseTime = upNext?.time ?: "2:00 PM",
                upNextMedication = upNext,
                medications = sampleMeds
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun MedicationScreenDarkPreview() {
    val sampleMeds = listOf(
        MedicationEntity(1, "Metformin", "500 mg", "8:00 AM", "", true, "check"),
        MedicationEntity(2, "Vitamin D3", "1 capsule", "2:00 PM", "after lunch", false, "sun"),
        MedicationEntity(3, "Omega-3", "1 softgel", "8:00 PM", "", false, "moon"),
        MedicationEntity(4, "Aspirin", "100 mg", "10:00 PM", "", true, "pill")
    )
    val upNext = sampleMeds.firstOrNull { !it.isTaken } ?: sampleMeds.firstOrNull()

    MyHealthPassportTheme(darkTheme = true) {
        MedicationContent(
            state = MedicationUiState(
                takenDoses = sampleMeds.count { it.isTaken },
                totalDoses = sampleMeds.size,
                nextDoseTime = upNext?.time ?: "2:00 PM",
                upNextMedication = upNext,
                medications = sampleMeds
            ),
            onEvent = {}
        )
    }
}
