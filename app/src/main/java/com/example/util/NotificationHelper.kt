package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.Opportunity

object NotificationHelper {
    const val CHANNEL_ID = "scholar_pulse_deadline_alerts"
    const val EXTRA_OPPORTUNITY_ID = "extra_opportunity_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun postDeadlineAlert(context: Context, opportunity: Opportunity) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPPORTUNITY_ID, opportunity.id)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            opportunity.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val daysLeft = opportunity.daysRemaining()
        val urgencyTitle = when {
            daysLeft <= 0L -> "${opportunity.country.flagEmoji} Closes TODAY: ${opportunity.title}"
            daysLeft == 1L -> "${opportunity.country.flagEmoji} Closes TOMORROW: ${opportunity.title}"
            else -> "${opportunity.country.flagEmoji} $daysLeft days left: ${opportunity.title}"
        }

        val body = "${opportunity.fundingKind.label} • ${opportunity.stipendSummary} • Deadline ${DateUtils.formatShortDate(opportunity.deadlineIso)}"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(urgencyTitle)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(opportunity.id.hashCode(), notification)
    }
}
