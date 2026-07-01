package com.Sjshi763.old.phone.see

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DailyNoteWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "com.Sjshi763.old.phone.see.UPDATE_WIDGET") {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, DailyNoteWidget::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val prefs = context.getSharedPreferences("mihoyo_prefs", Context.MODE_PRIVATE)
        val currentResin = prefs.getInt("current_resin", 0)
        val maxResin = prefs.getInt("max_resin", 160)
        val recoveryTime = prefs.getString("recovery_time", "--") ?: "--"
        val lastUpdate = prefs.getLong("last_update", 0L)

        val views = RemoteViews(context.packageName, R.layout.widget_daily_note)
        views.setTextViewText(R.id.text_resin, "$currentResin / $maxResin")
        
        // 简单处理回满时间显示
        val recoveryText = if (recoveryTime == "0") "已回满" else "回满需: ${formatSeconds(recoveryTime)}"
        views.setTextViewText(R.id.text_recovery, recoveryText)

        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        views.setTextViewText(R.id.text_last_update, "更新于: ${sdf.format(Date(lastUpdate))}")

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun formatSeconds(secondsStr: String): String {
        return try {
            val seconds = secondsStr.toLong()
            val h = seconds / 3600
            val m = (seconds % 3600) / 60
            String.format("%02d时%02d分", h, m)
        } catch (e: Exception) {
            secondsStr
        }
    }
}
