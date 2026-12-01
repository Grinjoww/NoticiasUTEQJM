package com.example.noticiasuteqjm

import android.graphics.Color
import android.os.Bundle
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
import com.example.noticiasuteqjm.models.VideoYoutube
import com.example.noticiasuteqjm.utils.Enlace
import com.example.noticiasuteqjm.utils.Formato
import com.example.noticiasuteqjm.utils.SupabaseErrorHandler
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ActVideos : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_act_videos)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        cargarVideos()
    }

    private fun cargarVideos() {
        lifecycleScope.launch {
            try {
                val videos = SupabaseManager.client
                    .from("videos_youtube")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        order("id", Order.ASCENDING)
                        limit(10)
                    }
                    .decodeList<VideoYoutube>()

                val datos = videos.map {
                    mapOf(
                        "titulo" to it.titulo.orEmpty(),
                        "imagen" to (it.imagen.orEmpty() to it.url.orEmpty()),
                        "fecha" to Formato.fecha(it.fecha_publicacion),
                        "url" to it.url.orEmpty()
                    )
                }

                val adapter = SimpleAdapter(
                    this@ActVideos,
                    datos,
                    R.layout.item_video,
                    arrayOf("titulo", "imagen", "fecha", "url"),
                    intArrayOf(R.id.txtTitulo, R.id.imgPortada, R.id.txtFecha, R.id.txtEnlace)
                )

                adapter.viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                    when (view.id) {
                        R.id.imgPortada -> {
                            Glide.with(view)
                                .load((data as Pair<*, *>).first as String)
                                .placeholder(R.color.verde_suave)
                                .error(R.drawable.logo_uteq)
                                .into(view as ImageView)
                            val enlace = (data as Pair<*, *>).second as String
                            view.setOnClickListener { Enlace.abrir(this@ActVideos, enlace) }
                            true
                        }
                        R.id.txtEnlace -> {
                            Enlace.asignar(view, data as String)
                            true
                        }
                        else -> false
                    }
                }

                findViewById<ListView>(R.id.lvVideos).adapter = adapter
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@ActVideos, e)
            }
        }
    }
}
