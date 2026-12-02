package com.example.data.network

import com.example.domain.model.SyncPortalStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class OfficialPortalSyncClient {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(7, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun verifyPortals(portals: List<SyncPortalStatus>): List<SyncPortalStatus> =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            portals.map { portal ->
                async {
                    verifySinglePortal(portal, now)
                }
            }.awaitAll()
        }

    private fun verifySinglePortal(portal: SyncPortalStatus, nowMillis: Long): SyncPortalStatus {
        return try {
            val request = Request.Builder()
                .url(portal.url)
                .head()
                .header("User-Agent", "ScholarPulse-Android/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                val code = response.code
                // Some gov portals reject HEAD with 403/405; retry lightweight GET if needed
                if (code == 405 || code == 403) {
                    val getReq = Request.Builder()
                        .url(portal.url)
                        .get()
                        .header("User-Agent", "ScholarPulse-Android/1.0")
                        .build()
                    client.newCall(getReq).execute().use { getResp ->
                        val ok = getResp.code in 200..399
                        val lastMod = getResp.header("Last-Modified")
                        portal.copy(
                            httpStatus = getResp.code,
                            isReachable = ok,
                            lastCheckedMillis = nowMillis,
                            statusNote = if (ok) {
                                lastMod?.let { "Live (Updated $it)" } ?: "Live HTTP ${getResp.code}"
                            } else {
                                "Portal returned HTTP ${getResp.code}"
                            }
                        )
                    }
                } else {
                    val ok = code in 200..399
                    val lastMod = response.header("Last-Modified")
                    portal.copy(
                        httpStatus = code,
                        isReachable = ok,
                        lastCheckedMillis = nowMillis,
                        statusNote = if (ok) {
                            lastMod?.let { "Live (Updated $it)" } ?: "Live HTTP $code"
                        } else {
                            "Portal returned HTTP $code"
                        }
                    )
                }
            }
        } catch (e: Exception) {
            portal.copy(
                httpStatus = 0,
                isReachable = false,
                lastCheckedMillis = nowMillis,
                statusNote = "Cached offline (${e.javaClass.simpleName})"
            )
        }
    }
}
