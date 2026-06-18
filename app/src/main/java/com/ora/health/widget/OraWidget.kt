package com.ora.health.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.ora.health.MainActivity

/**
 * Home-screen widget showing cycle day + phase at a glance, so users don't have to open the app
 * (a perennial review request). The discreet variant hides specifics for lock-screen privacy.
 */
class OraWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: androidx.glance.GlanceId) {
        val snapshot = WidgetSnapshot.read(context)
        provideContent {
            GlanceTheme {
                WidgetContent(snapshot)
            }
        }
    }
}

@Composable
private fun WidgetContent(s: WidgetSnapshot) {
    val bg = Color(0xFFFBF8F4)
    val sage = Color(0xFF2F5D54)
    val muted = Color(0xFF8A8175)
    val context = LocalContext.current

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bg)
            .cornerRadius(20.dp)
            .padding(16.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Ora", style = TextStyle(color = androidx.glance.unit.ColorProvider(sage),
            fontSize = 13.sp, fontWeight = FontWeight.Bold))

        when {
            !s.hasData -> {
                Text("Tap to start", style = TextStyle(
                    color = androidx.glance.unit.ColorProvider(muted), fontSize = 14.sp))
            }
            s.paused -> {
                Text("Paused 🤍", style = TextStyle(
                    color = androidx.glance.unit.ColorProvider(sage),
                    fontSize = 18.sp, fontWeight = FontWeight.Bold))
            }
            s.discreet -> {
                // Discreet: no period specifics on the home/lock screen.
                Text(if (s.cycleDay != WidgetSnapshot.NONE) "Day ${s.cycleDay}" else "Tracking",
                    style = TextStyle(color = androidx.glance.unit.ColorProvider(sage),
                        fontSize = 22.sp, fontWeight = FontWeight.Bold))
            }
            else -> {
                if (s.cycleDay != WidgetSnapshot.NONE) {
                    Text("Day ${s.cycleDay}", style = TextStyle(
                        color = androidx.glance.unit.ColorProvider(sage),
                        fontSize = 22.sp, fontWeight = FontWeight.Bold))
                }
                if (s.phaseLabel.isNotBlank()) {
                    Text(s.phaseLabel, style = TextStyle(
                        color = androidx.glance.unit.ColorProvider(muted), fontSize = 13.sp))
                }
                if (s.daysToPeriod != WidgetSnapshot.NONE) {
                    val txt = when {
                        s.daysToPeriod > 1 -> "Period in ${s.daysToPeriod}d"
                        s.daysToPeriod == 1 -> "Period tomorrow"
                        s.daysToPeriod == 0 -> "Period likely today"
                        else -> "${-s.daysToPeriod}d late"
                    }
                    Text(txt, style = TextStyle(
                        color = androidx.glance.unit.ColorProvider(muted), fontSize = 12.sp))
                }
            }
        }
    }
}

class OraWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = OraWidget()
}
