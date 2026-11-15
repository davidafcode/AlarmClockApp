package com.example.alarmclockapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Mensajito de prueba en el logcat, en lugar de el aviso en la app.
        Log.d("AlarmReceiver", "¡ALARMA SONANDO! El despertador ha hecho efecto.")
    }
}