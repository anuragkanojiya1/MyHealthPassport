package com.anuragkanojiya.myhealthpassport.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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
import androidx.glance.color.ColorProvider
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
import com.anuragkanojiya.myhealthpassport.data.local.database.AppDatabase
import com.anuragkanojiya.myhealthpassport.data.local.database.MedicationEntity
import com.anuragkanojiya.myhealthpassport.feature.medication.MedicationTimeUtils

class MedicationPlanWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = MedicationPlanWidget
}

object MedicationPlanWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val medsFromDb = try {
            val db = AppDatabase.getDatabase(context)
            val dao = db.medicationDao()
            dao.getAllMedicationsList()
        } catch (_: Exception) {
            emptyList()
        }

        val medications = if (medsFromDb.isNotEmpty()) medsFromDb else sampleMedications()
        val takenCount = medications.count { it.isTaken }
        val totalCount = medications.size
        val nextMed = medications.firstOrNull { !it.isTaken } ?: medications.firstOrNull()
        val upcomingMed = medications.filter { !it.isTaken }.getOrNull(1) ?: medications.lastOrNull()

        provideContent {
            PlanWidgetContent(
                context = context,
                takenCount = takenCount,
                totalCount = totalCount,
                nextMedication = nextMed,
                upcomingMedication = upcomingMed
            )
        }
    }
}

@Composable
fun PlanWidgetContent(
    context: Context,
    takenCount: Int,
    totalCount: Int,
    nextMedication: MedicationEntity?,
    upcomingMedication: MedicationEntity?
) {
    val progress = if (totalCount > 0) takenCount.toFloat() / totalCount else 0f
    val percentStr = "${(progress * 100).toInt()}%"
    val greetingText = MedicationTimeUtils.getDynamicGreeting("Anurag")

    val backgroundColor = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF151C28))
    val titleColor = ColorProvider(day = Color(0xFF0F172A), night = Color(0xFFFFFFFF))
    val subtitleColor = ColorProvider(day = Color(0xFF64748B), night = Color(0xFF94A3B8))
    val primaryAccentColor = ColorProvider(day = Color(0xFF0284C7), night = Color(0xFF38BDF8))
    val progressBgColor = ColorProvider(day = Color(0xFFE2E8F0), night = Color(0xFF1E293B))
    val badgeBgColor = ColorProvider(day = Color(0xFFDCFCE7), night = Color(0xFF14532D))
    val badgeTextColor = ColorProvider(day = Color(0xFF166534), night = Color(0xFF86EFAC))
    val cardBgColor = ColorProvider(day = Color(0xFFF0F9FF), night = Color(0xFF1E293B))
    val buttonBgColor = ColorProvider(day = Color(0xFF0284C7), night = Color(0xFF38BDF8))
    val buttonTextColor = ColorProvider(day = Color.White, night = Color(0xFF0F172A))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(backgroundColor)
            .cornerRadius(24.dp)
            .padding(16.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
    ) {
        // Top Row: Dynamic greeting & 2/4 taken badge
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = greetingText,
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = titleColor
                )
            )

            Spacer(modifier = GlanceModifier.defaultWeight())

            Box(
                modifier = GlanceModifier
                    .background(badgeBgColor)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$takenCount / $totalCount taken",
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = badgeTextColor
                    )
                )
            }
        }

        Spacer(GlanceModifier.height(8.dp))

        // Daily medication plan & percentage
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = "Daily medication plan",
                style = TextStyle(
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = subtitleColor
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = percentStr,
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = primaryAccentColor
                )
            )
        }

        Spacer(GlanceModifier.height(6.dp))

        // Progress bar
        LinearProgressIndicator(
            progress = progress,
            modifier = GlanceModifier.fillMaxWidth().height(6.dp).cornerRadius(3.dp),
            color = primaryAccentColor,
            backgroundColor = progressBgColor
        )

        Spacer(GlanceModifier.height(12.dp))

        // Next item card section
        nextMedication?.let { med ->
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(cardBgColor)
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
                                .background(primaryAccentColor)
                                .cornerRadius(2.dp)
                        ) {}

                        Spacer(GlanceModifier.width(10.dp))

                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = "NEXT · ${med.time}",
                                style = TextStyle(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.sp,
                                    color = primaryAccentColor
                                )
                            )
                            Spacer(GlanceModifier.height(2.dp))
                            val dosageText = if (med.dosage.isNotBlank()) " · ${med.dosage}" else ""
                            Text(
                                text = "${med.medicationName}$dosageText",
                                style = TextStyle(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = titleColor
                                )
                            )
                        }

                        Box(
                            modifier = GlanceModifier
                                .background(buttonBgColor)
                                .cornerRadius(12.dp)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .clickable(
                                    actionRunCallback<MarkMedicationTakenAction>(
                                        actionParametersOf(MarkMedicationTakenAction.medicationIdKey to med.id)
                                    )
                                )
                        ) {
                            Text(
                                text = "✓ Taken",
                                style = TextStyle(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = buttonTextColor
                                )
                            )
                        }
                    }
                }


                Spacer(GlanceModifier.height(8.dp))

                // Sub item: upcoming & remind me link
                upcomingMedication?.let { upMed ->
                    Row(
                        modifier = GlanceModifier.fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Text(
                            text = "${upMed.time} · ${upMed.medicationName}",
                            style = TextStyle(
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                color = subtitleColor
                            )
                        )
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        Text(
                            text = "Remind me",
                            style = TextStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = primaryAccentColor
                            )
                        )
                    }
                }
        }
    }
}

@OptIn(androidx.glance.preview.ExperimentalGlancePreviewApi::class)
@androidx.glance.preview.Preview(widthDp = 320, heightDp = 220)
@Composable
fun PlanWidgetContentPreview() {
    val sampleMeds = sampleMedications()
    androidx.glance.GlanceTheme {
        PlanWidgetContent(
            context = androidx.glance.LocalContext.current,
            takenCount = 1,
            totalCount = sampleMeds.size,
            nextMedication = sampleMeds.getOrNull(1),
            upcomingMedication = sampleMeds.getOrNull(2)
        )
    }
}
