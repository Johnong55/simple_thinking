package com.dongian.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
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
import com.dongian.app.MainActivity
import com.dongian.app.data.local.UserPreferencesStore
import com.dongian.app.data.repository.AssetContentRepository
import com.dongian.app.ui.navigation.MainDestination
import java.time.LocalDate

class DailyLineWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = UserPreferencesStore(context)
        val pinned = prefs.getPinnedWidgetQuoteOnce()

        val title: String
        val line: String
        val isPinned: Boolean

        if (pinned != null) {
            title = pinned.title
            line = pinned.line
            isPinned = true
        } else {
            val repo = AssetContentRepository(context)
            val item = repo.getPhilosophyForDate(LocalDate.now())
            title = item?.title ?: "Giản"
            line = item?.takeaway ?: "Hôm nay cứ làm gọn từng việc một."
            isPinned = false
        }

        provideContent {
            DailyLineWidgetContent(
                context = context,
                title = title,
                line = line,
                isPinned = isPinned
            )
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching { DailyLineWidget().updateAll(context.applicationContext) }
        }
    }
}

@Composable
private fun DailyLineWidgetContent(
    context: Context,
    title: String,
    line: String,
    isPinned: Boolean
) {
    val bgColor = ColorProvider(day = Color(0xFFFAF6F0), night = Color(0xFF23201D))
    val titleColor = ColorProvider(day = Color(0xFF4F775A), night = Color(0xFF8EC09B))
    val bodyColor = ColorProvider(day = Color(0xFF26231F), night = Color(0xFFF2ECE3))
    val pillBg = ColorProvider(day = Color(0xFFDFECE2), night = Color(0xFF283D2E))
    val pillFg = ColorProvider(day = Color(0xFF1F3826), night = Color(0xFFD5EBD9))

    val openTodayIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(MainActivity.EXTRA_START_ROUTE, MainDestination.TODAY.route)
    }

    val openUnknotIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(MainActivity.EXTRA_START_ROUTE, MainDestination.UNKNOT.route)
    }

    val headerLabel = if (isPinned) "Giản · Đang ghim" else "Giản · $title"

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgColor)
            .cornerRadius(20.dp)
            .clickable(actionStartActivity(openTodayIntent))
            .padding(14.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = headerLabel,
                style = TextStyle(
                    color = titleColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            Text(
                text = "Gỡ rối",
                style = TextStyle(
                    color = pillFg,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                modifier = GlanceModifier
                    .background(pillBg)
                    .cornerRadius(999.dp)
                    .clickable(actionStartActivity(openUnknotIntent))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        Text(
            text = "“$line”",
            style = TextStyle(
                color = bodyColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 3
        )
    }
}

class DailyLineWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyLineWidget()
}
