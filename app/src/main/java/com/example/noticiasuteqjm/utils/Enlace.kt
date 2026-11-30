package com.example.noticiasuteqjm.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.widget.TextView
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

    fun mostrar(texto: TextView, url: String) {
        texto.text = url
        texto.paintFlags = texto.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        texto.setOnClickListener { abrir(it.context, url) }
    }
}
