package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.KunuzBookCatalog
import com.example.data.ReaderPreferencesRepository
import com.example.model.HadithTreasure
import java.util.Calendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object DailyHadithNotifier {

    const val CHANNEL_ID = "kunuz_morning_hadith_channel"
    const val NOTIFICATION_ID = 1042
    private const val ALARM_REQUEST_CODE = 2042

    const val DEEP_LINK_SCHEME = "kunuzsunnah"
    const val DEEP_LINK_HOST = "hadith"
    const val EXTRA_HADITH_ID = "extra_hadith_id"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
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

    fun featuredHadithForToday(): HadithTreasure {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val list = KunuzBookCatalog.hadiths
        return list[dayOfYear % list.size]
    }

    fun buildDeepLinkUri(hadithId: String): Uri =
        Uri.parse("$DEEP_LINK_SCHEME://$DEEP_LINK_HOST/$hadithId")

    fun extractHadithIdFromIntent(intent: Intent?): String? {
        if (intent == null) return null
        val fromExtra = intent.getStringExtra(EXTRA_HADITH_ID)
        if (!fromExtra.isNullOrBlank()) return fromExtra
        val data = intent.data ?: return null
        if (data.scheme == DEEP_LINK_SCHEME && data.host == DEEP_LINK_HOST) {
            return data.lastPathSegment
        }
        return null
    }

    fun scheduleDailyMorning(context: Context, hour: Int, minute: Int) {
        createChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(context)

        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.cancel(pendingIntent)
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            target.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelDailyMorning(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(buildAlarmPendingIntent(context))
    }

    fun showHadithNotification(context: Context, hadith: HadithTreasure = featuredHadithForToday()): Boolean {
        if (!hasNotificationPermission(context)) return false
        createChannel(context)

        val chapter = KunuzBookCatalog.chapterById(hadith.chapterId)
        val deepLinkIntent = Intent(Intent.ACTION_VIEW, buildDeepLinkUri(hadith.id), context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_HADITH_ID, hadith.id)
        }

        val contentPendingIntent = PendingIntent.getActivity(
            context,
            hadith.numberInBook,
            deepLinkIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val chapterLabel = chapter?.titleEn ?: context.getString(R.string.book_title_en)
        val title = context.getString(R.string.notif_title_prefix, hadith.titleEn)
        val expandedBody = buildString {
            append(hadith.arabicText)
            append("\n\n")
            append("“")
            append(hadith.englishText)
            append("”")
            append("\n— ")
            append(hadith.source)
            append(" • ")
            append(chapterLabel)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(hadith.englishText)
            .setSubText(chapterLabel)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(expandedBody)
                    .setBigContentTitle(title)
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .addAction(
                0,
                context.getString(R.string.notif_open_context),
                contentPendingIntent
            )
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        return true
    }

    private fun buildAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, DailyHadithReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun formatTime(hour: Int, minute: Int): String {
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val period = if (hour < 12) "AM" else "PM"
        val paddedMin = minute.toString().padStart(2, '0')
        return "$h12:$paddedMin $period"
    }
}

class DailyHadithReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        DailyHadithNotifier.showHadithNotification(context)
    }
}

class DailyHadithBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = ReaderPreferencesRepository(context.applicationContext)
                val settings = repo.getNotificationSettingsSnapshot()
                if (settings.enabled) {
                    DailyHadithNotifier.scheduleDailyMorning(
                        context = context.applicationContext,
                        hour = settings.hour,
                        minute = settings.minute
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
