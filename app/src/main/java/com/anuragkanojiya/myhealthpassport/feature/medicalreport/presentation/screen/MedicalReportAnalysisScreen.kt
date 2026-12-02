package com.anuragkanojiya.myhealthpassport.feature.medicalreport.presentation.screen

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.anuragkanojiya.myhealthpassport.navigation.Screen
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.HealthBlue
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.HealthBlueDark
import com.anuragkanojiya.myhealthpassport.feature.settings.presenation.viewmodel.ApiKeyViewModel
import com.anuragkanojiya.myhealthpassport.feature.health.domain.model.UserHealthData
import java.io.InputStream
import com.anuragkanojiya.myhealthpassport.R
import com.anuragkanojiya.myhealthpassport.feature.ai.presentation.viewmodel.AiViewModel
import com.anuragkanojiya.myhealthpassport.feature.health.presentation.state.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthAiScreen(
    navController: NavController,
    aiViewModel: AiViewModel = hiltViewModel(),
    apiKeyViewModel: ApiKeyViewModel = hiltViewModel()
) {
    val brandGradient = Brush.horizontalGradient(
        colors = listOf(HealthBlue, HealthBlueDark)
    )

    val isApiKeyMissing by apiKeyViewModel.isApiKeyMissing.collectAsState()
    val uiState by aiViewModel.uiState.collectAsState()
    val medicalIds by aiViewModel.medicalIds.collectAsState()
    val sharedBitmap by aiViewModel.sharedBitmap.collectAsState()

    val prompt2 = stringResource(R.string.prompt2)
    val prompt1 = stringResource(R.string.prompt1)

    var selectedImageUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(sharedBitmap) {
        sharedBitmap?.let { bmp ->
            bitmap = bmp
        }
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val backgroundPainter: Painter = painterResource(id = R.drawable.healthcare)

    // AUTO-HANDOFF LOGIC: Trigger background processing when app is exited
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                aiViewModel.triggerBackgroundHandoff(context.cacheDir, prompt1)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Keep ViewModel synced with current selection for background handoff
    LaunchedEffect(bitmap) {
        aiViewModel.setAutoHandoffData(bitmap, medicalIds.firstOrNull())
    }

    // NAVIGATION GUARD: Redirect if key is missing
    LaunchedEffect(isApiKeyMissing) {
        if (isApiKeyMissing == true) {
            navController.navigate(Screen.ApiKeySettings.route) {
                popUpTo(Screen.HealthAiScreen.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is UiState.BackgroundScheduled) {
            bitmap = null
            selectedImageUri = null
            aiViewModel.resetState()
        }
    }

    if (isApiKeyMissing != false) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = HealthBlue)
        }
        return
    }

    val getImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                bitmap = BitmapFactory.decodeStream(inputStream)
            } catch (e: Exception) {
                Toast.makeText(context, context.resources.getString(R.string.report_load_image_failed), Toast.LENGTH_SHORT).show()
            }
        }
    }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val notificationGranted = permissions["android.permission.POST_NOTIFICATIONS"] ?: true

        openGallery(getImageLauncher)

        if (!notificationGranted) {
            Toast.makeText(context, context.resources.getString(R.string.report_notifications_disabled), Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (uiState is UiState.Loading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = HealthBlue,
                trackColor = HealthBlue.copy(alpha = 0.2f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Image(
                painter = backgroundPainter,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.matchParentSize().alpha(0.35f),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
            ) {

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
                            color = HealthBlueDark,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Medical Report Analysis",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.report_choose_option),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Circular decorative icon/avatar matching UI design
                    Surface(
                        shape = CircleShape,
                        color = HealthBlueDark.copy(alpha = 0.1f),
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Medication,
                                contentDescription = null,
                                tint = HealthBlueDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Upload Box with responsive aspect ratio
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .aspectRatio(1.8f), // Dynamic height based on width
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = {
                                checkAndRequestPermission(
                                    context,
                                    requestPermissionLauncher,
                                    getImageLauncher
                                )
                            }),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = if (bitmap != null) Icons.Default.CheckCircle else Icons.Default.CloudUpload,
                                contentDescription = null,
                                tint = if (bitmap != null) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = if (bitmap != null) stringResource(R.string.report_selected) else stringResource(R.string.report_tap_to_upload),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.report_supports_formats),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FeatureCard(
                        title = stringResource(R.string.report_quick_save),
                        description = stringResource(R.string.report_quick_save_desc),
                        icon = Icons.Default.Save,
                        gradient = brandGradient,
                        enabled = bitmap != null,
                        onClick = { aiViewModel.sendPrompt(bitmap!!, prompt2, "Save") },
                        modifier = Modifier.weight(1f)
                    )

                    FeatureCard(
                        title = stringResource(R.string.report_detailed_analysis),
                        description = stringResource(R.string.report_detailed_analysis_desc),
                        icon = Icons.Default.Analytics,
                        gradient = brandGradient,
                        enabled = bitmap != null,
                        onClick = { aiViewModel.sendPrompt(bitmap!!, prompt1, "Analyse") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(32.dp))

                Text(
                    text = stringResource(R.string.report_analysis_benefits),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = HealthBlueDark,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Spacer(Modifier.height(16.dp))
                InfoItem(stringResource(R.string.report_benefit_1))
                InfoItem(stringResource(R.string.report_benefit_2))
                InfoItem(stringResource(R.string.report_benefit_3))
                InfoItem(stringResource(R.string.report_benefit_4))

                Spacer(Modifier.height(24.dp))

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, brandGradient)
                ) {
                    Text(
                        text = stringResource(R.string.report_security_notice),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(32.dp))
            }
        }

        // --- Result Overlays ---
        when (uiState) {
            is UiState.Success -> {
                ResultBottomSheet((uiState as UiState.Success).outputText) {
                    aiViewModel.resetState()
                }
            }
            is UiState.Error -> {
                ResultBottomSheet((uiState as UiState.Error).errorMessage) {
                    aiViewModel.resetState()
                }
            }
            is UiState.ExtractedData -> {
                ReviewAndSaveBottomSheet(
                    data = (uiState as UiState.ExtractedData).data,
                    medicalIds = medicalIds,
                    onSave = { updatedData ->
                        aiViewModel.saveExtractedData(updatedData)
                    },
                    onDismiss = {
                        aiViewModel.resetState()
                    }
                )
            }
            else -> {}
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewAndSaveBottomSheet(
    data: UserHealthData,
    medicalIds: List<String>,
    onSave: (UserHealthData) -> Unit,
    onDismiss: () -> Unit
) {
    var editedData by remember { mutableStateOf(data) }
    var showEditDialog by remember { mutableStateOf<Pair<String, (String) -> Unit>?>(null) }
    var tempValue by remember { mutableStateOf("") }

    var medicalIdExpanded by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (showEditDialog != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = null },
            title = { Text(stringResource(R.string.report_edit_field, showEditDialog!!.first)) },
            text = {
                OutlinedTextField(
                    value = tempValue,
                    onValueChange = { tempValue = it },
                    label = { Text(showEditDialog!!.first) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    showEditDialog!!.second(tempValue)
                    showEditDialog = null
                }) {
                    Text(stringResource(R.string.update))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.report_review_edit),
                style = MaterialTheme.typography.headlineSmall,
                color = HealthBlueDark,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = stringResource(R.string.report_review_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Medical ID Selection
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = editedData.medicalID,
                    onValueChange = { editedData = editedData.copy(medicalID = it) },
                    label = { Text(stringResource(R.string.health_medical_id_required)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        IconButton(onClick = { medicalIdExpanded = !medicalIdExpanded }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    },
                    isError = editedData.medicalID.isBlank()
                )
                DropdownMenu(
                    expanded = medicalIdExpanded,
                    onDismissRequest = { medicalIdExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    medicalIds.forEach { id ->
                        DropdownMenuItem(
                            text = { Text(id) },
                            onClick = {
                                editedData = editedData.copy(medicalID = id)
                                medicalIdExpanded = false
                            }
                        )
                    }
                }
            }

            // Editable Fields List
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    val labelName = stringResource(R.string.health_patient_name)
                    val labelAge = stringResource(R.string.health_age)
                    val labelBloodGroup = stringResource(R.string.health_blood_group)
                    val labelSystolic = stringResource(R.string.health_systolic_bp)
                    val labelDiastolic = stringResource(R.string.health_diastolic_bp)
                    val labelSugar = stringResource(R.string.health_blood_sugar)
                    val labelWeight = stringResource(R.string.health_weight)
                    val labelHeight = stringResource(R.string.health_height)
                    val labelGender = stringResource(R.string.health_gender)
                    val labelCondition = stringResource(R.string.health_condition)
                    val labelPhone = stringResource(R.string.health_emergency_phone)
                    val labelAddress = stringResource(R.string.health_address)
                    val labelAllergies = stringResource(R.string.health_allergies)
                    val labelMeds = stringResource(R.string.health_medications)

                    EditableDetailRow(labelName, editedData.name) {
                        tempValue = editedData.name
                        showEditDialog = labelName to { editedData = editedData.copy(name = it) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelAge, editedData.age.toString()) {
                        tempValue = editedData.age.toString()
                        showEditDialog = labelAge to { editedData = editedData.copy(age = it.toIntOrNull() ?: 0) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelBloodGroup, editedData.bloodGroup) {
                        tempValue = editedData.bloodGroup
                        showEditDialog = labelBloodGroup to { editedData = editedData.copy(bloodGroup = it) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelSystolic, editedData.systolicBP.toString()) {
                        tempValue = editedData.systolicBP.toString()
                        showEditDialog = labelSystolic to { editedData = editedData.copy(systolicBP = it.toIntOrNull() ?: 0) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelDiastolic, editedData.diastolicBP.toString()) {
                        tempValue = editedData.diastolicBP.toString()
                        showEditDialog = labelDiastolic to { editedData = editedData.copy(diastolicBP = it.toIntOrNull() ?: 0) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelSugar, editedData.bloodSugarLevel.toString()) {
                        tempValue = editedData.bloodSugarLevel.toString()
                        showEditDialog = labelSugar to { editedData = editedData.copy(bloodSugarLevel = it.toIntOrNull() ?: 0) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelWeight, editedData.weight.toString()) {
                        tempValue = editedData.weight.toString()
                        showEditDialog = labelWeight to { editedData = editedData.copy(weight = it.toFloatOrNull() ?: 0.0f) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelHeight, editedData.height.toString()) {
                        tempValue = editedData.height.toString()
                        showEditDialog = labelHeight to { editedData = editedData.copy(height = it.toFloatOrNull() ?: 0.0f) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelGender, editedData.gender) {
                        tempValue = editedData.gender
                        showEditDialog = labelGender to { editedData = editedData.copy(gender = it) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelCondition, editedData.healthCondition) {
                        tempValue = editedData.healthCondition
                        showEditDialog = labelCondition to { editedData = editedData.copy(healthCondition = it) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelPhone, editedData.emergencyPhoneNumber) {
                        tempValue = editedData.emergencyPhoneNumber
                        showEditDialog = labelPhone to { editedData = editedData.copy(emergencyPhoneNumber = it) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelAddress, editedData.address) {
                        tempValue = editedData.address
                        showEditDialog = labelAddress to { editedData = editedData.copy(address = it) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelAllergies, editedData.allergies) {
                        tempValue = editedData.allergies
                        showEditDialog = labelAllergies to { editedData = editedData.copy(allergies = it) }
                    }
                    HorizontalDivider()
                    EditableDetailRow(labelMeds, editedData.medications) {
                        tempValue = editedData.medications
                        showEditDialog = labelMeds to { editedData = editedData.copy(medications = it) }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (editedData.medicalID.isNotBlank()) {
                        onSave(editedData)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HealthBlue),
                enabled = editedData.medicalID.isNotBlank()
            ) {
                Text(stringResource(R.string.report_confirm_save), fontWeight = FontWeight.Bold)
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.report_cancel), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun EditableDetailRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = HealthBlue)
            Text(text = value.ifBlank { stringResource(R.string.report_not_specified) }, style = MaterialTheme.typography.bodyLarge)
        }
        Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "Edit",
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultBottomSheet(result: String, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(R.string.report_result_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                text = formatTextHealth(result),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.report_done))
            }
        }
    }
}

@Composable
fun FeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    gradient: Brush,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(200.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (enabled) 4.dp else 0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (enabled) gradient
                    else Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceVariant,
                            MaterialTheme.colorScheme.outline
                        )
                    )
                )
                .clickable(enabled = enabled, onClick = onClick)
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color(0xFFFFFFFF)
                    )
                }

                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFFFFFFFF)
                )

                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = Color(0xFFFFFFFF).copy(alpha = 0.9f),
                    lineHeight = 18.sp
                )
            }

            if (!enabled) {
                Box(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                }
            }
        }
    }
}

@Composable
fun InfoItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = Color(0xFF10B981),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(text = text, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun checkAndRequestPermission(
    context: Context,
    launcher: ActivityResultLauncher<Array<String>>,
    galleryLauncher: ActivityResultLauncher<PickVisualMediaRequest>
) {
    val permissions = mutableListOf<String>()

    // Notification Permission (Android 13+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        if (ContextCompat.checkSelfPermission(context, "android.permission.POST_NOTIFICATIONS") != PermissionChecker.PERMISSION_GRANTED) {
            permissions.add("android.permission.POST_NOTIFICATIONS")
        }
    }

    if (permissions.isEmpty()) {
        openGallery(galleryLauncher)
    } else {
        launcher.launch(permissions.toTypedArray())
    }
}

private fun openGallery(getImageLauncher: ActivityResultLauncher<PickVisualMediaRequest>) {
    getImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
}

@Composable
fun formatTextHealth(text: String): AnnotatedString {
    return buildAnnotatedString {
        val parts = text.split("**")
        parts.forEachIndexed { index, part ->
            if (index % 2 == 0) {
                append(part)
            } else {
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)) {
                    append(part)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MRAPreview(){
    HealthAiScreen(rememberNavController())
}