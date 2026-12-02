package com.example.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.ScholarDatabase
import com.example.data.local.UserPreferences
import com.example.data.network.OfficialPortalSyncClient
import com.example.data.repository.OpportunityRepository
import com.example.util.DateUtils
import com.example.util.NotificationHelper
import java.util.concurrent.TimeUnit

class DailyOpportunitySyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val db = ScholarDatabase.getInstance(applicationContext)
        val prefs = UserPreferences(applicationContext)
        val repository = OpportunityRepository(
            dao = db.opportunityDao(),
            syncClient = OfficialPortalSyncClient(),
            preferences = prefs
        )

        repository.ensureSeeded()
        repository.syncOfficialPortals()

        val settings = prefs.getSettingsOnce()
        val today = DateUtils.todayIso()
        val all = repository.getAllOpportunitiesSnapshot()

        val candidates = all.filter { item ->
            val days = item.daysRemaining()
            val withinLead = days in 0L..14L && (
                item.alertsEnabled || (settings.notifyUrgentAll && days <= 7L)
            )
            val matchesLeadDay = settings.leadDays.contains(days.toInt()) || days <= 1L
            val notNotifiedToday = item.lastNotifiedDateIso != today
            withinLead && matchesLeadDay && notNotifiedToday
        }

        candidates.take(3).forEach { opp ->
            NotificationHelper.postDeadlineAlert(applicationContext, opp)
            repository.markNotifiedToday(opp.id, today)
        }

        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "scholar_pulse_daily_sync"

        fun scheduleDailySync(context: Context) {
            val request = PeriodicWorkRequestBuilder<DailyOpportunitySyncWorker>(
                24, TimeUnit.HOURS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancelDailySync(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
        }
    }
}
