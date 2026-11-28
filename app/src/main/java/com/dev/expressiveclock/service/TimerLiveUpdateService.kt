package com.dev.expressiveclock.service

import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.annotation.RequiresApi
import com.dev.expressiveclock.alarm.ClockNotifications
import com.dev.expressiveclock.core.ClockTimer
import com.dev.expressiveclock.core.Stopwatch
import com.dev.expressiveclock.core.TimerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class TimerLiveUpdateService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val mode = intent?.getStringExtra(EXTRA_MODE) ?: MODE_TIMER
        val running = when (mode) {
            MODE_TIMER -> {
                val t = Companion.timer
                t != null && t.state != TimerState.FINISHED
            }
            MODE_STOPWATCH -> {
                val s = Companion.stopwatch
                s != null
            }
            else -> false
        }
        if (!running) {
            stopSelf()
            return START_NOT_STICKY
        }

        isRunning = true
        val notificationId = if (mode == MODE_TIMER) ClockNotifications.ID_TIMER else ClockNotifications.ID_STOPWATCH
        val notification = if (mode == MODE_TIMER) {
            ClockNotifications.showTimer(this, Companion.timer!!)
        } else {
            ClockNotifications.showStopwatch(this, Companion.stopwatch!!)
        }
        startForeground(notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)

        job?.cancel()
        job = scope.launch {
            while (isActive && isRunning) {
                delay(1.seconds)
                if (!isRunning) break
                val n = if (mode == MODE_TIMER) {
                    val t = Companion.timer
                    if (t == null || t.state == TimerState.FINISHED) {
                        ClockNotifications.hideTimer(this@TimerLiveUpdateService)
                        break
                    }
                    if (t.state != TimerState.RUNNING) {
                        // Paused: keep service alive, no refresh needed.
                        null
                    } else {
                        val remainingMs = t.remaining(SystemClock.elapsedRealtime()).toMillis()
                        if (remainingMs <= 0) {
                            ClockNotifications.hideTimer(this@TimerLiveUpdateService)
                            break
                        }
                        ClockNotifications.showTimer(this@TimerLiveUpdateService, t)
                    }
                } else {
                    val s = stopwatch ?: break
                    if (s.running) {
                        ClockNotifications.showStopwatch(this@TimerLiveUpdateService, s)
                    } else {

                    }
                }
            }
            stopSelf()
        }
        activeJob = job

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        isRunning = false
        activeJob?.cancel()
        activeJob = null
        job?.cancel()
        scope.cancel()
        stopForeground(Service.STOP_FOREGROUND_DETACH)
        super.onDestroy()
    }

    companion object {
        @Volatile
        var isRunning: Boolean = false
        var timer: ClockTimer? = null
        var stopwatch: Stopwatch? = null
        private var activeJob: Job? = null

        const val EXTRA_MODE = "mode"
        const val MODE_TIMER = "timer"
        const val MODE_STOPWATCH = "stopwatch"

        fun startTimer(context: Context, timer: ClockTimer) {
            Companion.timer = timer
            isRunning = true
            val intent = Intent(context, TimerLiveUpdateService::class.java).putExtra(EXTRA_MODE, MODE_TIMER)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun startStopwatch(context: Context, stopwatch: Stopwatch) {
            Companion.stopwatch = stopwatch
            isRunning = true
            val intent = Intent(context, TimerLiveUpdateService::class.java).putExtra(EXTRA_MODE, MODE_STOPWATCH)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            isRunning = false
            activeJob?.cancel()
            activeJob = null
            context.stopService(Intent(context, TimerLiveUpdateService::class.java))
        }
    }
}