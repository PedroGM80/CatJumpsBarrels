package dev.pgm.game.data.storage

import android.content.Context
import android.content.SharedPreferences

/**
 * Almacenamiento en SharedPreferences. Hay que llamar a [init] desde la Activity
 * antes de usarlo; sin init el juego funciona pero no guarda nada.
 */
actual object DataStorage {

    private const val FILE = "catjumpbarrels"
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    }

    actual fun read(key: String): String? = prefs?.getString(key, null)

    actual fun write(key: String, data: String) {
        prefs?.edit()?.putString(key, data)?.apply()
    }

    actual fun delete(key: String) {
        prefs?.edit()?.remove(key)?.apply()
    }

    actual fun exists(key: String): Boolean = prefs?.contains(key) == true
}
