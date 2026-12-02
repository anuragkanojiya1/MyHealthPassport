package com.anuragkanojiya.myhealthpassport.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.anuragkanojiya.myhealthpassport.MainActivity
import com.anuragkanojiya.myhealthpassport.R
import com.anuragkanojiya.myhealthpassport.feature.medication.data.dto.MedicationEntity
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetBackground
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetButtonContent
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetPrimary
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetProgressTrack
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetSubtitle
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetTitle

class MedicationCompactWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = MedicationCompactWidget
}

object MedicationCompactWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetData = loadMedicationWidgetData(context)
        val medications = widgetData.medications
        val takenCount = medications.count { it.isTaken }
        val totalCount = medications.size
        val nextMed = medications.firstOrNull { !it.isTaken }

        provideContent {
            CompactWidgetContent(
                context = context,
                takenCount = takenCount,
                totalCount = totalCount,
                nextMedication = nextMed,
                dataAvailable = widgetData.isAvailable
            )
        }
    }
}

@Composable
fun CompactWidgetContent(
    context: Context,
    takenCount: Int,
    totalCount: Int,
    nextMedication: MedicationEntity?,
    dataAvailable: Boolean = true
) {
    val progress = if (totalCount > 0) takenCount.toFloat() / totalCount else 0f
    val backgroundColor = WidgetBackground
    val titleColor = WidgetTitle
    val subtitleColor = WidgetSubtitle
    val primaryAccentColor = WidgetPrimary
    val progressBgColor = WidgetProgressTrack
    val buttonBgColor = WidgetPrimary
    val buttonTextColor = WidgetButtonContent

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(backgroundColor)
            .cornerRadius(24.dp)
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
    ) {
        // Header row
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = "MEDS TODAY",
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = primaryAccentColor
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = "•••",
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = subtitleColor
                )
            )
        }


        // Doses taken count
        Row(verticalAlignment = Alignment.Vertical.Bottom) {
            Text(
                text = "$takenCount",
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = titleColor
                )
            )
            Text(
                text = " / $totalCount taken",
                style = TextStyle(
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = subtitleColor
                )
            )
        }

        // Progress indicator
        LinearProgressIndicator(
            progress = progress,
            modifier = GlanceModifier.fillMaxWidth().height(6.dp).cornerRadius(3.dp),
            color = primaryAccentColor,
            backgroundColor = progressBgColor
        )

        Spacer(GlanceModifier.height(8.dp))

        // Next dose info
        Text(
            text = "NEXT DOSE",
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = subtitleColor
            )
        )

        Spacer(GlanceModifier.height(4.dp))

        nextMedication?.let { med ->
            Row(verticalAlignment = Alignment.Vertical.CenterVertically,
                modifier = GlanceModifier.padding(bottom = 6.dp)
                ) {
                Text(
                    text = "💊 ",
                    style = TextStyle(fontSize = 14.sp)
                )
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = med.medicationName,
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = titleColor
                        )
                    )
                    Text(
                        text = med.time,
                        style = TextStyle(
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp,
                            color = subtitleColor
                        )
                    )
                }
            }

            // Full-width button at bottom
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(buttonBgColor)
                    .cornerRadius(20.dp)
                    .padding(vertical = 6.dp)
                    .clickable(
                        actionRunCallback<MarkMedicationTakenAction>(
                            actionParametersOf(MarkMedicationTakenAction.medicationIdKey to med.id)
                        )
                    ),
                contentAlignment = Alignment.TopCenter,
            ) {
                Text(
                    text = "✓ Mark taken",
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = buttonTextColor
                    )
                )
            }
        } ?: Text(
            text = when {
                !dataAvailable -> context.getString(R.string.widget_medications_unavailable)
                totalCount == 0 -> context.getString(R.string.widget_no_medications)
                else -> context.getString(R.string.widget_medications_completed)
            },
            style = TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = subtitleColor
            )
        )
    }
}

internal fun sampleMedications(): List<MedicationEntity> {
    return listOf(
        MedicationEntity(1, "Metformin", "500 mg", "8:00 AM", "", true, "check"),
        MedicationEntity(2, "Vitamin D3", "1 capsule", "2:00 PM", "after lunch", false, "sun"),
        MedicationEntity(3, "Omega-3", "1 softgel", "8:00 PM", "", false, "moon"),
        MedicationEntity(4, "Aspirin", "100 mg", "10:00 PM", "", true, "pill")
    )
}

@OptIn(androidx.glance.preview.ExperimentalGlancePreviewApi::class)
@androidx.glance.preview.Preview(widthDp = 240, heightDp = 240)
@Composable
fun CompactWidgetContentPreview() {
    val sampleMeds = sampleMedications()
    androidx.glance.GlanceTheme {
        CompactWidgetContent(
            context = androidx.glance.LocalContext.current,
            takenCount = 1,
            totalCount = sampleMeds.size,
            nextMedication = sampleMeds.getOrNull(1)
        )
    }
}
