package cl.saba.operaciones.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import cl.saba.operaciones.MainActivity
import cl.saba.operaciones.R
import cl.saba.operaciones.domain.Incident

class IncidentNotifications(private val context: Context){
    private val preferences = context.getSharedPreferences("sau_followups", Context.MODE_PRIVATE)
    private val manager = context.getSystemService(NotificationManager::class.java)

    init{
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel("seguimientos", "Seguimientos del SAC", NotificationManager.IMPORTANCE_DEFAULT))
    }

    fun showNewFollowups(incidents: List<Incident>){
        incidents.forEach { incident ->
            val previous = preferences.getLong(incident.reference, -1)
            val latest = incident.events.maxOfOrNull { it.id } ?: 0
            if (previous >= 0 && (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)){
                incident.events.filter { it.type == "SEGUIMIENTO" && it.id > previous }.forEach { event ->
                    val intent = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                    manager.notify(event.id.toInt(), NotificationCompat.Builder(context, "seguimientos").setSmallIcon(R.drawable.ic_notification).setContentTitle("Seguimiento del incidente ${incident.reference}").setContentText(event.message).setStyle(NotificationCompat.BigTextStyle().bigText(event.message)).setContentIntent(intent).setAutoCancel(true).build())
                }
            }
            preferences.edit().putLong(incident.reference, latest).apply()
        }
    }
}
