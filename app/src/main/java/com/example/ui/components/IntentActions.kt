package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.domain.model.Opportunity
import com.example.util.DateUtils

object IntentActions {
    fun openOfficialLink(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to open link: $url", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareOpportunity(context: Context, opportunity: Opportunity) {
        val shareText = buildString {
            append("${opportunity.country.flagEmoji} ${opportunity.title}\n")
            append("${opportunity.institutionName}\n")
            append("${opportunity.fundingKind.label} • ${opportunity.stipendSummary}\n")
            append("Deadline: ${DateUtils.formatShortDate(opportunity.deadlineIso)}\n")
            append("Official Notice: ${opportunity.notificationUrl}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, opportunity.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Share Opportunity"))
    }
}
