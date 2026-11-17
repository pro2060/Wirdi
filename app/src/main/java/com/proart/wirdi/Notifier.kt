package com.proart.wirdi

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object Notifier {
    private const val CH_SILENT = "wird_silent"
    private const val CH_SND = "wird_snd_"
    private val VIB = longArrayOf(0, 400, 200, 400)

    /** قناة صامتة افتراضيًا، أو قناة بالصوت اللي اختاره المستخدم (صوت القناة مايتغيرش بعد إنشائها). */
    private fun channelId(c: Context): String {
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.deleteNotificationChannel("wird_alarm") // قناة النسخة القديمة (بصوت افتراضي)
        val s = Prefs.getSound(c)
        if (s == null) {
            if (nm.getNotificationChannel(CH_SILENT) == null) {
                val ch = NotificationChannel(CH_SILENT, "تنبيهات الورد (بدون صوت)", NotificationManager.IMPORTANCE_HIGH)
                ch.description = "تذكير الورد كل ١٥ دقيقة حتى تأكيد الإتمام"
                ch.setSound(null, null)
                ch.enableVibration(true)
                ch.vibrationPattern = VIB
                nm.createNotificationChannel(ch)
            }
            return CH_SILENT
        }
        val id = CH_SND + (s.hashCode().toLong() and 0xFFFFFFFFL)
        if (nm.getNotificationChannel(id) == null) {
            val ch = NotificationChannel(id, "تنبيهات الورد (بصوت)", NotificationManager.IMPORTANCE_HIGH)
            ch.description = "تذكير الورد كل ١٥ دقيقة حتى تأكيد الإتمام"
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            ch.setSound(Uri.parse(s), attrs)
            ch.enableVibration(true)
            ch.vibrationPattern = VIB
            nm.createNotificationChannel(ch)
        }
        for (x in nm.notificationChannels) {
            if (x.id.startsWith(CH_SND) && x.id != id) nm.deleteNotificationChannel(x.id)
        }
        return id
    }

    private fun canPost(c: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun show(c: Context, s: Int) {
        val ch = channelId(c)
        if (!canPost(c)) return
        val pages = Prefs.pagesText(Prefs.getStart(c, s))
        val open = PendingIntent.getActivity(
            c, 200 + s, Intent(c, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val done = PendingIntent.getBroadcast(
            c, 300 + s, Intent(c, ConfirmReceiver::class.java).putExtra("session", s),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(c, ch)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("وِرْدي — " + Prefs.sessionName(s))
            .setContentText("حان وقت وردك: $pages")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(open)
            .addAction(0, "تم ✓", done)
            .build()
        val nm = NotificationManagerCompat.from(c)
        nm.cancel(1000 + s)
        nm.notify(1000 + s, n)
    }

    fun showTest(c: Context) {
        val ch = channelId(c)
        if (!canPost(c)) return
        val n = NotificationCompat.Builder(c, ch)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("وِرْدي — تجربة")
            .setContentText("التنبيهات شغالة ✓")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(c).notify(999, n)
    }

    fun cancel(c: Context, s: Int) = NotificationManagerCompat.from(c).cancel(1000 + s)
}
