package com.example.apkpre

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Avisos al instante para los administradores (devocional para aprobar).
 * Estos datos sólo identifican el proyecto: no son claves secretas.
 * El identificador del equipo se pide y se registra en el servidor sólo cuando entra un administrador.
 */
object AvisosFirebase {
    private const val P_TOKEN = "fcm_token"

    fun preparar(ctx: Context) {
        try {
            if (FirebaseApp.getApps(ctx).isEmpty()) {
                FirebaseApp.initializeApp(
                    ctx.applicationContext,
                    FirebaseOptions.Builder()
                        .setProjectId("app-stock-t24")
                        .setGcmSenderId("981505041106")
                        .setApplicationId("1:981505041106:android:a01d2a73d92510aa92c30b")
                        .setApiKey("AIzaSyBfpIW1P03m004qhfGLaA4xewLKI5rfBNI")
                        .build()
                )
            }
        } catch (e: Exception) {
            // Sin servicios de Google en el equipo: la app sigue igual, sin avisos al instante.
        }
    }

    /** Pide el identificador del equipo; queda guardado para cuando la app lo consulte. */
    fun pedir(ctx: Context) {
        try {
            preparar(ctx)
            FirebaseMessaging.getInstance().token.addOnSuccessListener { guardar(ctx, it) }
        } catch (e: Exception) {
        }
    }

    fun guardar(ctx: Context, token: String?) {
        if (token.isNullOrBlank()) return
        ctx.getSharedPreferences(Config.PREFS, Context.MODE_PRIVATE).edit().putString(P_TOKEN, token).apply()
    }

    fun token(ctx: Context): String {
        val t = ctx.getSharedPreferences(Config.PREFS, Context.MODE_PRIVATE).getString(P_TOKEN, "") ?: ""
        pedir(ctx)
        return t
    }
}

class ServicioAvisos : FirebaseMessagingService() {
    override fun onCreate() {
        AvisosFirebase.preparar(this)
        super.onCreate()
    }

    override fun onNewToken(token: String) = AvisosFirebase.guardar(applicationContext, token)

    override fun onMessageReceived(mensaje: RemoteMessage) {
        val d = mensaje.data
        val titulo = d["titulo"] ?: return
        Novedades.marcarAvisado(this, d["id"] ?: "")
        Notificaciones.mostrar(this, titulo, d["texto"] ?: "", 2004, d["pagina"] ?: "")
    }
}

/** Android arranca el servicio sin abrir la app: Firebase tiene que estar listo desde el principio. */
class AppPre : android.app.Application() {
    override fun onCreate() {
        super.onCreate()
        AvisosFirebase.preparar(this)
    }
}
