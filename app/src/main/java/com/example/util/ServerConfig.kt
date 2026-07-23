package com.example.util

import android.content.Context

object ServerConfig {
    private const val PREFS_NAME = "server_prefs"
    private const val KEY_IP = "server_ip"
    
    var currentIp: String = "10.0.2.2"
        private set

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        currentIp = prefs.getString(KEY_IP, "10.0.2.2") ?: "10.0.2.2"
    }

    fun saveIp(context: Context, ip: String) {
        currentIp = ip
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_IP, ip)
            .apply()
    }
}
