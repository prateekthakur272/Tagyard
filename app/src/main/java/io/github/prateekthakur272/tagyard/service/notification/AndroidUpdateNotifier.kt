package io.github.prateekthakur272.tagyard.service.notification

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.tagyard.R
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.service.UpdateNotifier
import javax.inject.Inject

/** Extra on the launch intent asking for the Updates tab. */
const val EXTRA_OPEN_UPDATES = "open_updates"

private const val CHANNEL = "updates"
private const val NOTIFICATION_ID = 1

class AndroidUpdateNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) : UpdateNotifier {
    private val manager = NotificationManagerCompat.from(context)

    override fun show(updates: List<AppListing>): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName("App updates")
                .build(),
        )
        val channelBlocked =
            manager.getNotificationChannelCompat(CHANNEL)?.importance == NotificationManagerCompat.IMPORTANCE_NONE
        if (!manager.areNotificationsEnabled() || channelBlocked) return false

        val open = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return false
        open.putExtra(EXTRA_OPEN_UPDATES, true)
        val names = updates.joinToString { it.app.name }
        manager.notify(
            NOTIFICATION_ID,
            NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(if (updates.size == 1) "Update available" else "${updates.size} updates available")
                .setContentText(names)
                .setStyle(NotificationCompat.BigTextStyle().bigText(names))
                .setContentIntent(
                    PendingIntent.getActivity(
                        context, 0, open,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    ),
                )
                .setAutoCancel(true)
                .build(),
        )
        return true
    }

    override fun clear() = manager.cancel(NOTIFICATION_ID)
}
