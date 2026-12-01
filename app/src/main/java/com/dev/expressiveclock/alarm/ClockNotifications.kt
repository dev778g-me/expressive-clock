package com.dev.expressiveclock.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.getSystemService
import com.dev.expressiveclock.MainActivity
import com.dev.expressiveclock.R
import com.dev.expressiveclock.core.ClockTimer
import com.dev.expressiveclock.core.Stopwatch
import com.dev.expressiveclock.core.TimerState
import com.dev.expressiveclock.core.clockFormat

object ClockNotifications {

    const val CHANNEL_ALARM = "alarm"
    const val CHANNEL_TIMER = "timer"
    const val CHANNEL_STOPWATCH = "stopwatch"

    const val ID_RINGING = 1
    const val ID_TIMER = 2
    const val ID_STOPWATCH = 3

    fun ensureChannels(context: Context) {
        val nm = context.getSystemService<NotificationManager>() ?: return

        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ALARM, "Alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "A ringing alarm"
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_TIMER, "Timers", NotificationManager.IMPORTANCE_LOW).apply {
                description = "A running timer"
                setSound(null, null)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_STOPWATCH, "Stopwatch", NotificationManager.IMPORTANCE_LOW).apply {
                description = "A running stopwatch"
                setSound(null, null)
            }
        )
    }

    fun showTimer(context: Context, timer: ClockTimer) : Notification {
        val remaining = timer.remaining(SystemClock.elapsedRealtime())
        if (remaining.toMillis() <= 0) {
            hideTimer(context)
            return Notification.Builder(context, CHANNEL_TIMER).setSmallIcon(R.drawable.ic_stat_timer).build()
        }
        val running = timer.state == TimerState.RUNNING
        val title = timer.label.ifBlank { "Timer" }
        val toggleLabel = if (running) "Pause" else "Resume"
        val pausedText = "Paused · ${remaining.clockFormat()}"
        val whenMillis = System.currentTimeMillis() + remaining.toMillis()

        val toggle = broadcast(context, ClockActionReceiver.ACTION_TIMER_TOGGLE, 20)
        val add = broadcast(context, ClockActionReceiver.ACTION_TIMER_ADD, 21)
        val cancel = broadcast(context, ClockActionReceiver.ACTION_TIMER_CANCEL, 22)

        val totalMs = timer.total.toMillis().coerceAtLeast(1).toInt()
        val remainingMs = remaining.toMillis().coerceIn(0, totalMs.toLong()).toInt()
        val progressPercent = (remainingMs * 100 / totalMs).coerceIn(0, 100)

        // if a16
        if (Build.VERSION.SDK_INT >= 36) {
            val b = Notification.Builder(context, CHANNEL_TIMER)
                .setSmallIcon(if (running)R.drawable.ic_stat_timer else R.drawable.timer_pause)
                .setContentTitle(title)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(openApp(context, TAB_TIMERS))
                .setProgress(totalMs, remainingMs, false)
                .setRequestPromotedOngoing(true)
                .addAction(Notification.Action.Builder(R.drawable.ic_stat_timer, toggleLabel, toggle).build())
                .addAction(Notification.Action.Builder(R.drawable.ic_stat_timer, "+1 min", add).build())
                .addAction(Notification.Action.Builder(R.drawable.ic_stat_timer, "Cancel", cancel).build())

            if (running) {
                b.setUsesChronometer(true)
                    .setChronometerCountDown(true)
                    .setWhen(whenMillis)
                    .setShowWhen(true)
                    .setShortCriticalText(remaining.clockFormat())
            } else {
                b.setUsesChronometer(false)
                    .setShowWhen(false)
                    .setContentText(pausedText)
            }
            post(context, ID_TIMER, b.build())
            return b.notification
        }

        // if below a16
        val b = NotificationCompat.Builder(context, CHANNEL_TIMER)
            .setSmallIcon(if (running) R.drawable.ic_stat_timer else R.drawable.timer_pause)
            .setContentTitle(title)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openApp(context, TAB_TIMERS))
            .setProgress(totalMs, remainingMs, false)
            .addAction(0, toggleLabel, toggle)
            .addAction(0, "+1 min", add)
            .addAction(0, "Cancel", cancel)

        if (running) {
            b.setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setWhen(whenMillis)
                .setShowWhen(true)
        } else {
            b.setUsesChronometer(false)
                .setShowWhen(false)
                .setContentText(pausedText)
        }
        post(context, ID_TIMER, b.build())
        return b.notification
    }
    fun hideTimer(context: Context) {
        NotificationManagerCompat.from(context).cancel(ID_TIMER)
    }

    fun showStopwatch(context: Context, sw: Stopwatch) : Notification {
        val elapsed = sw.elapsed(SystemClock.elapsedRealtime())

        if (Build.VERSION.SDK_INT >= 36) {
            val b = Notification.Builder(context, CHANNEL_STOPWATCH)
                .setSmallIcon(if (sw.running) R.drawable.stopwatch else R.drawable.stopwatch_pause)
                .setContentTitle("Stopwatch")
                .setOngoing(true)
                .setFlag(Notification.FLAG_ONGOING_EVENT, true)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(openApp(context, TAB_STOPWATCH))
                .setRequestPromotedOngoing(true)
                .setShortCriticalText(if (sw.running) elapsed.clockFormat(withHours = true) else "Paused")
                .addAction(
                    Notification.Action.Builder(
                        R.drawable.stopwatch,
                        if (sw.running) "Pause" else "Start",
                        broadcast(context, ClockActionReceiver.ACTION_SW_TOGGLE, 30),
                    ).build()
                )
                .addAction(
                    Notification.Action.Builder(
                        R.drawable.stopwatch,
                        if (sw.running) "Lap" else "Reset",
                        broadcast(
                            context,
                            if (sw.running) ClockActionReceiver.ACTION_SW_LAP else ClockActionReceiver.ACTION_SW_RESET,
                            31,
                        ),
                    ).build()
                )

            if (sw.running) {
                b.setUsesChronometer(true)
                    .setWhen(System.currentTimeMillis() - elapsed.toMillis())
                    .setShowWhen(true)
            } else {
                b.setUsesChronometer(false)
                    .setShowWhen(false)
                    .setContentText(sw.accumulated.clockFormat(withHours = true))
            }
            val n = b.build()
            post(context, ID_STOPWATCH, n)
            return n
        }

        val b = NotificationCompat.Builder(context, CHANNEL_STOPWATCH)
            .setSmallIcon(if (sw.running) R.drawable.stopwatch else R.drawable.stopwatch_pause)
            .setContentTitle("Stopwatch")
            .setOngoing(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openApp(context, TAB_STOPWATCH))
            .addAction(
                0,
                if (sw.running) "Stop" else "Start",
                broadcast(context, ClockActionReceiver.ACTION_SW_TOGGLE, 30),
            )
            .addAction(
                0,
                if (sw.running) "Lap" else "Reset",
                broadcast(
                    context,
                    if (sw.running) ClockActionReceiver.ACTION_SW_LAP else ClockActionReceiver.ACTION_SW_RESET,
                    31,
                ),
            )

        if (sw.running) {
            b.setUsesChronometer(true)
                .setWhen(System.currentTimeMillis() - sw.elapsed(SystemClock.elapsedRealtime()).toMillis())
                .setShowWhen(true)
        } else {
            b.setUsesChronometer(false)
                .setShowWhen(false)
                .setContentText(sw.accumulated.clockFormat(withHours = true))
        }
        val n = b.build()
        post(context, ID_STOPWATCH, n)
        return n
    }

    fun hideStopwatch(context: Context) {
        NotificationManagerCompat.from(context).cancel(ID_STOPWATCH)
    }

    const val TAB_ALARMS = "alarms"
    const val TAB_TIMERS = "timers"
    const val TAB_STOPWATCH = "stopwatch"
    const val EXTRA_TAB = "tab"

    fun openApp(context: Context, tab: String): PendingIntent = PendingIntent.getActivity(
        context,
        tab.hashCode(),
        Intent(context, MainActivity::class.java)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(EXTRA_TAB, tab),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    fun broadcast(context: Context, action: String, requestCode: Int, id: Long = 0L): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, ClockActionReceiver::class.java).setAction(action)
                .putExtra(AlarmReceiver.EXTRA_ID, id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun post(context: Context, id: Int, n: android.app.Notification) {
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return
        runCatching { nm.notify(id, n) }
    }
}
