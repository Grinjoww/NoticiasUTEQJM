package com.example.noticiasuteqjm

import android.os.Bundle
import android.content.res.ColorStateList
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.toColorInt
import android.widget.ImageView
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.noticiasuteqjm.data.SupabaseManager
import com.example.noticiasuteqjm.models.Noticia
import com.example.noticiasuteqjm.utils.Enlace
import com.example.noticiasuteqjm.utils.Formato
import com.example.noticiasuteqjm.utils.SupabaseErrorHandler
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

class ActNoticias : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_act_noticias)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        cargarNoticias()
    }

    private fun cargarNoticias() {
        lifecycleScope.launch {
            try {
                val noticias = SupabaseManager.client
                    .from("noticias")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        order("id", Order.ASCENDING)
                        limit(10)
                    }
                    .decodeList<Noticia>()

                val datos = noticias.map {
                    mapOf(
                        "categoria" to (it.categoria.orEmpty() to colorCategoria(it)),
                        "titulo" to it.titulo.orEmpty().trim(),
                        "imagen" to it.imagen.orEmpty(),
                        "fecha" to Formato.fecha(it.fecha_publicacion),
                        "url" to it.url.orEmpty()
                    )
                }

                val adapter = SimpleAdapter(
                    this@ActNoticias,
                    datos,
                    R.layout.item_noticia,
                    arrayOf("categoria", "titulo", "imagen", "fecha", "url"),
                    intArrayOf(R.id.txtCategoria, R.id.txtTitulo, R.id.imgPortada, R.id.txtFecha, R.id.txtEnlace)
                )

                adapter.viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                    when (view.id) {
                        R.id.txtCategoria -> {
                            val (nombre, color) = data as Pair<*, *>
                            (view as TextView).text = nombre as String
                            val fondo = color as Int
                            view.backgroundTintList = ColorStateList.valueOf(fondo)
                            // texto oscuro sobre colores claros, blanco sobre los oscuros
                            val claro = ColorUtils.calculateLuminance(fondo) > 0.35
                            view.setTextColor(if (claro) Color.BLACK else Color.WHITE)
                            true
                        }
                        R.id.imgPortada -> {
                            Glide.with(view)
                                .load(data as String)
                                .placeholder(R.color.verde_suave)
                                .error(R.drawable.logo_uteq)
                                .into(view as ImageView)
                            true
                        }
                        R.id.txtEnlace -> {
                            Enlace.asignar(view, data as String)
                            true
                        }
                        else -> false
                    }
                }

                findViewById<ListView>(R.id.lvNoticias).adapter = adapter
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@ActNoticias, e)
            }
        }
    }

    // La categoría trae su color en datos_api.objCategoriaNotc.gtColorIdentf
    private fun colorCategoria(noticia: Noticia): Int {
        val categoria = noticia.datos_api?.get("objCategoriaNotc") as? JsonObject
        val hex = (categoria?.get("gtColorIdentf") as? JsonPrimitive)?.contentOrNull
        return try {
            hex?.toColorInt() ?: Color.DKGRAY
        } catch (e: IllegalArgumentException) {
            Color.DKGRAY
        }
    }
}
