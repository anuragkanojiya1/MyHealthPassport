package com.anuragkanojiya.myhealthpassport.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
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
import androidx.glance.color.ColorProvider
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
import com.anuragkanojiya.myhealthpassport.domain.model.UserHealthData
import com.anuragkanojiya.myhealthpassport.domain.repository.HealthRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

object HealthChartWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Single

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun healthRepository(): HealthRepository
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val latestData = try {
            val appContext = context.applicationContext
            val entryPoint = EntryPointAccessors.fromApplication(appContext, WidgetEntryPoint::class.java)
            val repository = entryPoint.healthRepository()
            repository.getLatestHealthData()
        } catch (e: Exception) {
            android.util.Log.e("HealthChartWidget", "Error getting health repository for widget", e)
            null
        }

        provideContent {
            HealthChartContent(context = context, data = latestData)
        }
    }
}

@Composable
fun HealthChartContent(context: Context, data: UserHealthData?) {
    val backgroundColor = ColorProvider(
        day = Color(0xFFFFFFFF),
        night = Color(0xFF151C28)
    )
    val subtitleColor = ColorProvider(
        day = Color(0xFF64748B),
        night = Color(0xFF94A3B8)
    )
    val primaryAccentColor = ColorProvider(
        day = Color(0xFF0284C7),
        night = Color(0xFF38BDF8)
    )
    val bpColor = ColorProvider(
        day = Color(0xFFD32F2F),
        night = Color(0xFFFF6B6B)
    )
    val sugarColor = ColorProvider(
        day = Color(0xFFD97706),
        night = Color(0xFFFFD93D)
    )
    val medsColor = ColorProvider(
        day = Color(0xFF2E7D32),
        night = Color(0xFF6BCB77)
    )

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(backgroundColor)
            .cornerRadius(24.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp)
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
                fontSize = 19.sp,
                color = primaryAccentColor,
                textAlign = TextAlign.Start
            )
        )

        Spacer(GlanceModifier.height(12.dp))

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
                    fontSize = 15.sp,
                    color = bpColor
                )
            )

            Spacer(GlanceModifier.height(6.dp))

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
                    fontSize = 15.sp,
                    color = sugarColor
                )
            )

            Spacer(GlanceModifier.height(6.dp))

            // Medications
            val medsList = data.medications.split(",").map { m -> m.trim() }.filter { m -> m.isNotEmpty() }.take(2)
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
                        fontSize = 15.sp,
                        color = medsColor
                    )
                )
            }
        } else {
            val noDataText = try {
                context.resources.getString(R.string.widget_no_data)
            } catch (_: Exception) {
                "No health data found."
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

