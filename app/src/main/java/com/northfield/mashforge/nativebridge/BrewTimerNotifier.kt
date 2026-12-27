package com.northfield.mashforge.nativebridge

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.northfield.mashforge.MainActivity
import com.northfield.mashforge.R
import com.northfield.mashforge.data.local.MashForgeDatabase
import com.northfield.mashforge.data.local.MashForgeRepository
import com.northfield.mashforge.data.prefs.PreferencesRepository
import com.northfield.mashforge.domain.engine.BrewChemistryEngine
import com.northfield.mashforge.domain.model.PresetData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object BrewTimerNotifier {

    const val CHANNEL_ID = "mashforge_brew_timer"
    const val NOTIFICATION_ID = 2501
    const val ACTION_NEXT_STEP = "com.northfield.mashforge.ACTION_NEXT_STEP"
    const val ACTION_LOG_HOP = "com.northfield.mashforge.ACTION_LOG_HOP"
    const val ACTION_STOP_TIMER = "com.northfield.mashforge.ACTION_STOP_TIMER"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notification_channel_desc)
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun showStepTimerNotification(
        context: Context,
        recipeName: String,
        stepTitle: String,
        targetTempC: Double,
        remainingSeconds: Int,
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val nextStepPending = PendingIntent.getBroadcast(
            context,
            1,
            Intent(context, BrewTimerActionReceiver::class.java).setAction(ACTION_NEXT_STEP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val logHopPending = PendingIntent.getBroadcast(
            context,
            2,
            Intent(context, BrewTimerActionReceiver::class.java).setAction(ACTION_LOG_HOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopPending = PendingIntent.getBroadcast(
            context,
            3,
            Intent(context, BrewTimerActionReceiver::class.java).setAction(ACTION_STOP_TIMER),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val endWhenMs = System.currentTimeMillis() + remainingSeconds.coerceAtLeast(0) * 1000L
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_mash_timer)
            .setContentTitle("$recipeName · $stepTitle")
            .setContentText(context.getString(R.string.notif_target_format, targetTempC))
            .setWhen(endWhenMs)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openPending)
            .addAction(0, context.getString(R.string.notif_action_next_rest), nextStepPending)
            .addAction(0, context.getString(R.string.notif_action_log_hop), logHopPending)
            .addAction(0, context.getString(R.string.notif_action_stop), stopPending)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently
        }
    }

    fun dismiss(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }
}

class BrewTimerActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(appContext)
                val repo = MashForgeRepository(MashForgeDatabase.getInstance(appContext).mashForgeDao())
                val snapshot = prefs.getSnapshot()
                val recipes = repo.getAllRecipesSnapshot().ifEmpty { PresetData.starterRecipes }
                val active = recipes.find { it.id == snapshot.activeRecipeId } ?: recipes.first()
                val mash = BrewChemistryEngine.computeStrikeWater(
                    mashTargetTempC = active.mashTargetTempC,
                    grainTempC = active.grainTempC,
                    totalGrainKg = active.grainBill.sumOf { it.weightKg },
                    mashThicknessLPerKg = active.mashThicknessLPerKg,
                    mashTunLossC = active.mashTunLossC,
                    boilVolumeLiters = active.boilVolumeLiters,
                )
                val steps = BrewChemistryEngine.buildBrewSchedule(active, mash)

                when (intent.action) {
                    BrewTimerNotifier.ACTION_STOP_TIMER -> {
                        BrewTimerNotifier.dismiss(appContext)
                    }
                    BrewTimerNotifier.ACTION_NEXT_STEP, BrewTimerNotifier.ACTION_LOG_HOP -> {
                        val nextIdx = (snapshot.activeBrewStepIndex + 1).coerceAtMost(steps.lastIndex.coerceAtLeast(0))
                        prefs.setActiveBrewStepIndex(nextIdx)
                        val step = steps.getOrNull(nextIdx)
                        if (step != null) {
                            BrewTimerNotifier.showStepTimerNotification(
                                context = appContext,
                                recipeName = active.name,
                                stepTitle = step.title,
                                targetTempC = step.targetTempC,
                                remainingSeconds = step.durationMinutes * 60,
                            )
                        }
                        BrewDayWidget.updateAllWidgets(appContext)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
