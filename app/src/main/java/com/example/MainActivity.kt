package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.ScholarPulseApp
import com.example.ui.theme.ScholarPulseTheme
import com.example.util.NotificationHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)

        val deepLinkOpportunityId = intent?.getStringExtra(NotificationHelper.EXTRA_OPPORTUNITY_ID)

        setContent {
            ScholarPulseTheme {
                ScholarPulseApp(initialOpportunityId = deepLinkOpportunityId)
            }
        }
    }
}
