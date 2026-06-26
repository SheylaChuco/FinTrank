package com.tecsup.fintrack.data.local

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.tecsup.fintrack.MainActivity
import com.tecsup.fintrack.R
import java.util.Calendar
import com.tecsup.fintrack.data.local.NotificacionConstantes.ALARM_REQUEST_CODE
import com.tecsup.fintrack.data.local.NotificacionConstantes.CANAL_ID
import com.tecsup.fintrack.data.local.NotificacionConstantes.CANAL_NOMBRE
import com.tecsup.fintrack.data.local.NotificacionConstantes.NOTIFICACION_ID

// ─── Receptor que dispara la notificacion ────────────────────────────────────
class NotificacionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        mostrarNotificacion(context)
    }
}

// ─── Crea el canal de notificacion (RF-28) ───────────────────────────────────
fun crearCanalNotificacion(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val canal = NotificationChannel(
            CANAL_ID,
            CANAL_NOMBRE,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Recordatorios para registrar movimientos diarios"
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(canal)
    }
}

// ─── Programa la notificacion diaria (RF-30) ─────────────────────────────────
fun programarNotificacionDiaria(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    val intent = Intent(context, NotificacionReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        ALARM_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

/*

val calendario = Calendar.getInstance().apply {
    add(Calendar.MINUTE, 1)
}
*/



// Programa para las 8:00 PM todos los dias
val calendario = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 20)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    // Si ya paso las 8PM de hoy, programa para manana
    if (timeInMillis <= System.currentTimeMillis()) {
        add(Calendar.DAY_OF_YEAR, 1)
    }
}



alarmManager.setRepeating(
    AlarmManager.RTC_WAKEUP,
    calendario.timeInMillis,
    AlarmManager.INTERVAL_DAY,
    pendingIntent
)
}

// ─── Muestra la notificacion  ─────────────────────────────────────────
private fun mostrarNotificacion(context: Context) {
val intent = Intent(context, MainActivity::class.java).apply {
    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
}
val pendingIntent = PendingIntent.getActivity(
    context,
    0,
    intent,
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)

val notificacion = NotificationCompat.Builder(context, CANAL_ID)
    .setSmallIcon(R.drawable.ic_launcher_foreground)
    .setContentTitle("FinTrack 💰")
    .setContentText("¿Ya registraste tus movimientos de hoy?")
    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
    .setContentIntent(pendingIntent)
    .setAutoCancel(true)
    .build()

val manager = context.getSystemService(NotificationManager::class.java)
manager.notify(NOTIFICACION_ID, notificacion)
}