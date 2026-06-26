package com.tecsup.fintrack.data.local

import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.tecsup.fintrack.R
import com.tecsup.fintrack.data.local.NotificacionConstantes.CANAL_ID
import com.tecsup.fintrack.data.local.NotificacionConstantes.NOTIFICACION_ID

class FinTrackMessagingService : FirebaseMessagingService() {

    // ─── Se llama cuando llega una notificacion push en primer plano (RF-33) ──
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val titulo = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "FinTrack"

        val cuerpo = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: "Tienes un nuevo mensaje"

        mostrarNotificacionPush(titulo, cuerpo)
    }

    // ─── Se llama cuando Firebase genera un nuevo token (RF-32) ──────────────
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // En una app de produccion, aqui enviarias el token a tu servidor
        // Para este proyecto academico, Firebase lo gestiona automaticamente
    }

    // ─── Muestra la notificacion push en primer plano ────────────────────────
    private fun mostrarNotificacionPush(titulo: String, cuerpo: String) {
        val notificacion = NotificationCompat.Builder(this, CANAL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(titulo)
            .setContentText(cuerpo)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICACION_ID + 1, notificacion)
    }
}