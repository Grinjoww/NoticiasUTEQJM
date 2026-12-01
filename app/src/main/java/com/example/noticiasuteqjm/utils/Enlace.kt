package com.example.noticiasuteqjm.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.Toast
import androidx.core.net.toUri

object Enlace {
    fun abrir(context: Context, url: String) {
        if (url.isBlank()) return
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No hay una app para abrir el enlace", Toast.LENGTH_SHORT).show()
        }
    }

    fun asignar(vista: View, url: String) {
        vista.setOnClickListener { abrir(it.context, url) }
    }
}
