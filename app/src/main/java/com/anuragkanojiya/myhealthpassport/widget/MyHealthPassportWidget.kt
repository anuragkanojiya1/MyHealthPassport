package com.anuragkanojiya.myhealthpassport.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.anuragkanojiya.myhealthpassport.MainActivity
import com.anuragkanojiya.myhealthpassport.R
import com.anuragkanojiya.myhealthpassport.feature.health.domain.model.UserHealthData
import com.anuragkanojiya.myhealthpassport.feature.health.domain.repository.HealthRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetBackground
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetBloodPressure
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetBloodSugar
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetMedication
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetPrimary
import com.anuragkanojiya.myhealthpassport.core.designsystem.theme.WidgetSubtitle

object HealthChartWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Responsive(
        setOf(
            DpSize(130.dp, 110.dp),
            DpSize(180.dp, 160.dp),
            DpSize(250.dp, 180.dp),
            DpSize(320.dp, 240.dp),
            DpSize(400.dp, 300.dp)
        )
    )

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun healthRepository(): HealthRepository
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val (latestData, dataLoadFailed) = try {
            val appContext = context.applicationContext
            val entryPoint = EntryPointAccessors.fromApplication(appContext, WidgetEntryPoint::class.java)
            val repository = entryPoint.healthRepository()
            repository.getLatestHealthData() to false
        } catch (e: Exception) {
            android.util.Log.e("HealthChartWidget", "Error getting health repository for widget", e)
            null to true
        }

        provideContent {
            HealthChartContent(context = context, data = latestData, dataLoadFailed = dataLoadFailed)
        }
    }
}

@Composable
fun HealthChartContent(
    context: Context,
    data: UserHealthData?,
    dataLoadFailed: Boolean = false
) {
    val size = LocalSize.current
    val isCompact = size.width < 180.dp || size.height < 150.dp
    val horizontalPadding = if (size.width < 180.dp) 8.dp else 16.dp
    val titleFontSize = if (isCompact) 15.sp else 19.sp
    val detailFontSize = if (isCompact) 12.sp else 15.sp

    val backgroundColor = WidgetBackground
    val subtitleColor = WidgetSubtitle
    val primaryAccentColor = WidgetPrimary
    val bpColor = WidgetBloodPressure
    val sugarColor = WidgetBloodSugar
    val medsColor = WidgetMedication

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(backgroundColor)
            .cornerRadius(24.dp)
            .padding(horizontal = horizontalPadding, vertical = 4.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
        verticalAlignment = Alignment.Vertical.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally
    ) {
        // Header
        val titleText = try {
            "📊 " + context.resources.getString(R.string.widget_title)
        } catch (_: Exception) {
            "📊 MyHealth Stats"
        }

        Text(
            text = titleText,
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = titleFontSize,
                color = primaryAccentColor,
                textAlign = TextAlign.Start
            )
        )

        Spacer(GlanceModifier.height(if (isCompact) 4.dp else 12.dp))

        // Content
        if (data != null) {
            // Blood Pressure
            val bpText = try {
                context.resources.getString(R.string.widget_bp, data.systolicBP.toString(), data.diastolicBP.toString())
            } catch (_: Exception) {
                "🩺 BP: ${data.systolicBP}/${data.diastolicBP} mmHg"
            }

            Text(
                text = bpText,
                style = TextStyle(
                    fontWeight = FontWeight.Medium,
                    fontSize = detailFontSize,
                    color = bpColor
                )
            )

            Spacer(GlanceModifier.height(if (isCompact) 2.dp else 6.dp))

            // Sugar
            val sugarText = try {
                context.resources.getString(R.string.widget_sugar, data.bloodSugarLevel.toString())
            } catch (_: Exception) {
                "🍬 Sugar: ${data.bloodSugarLevel} mg/dL"
            }

            Text(
                text = sugarText,
                style = TextStyle(
                    fontWeight = FontWeight.Medium,
                    fontSize = detailFontSize,
                    color = sugarColor
                )
            )

            if (!isCompact) Spacer(GlanceModifier.height(6.dp))

            // Medications
            val medsList = if (isCompact) {
                emptyList()
            } else {
                data.medications.split(",").map { m -> m.trim() }.filter { m -> m.isNotEmpty() }.take(2)
            }
            if (medsList.isNotEmpty()) {
                val medsText = try {
                    context.resources.getString(R.string.widget_meds, medsList.joinToString())
                } catch (_: Exception) {
                    "💊 Meds: ${medsList.joinToString()}"
                }

                Text(
                    text = medsText,
                    style = TextStyle(
                        fontWeight = FontWeight.Medium,
                        fontSize = detailFontSize,
                        color = medsColor
                    )
                )
            }
        } else {
            val noDataText = try {
                context.resources.getString(
                    if (dataLoadFailed) R.string.widget_data_unavailable else R.string.widget_no_data
                )
            } catch (_: Exception) {
                if (dataLoadFailed) "Health data unavailable." else "No health data found."
            }

            Text(
                text = noDataText,
                style = TextStyle(
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = subtitleColor
                )
            )
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 200, heightDp = 180)
@Composable
fun HealthChartContentPreview() {
    val sampleData = UserHealthData(
        medicalID = "12345",
        name = "John Doe",
        bloodGroup = "O+",
        age = 30,
        systolicBP = 120,
        diastolicBP = 80,
        bloodSugarLevel = 95,
        medications = "Aspirin, Metformin"
    )
    GlanceTheme {
        HealthChartContent(
            context = LocalContext.current,
            data = sampleData
        )
    }
}
