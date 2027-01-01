package com.widgetstudio.app.worker

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.widgetstudio.app.ai.AiWidgetEngine
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.widget.DashboardWidget
import com.widgetstudio.app.widget.FocusTimerWidget
import com.widgetstudio.app.widget.QuoteWidget
import com.widgetstudio.app.widget.Slot1Widget
import com.widgetstudio.app.widget.Slot2Widget
import com.widgetstudio.app.widget.Slot3Widget
import com.widgetstudio.app.widget.TaskWidget
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class WidgetUpdateWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // Hydrate live API metrics on any active Slot widget configured with an apiUrl
            for (slotNum in 1..3) {
                val bp = WidgetStudioDataStore.getSlotBlueprint(appContext, slotNum).first()
                if (bp.archetype == WidgetArchetype.LIVE_METRIC && !bp.apiUrl.isNullOrBlank()) {
                    val fresh = AiWidgetEngine.fetchLiveApiMetric(bp.apiUrl, bp.apiJsonPath, bp.apiUnit)
                    if (fresh != null) {
                        WidgetStudioDataStore.saveSlotBlueprint(
                            appContext,
                            slotNum,
                            bp.copy(
                                primaryMetric = fresh,
                                lastUpdated = AiWidgetEngine.currentTimeLabel(),
                                lastUpdatedMillis = System.currentTimeMillis()
                            )
                        )
                    }
                }
            }

            // Refresh all 3 dynamic AI slot widgets
            Slot1Widget().updateAll(appContext)
            Slot2Widget().updateAll(appContext)
            Slot3Widget().updateAll(appContext)

            // Refresh legacy standalone widgets if placed on home screen
            val manager = GlanceAppWidgetManager(appContext)
            manager.getGlanceIds(DashboardWidget::class.java).forEach { DashboardWidget().update(appContext, it) }
            manager.getGlanceIds(TaskWidget::class.java).forEach { TaskWidget().update(appContext, it) }
            manager.getGlanceIds(FocusTimerWidget::class.java).forEach { FocusTimerWidget().update(appContext, it) }
            manager.getGlanceIds(QuoteWidget::class.java).forEach { QuoteWidget().update(appContext, it) }

            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "widget_studio_periodic_sync"
        private const val IMMEDIATE_WORK_NAME = "widget_studio_immediate_sync"

        fun schedulePeriodicSync(context: Context) {
            val constraints = Constraints.Builder().build()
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
