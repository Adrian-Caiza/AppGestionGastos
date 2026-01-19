package com.epn.expensetracker.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.epn.expensetracker.MainActivity
import com.epn.expensetracker.R

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Intent para abrir la app al tocar la notificación
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Construir la notificación usando el canal "diario_channel_id"
        // IMPORTANTE: setPriority(PRIORITY_HIGH) ayuda a que suene/vibre en versiones antiguas
        val notification = NotificationCompat.Builder(context, "diario_channel_id")
            .setSmallIcon(R.mipmap.ic_launcher_round) // Asegúrate de tener este icono o usa ic_launcher
            .setContentTitle("Recordatorio de Gastos")
            .setContentText("No olvides registrar tus gastos del día.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL) // Sonido y vibración por defecto
            .build()

        notificationManager.notify(1, notification)
    }
}