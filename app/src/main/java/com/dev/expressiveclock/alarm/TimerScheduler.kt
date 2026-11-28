package com.dev.expressiveclock.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.core.content.getSystemService
import com.dev.expressiveclock.core.ClockTimer
import com.dev.expressiveclock.core.TimerState
import com.dev.expressiveclock.service.TimerLiveUpdateService

object TimerScheduler {

    fun sync(context: Context, timer: ClockTimer?) {
        val am = context.getSystemService<AlarmManager>() ?: return
        val pi = expiryIntent(context)
        am.cancel(pi)

        if (timer == null || timer.state == TimerState.FINISHED) {
            ClockNotifications.hideTimer(context)
            TimerLiveUpdateService.stop(context)
            return
        }
        if (timer.state == TimerState.RUNNING) {
            val at = timer.deadlineElapsedMillis
            if (at > SystemClock.elapsedRealtime()) {
                val inMillis = at - SystemClock.elapsedRealtime()
                val show = ClockNotifications.openApp(context, ClockNotifications.TAB_TIMERS)
                am.setAlarmClock(
                    AlarmManager.AlarmClockInfo(System.currentTimeMillis() + inMillis, show),
                    pi,
                )
            }
            TimerLiveUpdateService.startTimer(context, timer)
        } else {
            // Paused: keep the service alive so the notification survives; it posts the
            // paused state and waits for resume without refreshing.
            TimerLiveUpdateService.startTimer(context, timer)
        }
        ClockNotifications.showTimer(context, timer)
    }

    private fun expiryIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        900,
        Intent(context, AlarmReceiver::class.java).setAction(AlarmReceiver.ACTION_TIMER_EXPIRED),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
