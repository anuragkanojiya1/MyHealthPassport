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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.anuragkanojiya.myhealthpassport.MainActivity
import com.anuragkanojiya.myhealthpassport.R
import com.anuragkanojiya.myhealthpassport.feature.medication.data.dto.MedicationEntity
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetBackground
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetButtonContent
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetFooter
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetInactive
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetMedicationCard
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetPrimary
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetSubtitle
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetSuccessBackground
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetSuccessText
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetTaken
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetTitle
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetUpcomingBackground
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetUpcomingText

class MedicationAgendaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = MedicationAgendaWidget
}

object MedicationAgendaWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetData = loadMedicationWidgetData(context)
        val medications = widgetData.medications

        provideContent {
            AgendaWidgetContent(
                context = context,
                medications = medications.take(2),
                dataAvailable = widgetData.isAvailable
            )
        }
    }
}

@Composable
fun AgendaWidgetContent(
    context: Context,
    medications: List<MedicationEntity>,
    dataAvailable: Boolean = true
) {
    val backgroundColor = WidgetBackground
    val titleColor = WidgetTitle
    val subtitleColor = WidgetSubtitle
    val footerColor = WidgetFooter

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(backgroundColor)
            .cornerRadius(24.dp)
            .padding(16.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
    ) {
        // Header
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = "Medication checklist",
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = titleColor
                )
            )

            Spacer(modifier = GlanceModifier.defaultWeight())

            Text(
                text = "Today · ${medications.size} doses",
                style = TextStyle(
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = subtitleColor
                )
            )
        }

        Spacer(GlanceModifier.height(10.dp))

        if (medications.isEmpty()) {
            Text(
                text = when {
                    !dataAvailable -> context.getString(R.string.widget_medications_unavailable)
                    else -> context.getString(R.string.widget_no_medications)
                },
                style = TextStyle(
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = subtitleColor
                )
            )
        } else {
            val nextMed = medications.firstOrNull { !it.isTaken }
            medications.forEachIndexed { index, med ->
                AgendaRow(med = med, isNextDose = (med == nextMed && !med.isTaken))
                if (index < medications.lastIndex) {
                    Spacer(GlanceModifier.height(6.dp))
                }
            }
        }

        Spacer(GlanceModifier.defaultWeight())

        // Footer
        Text(
            text = "Use Take now to record the next dose",
            style = TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = footerColor
            ),
            modifier = GlanceModifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
fun AgendaRow(med: MedicationEntity, isNextDose: Boolean) {
    val titleColor = WidgetTitle
    val subtitleColor = WidgetSubtitle
    val takenBadgeBg = WidgetSuccessBackground
    val takenBadgeText = WidgetSuccessText
    val upcomingBadgeBg = WidgetUpcomingBackground
    val upcomingBadgeText = WidgetUpcomingText

    if (isNextDose) {
        // Active "Take now" highlighted card container
        val cardBg = WidgetMedicationCard
        val accentColor = WidgetPrimary
        val buttonBg = WidgetPrimary
        val buttonText = WidgetButtonContent

        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(cardBg)
                .cornerRadius(16.dp)
                .padding(vertical = 12.dp)
                .padding(end = 12.dp)
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                // Left vertical accent bar
                Box(
                    modifier = GlanceModifier
                        .width(3.dp)
                        .height(24.dp)
                        .background(accentColor)
                        .cornerRadius(2.dp)
                ) {}

                Spacer(GlanceModifier.width(10.dp))

                Text(
                    text = "🕒 ",
                    style = TextStyle(fontSize = 14.sp)
                )

                Spacer(GlanceModifier.width(4.dp))

                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = med.medicationName,
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = titleColor
                        )
                    )
                    val subText = buildString {
                        if (med.dosage.isNotBlank()) append(med.dosage)
                        if (med.time.isNotBlank()) {
                            if (isNotEmpty()) append(" · ")
                            append(med.time)
                        }
                    }
                    Text(
                        text = subText,
                        style = TextStyle(
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp,
                            color = subtitleColor
                        )
                    )
                }

                Box(
                    modifier = GlanceModifier
                        .background(buttonBg)
                        .cornerRadius(12.dp)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable(
                            actionRunCallback<MarkMedicationTakenAction>(
                                actionParametersOf(MarkMedicationTakenAction.medicationIdKey to med.id)
                            )
                        )
                ) {
                    Text(
                        text = "Take now",
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = buttonText
                        )
                    )
                }
            }
        }
    } else {
        // Standard Row
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            val iconStr = if (med.isTaken) "✓" else "○"
            val iconColor = if (med.isTaken) {
                WidgetTaken
            } else {
                WidgetInactive
            }

            Text(
                text = iconStr,
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = iconColor
                )
            )

            Spacer(GlanceModifier.width(8.dp))

            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = med.medicationName,
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = titleColor
                    )
                )
                val subText = buildString {
                    if (med.dosage.isNotBlank()) append(med.dosage)
                    if (med.time.isNotBlank()) {
                        if (isNotEmpty()) append(" · ")
                        append(med.time)
                    }
                }
                Text(
                    text = subText,
                    style = TextStyle(
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                        color = subtitleColor
                    )
                )
            }

            if (med.isTaken) {
                Box(
                    modifier = GlanceModifier
                        .background(takenBadgeBg)
                        .cornerRadius(12.dp)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Taken",
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = takenBadgeText
                        )
                    )
                }
            } else {
                Box(
                    modifier = GlanceModifier
                        .background(upcomingBadgeBg)
                        .cornerRadius(12.dp)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Upcoming",
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = upcomingBadgeText
                        )
                    )
                }
            }
        }
    }
}

@OptIn(androidx.glance.preview.ExperimentalGlancePreviewApi::class)
@androidx.glance.preview.Preview(widthDp = 320, heightDp = 320)
@Composable
fun AgendaWidgetContentPreview() {
    val sampleMeds = sampleMedications()
    androidx.glance.GlanceTheme {
        AgendaWidgetContent(
            context = androidx.glance.LocalContext.current,
            medications = sampleMeds.take(3)
        )
    }
}
