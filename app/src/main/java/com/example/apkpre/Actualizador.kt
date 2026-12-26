package com.example.apkpre

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException

/**
 * Actualización "por aire": baja las pantallas desde GitHub y las guarda en el celular.
 * No hace falta reinstalar la APK. Los datos siguen yendo y viniendo de Apps Script.
 *
 * apk.json: {"build":"…","origen":"github"}. Si algún día hubiera que volver a la app anterior,
 * alcanza con publicar "origen":"servidor": se baja la que arma Apps Script (PRE_apiAppApk).
 */
object Actualizador {

    /** Carpeta propia de las pantallas nuevas: no se mezcla con lo descargado por versiones anteriores de la APK. */
    fun carpeta(ctx: Context): File = File(ctx.filesDir, "www3").apply { mkdirs() }

    private fun descargada(ctx: Context): Boolean = File(carpeta(ctx), "index.html").isFile

    /** Versión que se está usando: la descargada o, si no hay, la que vino incluida en la APK. */
    fun buildLocal(ctx: Context): String =
        if (descargada(ctx)) {
            ctx.getSharedPreferences(Config.PREFS, Context.MODE_PRIVATE).getString("build3", "") ?: ""
        } else {
            try {
                ctx.assets.open("www/build.txt").bufferedReader().use { it.readText().trim() }
            } catch (e: IOException) {
                ""
            }
        }

    private fun publicado(): JSONObject = JSONObject(Red.get(Config.PANTALLAS_URL + "apk.json?t=" + System.currentTimeMillis()))

    private fun delServidor(pub: JSONObject) = pub.optString("origen") == "servidor"

    /** Versión publicada en este momento. */
    fun buildPublicado(): String {
        val pub = publicado()
        if (!delServidor(pub)) return pub.optString("build", "")
        val pedido = JSONObject().put("fn", Config.FN_HUELLA).put("args", JSONArray()).toString()
        return JSONObject(Red.post(Config.API_URL, pedido)).optJSONObject("r")?.optString("huella", "") ?: ""
    }

    /** Descarga y reemplaza la app. Devuelve la versión instalada. Lanza error si falla. */
    fun descargar(ctx: Context): String {
        val pub = publicado()
        val html: String
        val build: String
        if (delServidor(pub)) {
            val pedido = JSONObject().put("fn", "PRE_apiAppApk").put("args", JSONArray()).toString()
            val respuesta = JSONObject(Red.post(Config.API_URL, pedido))
            if (!respuesta.optBoolean("ok")) throw IOException(respuesta.optString("error", "Error del servidor"))
            val json = respuesta.optJSONObject("r") ?: throw IOException("Respuesta vacía del servidor")
            if (!json.optBoolean("ok")) throw IOException(json.optString("error", "Error al armar la app"))
            html = json.optString("html", "")
            build = json.optString("build", "")
        } else {
            build = pub.optString("build", "")
            html = Red.get(Config.PANTALLAS_URL + "apk.html?v=" + build)
        }
        if (html.length < 2000 || !html.contains("<html", ignoreCase = true) || !html.trimEnd().endsWith("</html>", ignoreCase = true)) {
            throw IOException("La app llegó incompleta, probá de nuevo")
        }

        val dir = carpeta(ctx)
        val temporal = File(dir, "index.html.tmp")
        val destino = File(dir, "index.html")
        temporal.writeText(html, Charsets.UTF_8)
        if (destino.exists() && !destino.delete()) throw IOException("No se pudo reemplazar la versión anterior")
        if (!temporal.renameTo(destino)) throw IOException("No se pudo guardar la app")

        ctx.getSharedPreferences(Config.PREFS, Context.MODE_PRIVATE)
            .edit().putString("build3", build).apply()
        return build
    }
}
