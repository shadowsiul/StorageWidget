package com.example.storagewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.widget.RemoteViews

class StorageWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        updateWidget(context, appWidgetManager, appWidgetId, newOptions)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            WidgetPrefs.remove(context, appWidgetId)
        }
    }

    companion object {
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, StorageWidgetProvider::class.java)
            )
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            options: Bundle? = null
        ) {
            val info = StorageInfo.load()
            val theme = WidgetPrefs.getTheme(context, appWidgetId)
            val layout = if (theme == WidgetTheme.DARK) {
                R.layout.widget_storage_dark
            } else {
                R.layout.widget_storage
            }

            val openConfig = PendingIntent.getActivity(
                context,
                appWidgetId,
                Intent(context, WidgetConfigActivity::class.java).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val sizes = textSizesFor(
                options ?: appWidgetManager.getAppWidgetOptions(appWidgetId)
            )

            val views = RemoteViews(context.packageName, layout).apply {
                setTextViewText(
                    R.id.widget_usage,
                    context.getString(
                        R.string.widget_usage_line,
                        StorageInfo.formatBytes(info.usedBytes),
                        StorageInfo.formatBytes(info.totalBytes)
                    )
                )
                setTextViewText(
                    R.id.widget_percent,
                    context.getString(R.string.percent_used_short, info.usedPercent)
                )
                setTextViewTextSize(R.id.widget_title, TypedValue.COMPLEX_UNIT_SP, sizes.title)
                setTextViewTextSize(R.id.widget_usage, TypedValue.COMPLEX_UNIT_SP, sizes.usage)
                setTextViewTextSize(R.id.widget_percent, TypedValue.COMPLEX_UNIT_SP, sizes.percent)
                setProgressBar(R.id.widget_progress, 100, info.usedPercent, false)
                setOnClickPendingIntent(R.id.widget_root, openConfig)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private data class TextSizes(
            val title: Float,
            val usage: Float,
            val percent: Float
        )

        private fun textSizesFor(options: Bundle?): TextSizes {
            val minWidth = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) ?: 40
            val minHeight = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT) ?: 40

            // Scale from a baseline 1x1 widget (40x40 dp).
            val widthScale = (minWidth / 40f).coerceIn(0.9f, 3.5f)
            val heightScale = (minHeight / 40f).coerceIn(0.9f, 3.5f)
            val scale = minOf(widthScale, heightScale)

            return TextSizes(
                title = (10f * scale).coerceIn(9f, 22f),
                usage = (9f * scale).coerceIn(8f, 20f),
                percent = (14f * scale).coerceIn(11f, 32f)
            )
        }
    }
}
