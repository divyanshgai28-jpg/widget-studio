package com.widgetstudio.app.worker

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.widget.DashboardWidget
import com.widgetstudio.app.widget.FocusTimerWidget
import com.widgetstudio.app.widget.QuoteWidget
import com.widgetstudio.app.widget.TaskWidget
import java.util.concurrent.TimeUnit

class WidgetUpdateWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // Read battery info
            val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { filter ->
                appContext.registerReceiver(null, filter)
            }
            val level: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 88
            val scale: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: 100
            val batteryPct = if (scale > 0) (level * 100 / scale) else 88
            val status: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL

            // Update in DataStore
            WidgetStudioDataStore.refreshDashboardState(appContext, batteryPct, isCharging)

            // Update active Glance widgets
            val manager = GlanceAppWidgetManager(appContext)

            val dashboardGlanceIds = manager.getGlanceIds(DashboardWidget::class.java)
            for (glanceId in dashboardGlanceIds) {
                DashboardWidget().update(appContext, glanceId)
            }

            val taskGlanceIds = manager.getGlanceIds(TaskWidget::class.java)
            for (glanceId in taskGlanceIds) {
                TaskWidget().update(appContext, glanceId)
            }

            val timerGlanceIds = manager.getGlanceIds(FocusTimerWidget::class.java)
            for (glanceId in timerGlanceIds) {
                FocusTimerWidget().update(appContext, glanceId)
            }

            val quoteGlanceIds = manager.getGlanceIds(QuoteWidget::class.java)
            for (glanceId in quoteGlanceIds) {
                QuoteWidget().update(appContext, glanceId)
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "widget_studio_periodic_sync"
        private const val IMMEDIATE_WORK_NAME = "widget_studio_immediate_sync"

        fun schedulePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .build()

            val periodicRequest = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(
                15, TimeUnit.MINUTES
            ).setConstraints(constraints).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
            )
        }

        fun enqueueImmediateSync(context: Context) {
            val immediateRequest = OneTimeWorkRequestBuilder<WidgetUpdateWorker>().build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                immediateRequest
            )
        }
    }
}
