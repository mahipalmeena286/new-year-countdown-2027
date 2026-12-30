package com.grandcelebration.newyear2027.time

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import com.grandcelebration.newyear2027.model.CountdownSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

/**
 * Live device-synchronized clock engine.
 * - Aligns ticks tightly to real wall-clock second boundaries.
 * - Immediately updates when system timezone, time, or date changes.
 * - Zero drift, zero hardcoded dates.
 */
class NewYearClockEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null
    private var receiverRegistered = false

    private val _snapshot = MutableStateFlow(computeNow())
    val snapshot: StateFlow<CountdownSnapshot> = _snapshot.asStateFlow()

    private val timeChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            refreshNow()
        }
    }

    private fun computeNow(): CountdownSnapshot {
        return CountdownCalculator.calculate(
            nowInstant = Instant.now(),
            zoneId = ZoneId.systemDefault()
        )
    }

    fun refreshNow() {
        _snapshot.value = computeNow()
    }

    fun start() {
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
                addAction(Intent.ACTION_DATE_CHANGED)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.applicationContext.registerReceiver(
                    timeChangeReceiver,
                    filter,
                    Context.RECEIVER_NOT_EXPORTED
                )
            } else {
                @Suppress("DEPRECATION")
                context.applicationContext.registerReceiver(timeChangeReceiver, filter)
            }
            receiverRegistered = true
        }

        if (tickJob?.isActive == true) return
        tickJob = scope.launch {
            while (isActive) {
                val now = Instant.now()
                _snapshot.value = CountdownCalculator.calculate(now, ZoneId.systemDefault())
                // Sleep precisely until just past the next wall-clock second boundary
                val millisIntoSecond = now.toEpochMilli() % 1000L
                val sleepMs = (1000L - millisIntoSecond).coerceIn(50L, 1000L) + 12L
                delay(sleepMs)
            }
        }
    }

    fun stop() {
        tickJob?.cancel()
        tickJob = null
        if (receiverRegistered) {
            runCatching {
                context.applicationContext.unregisterReceiver(timeChangeReceiver)
            }
            receiverRegistered = false
        }
    }
}
