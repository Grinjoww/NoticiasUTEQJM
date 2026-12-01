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
import com.example.noticiasuteqjm.models.Revista
import com.example.noticiasuteqjm.utils.Enlace
import com.example.noticiasuteqjm.utils.Formato
import com.example.noticiasuteqjm.utils.SupabaseErrorHandler
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ActRevistas : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_act_revistas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        cargarRevistas()
    }

    private fun cargarRevistas() {
        lifecycleScope.launch {
            try {
                val revistas = SupabaseManager.client
                    .from("revistas")
                    .select {
                        order("anio", Order.DESCENDING)
                        order("mes", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Revista>()

                val datos = revistas.map {
                    mapOf(
                        "titulo" to it.titulo.orEmpty(),
                        "imagen" to it.imagen.orEmpty(),
                        "periodo" to Formato.periodo(it.anio, it.mes),
                        "url" to it.url.orEmpty()
                    )
                }

                val adapter = SimpleAdapter(
                    this@ActRevistas,
                    datos,
                    R.layout.item_revista,
                    arrayOf("titulo", "imagen", "periodo", "url"),
                    intArrayOf(R.id.txtTitulo, R.id.imgPortada, R.id.txtFecha, R.id.txtEnlace)
                )

                adapter.viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                    when (view.id) {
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

                findViewById<ListView>(R.id.lvRevistas).adapter = adapter
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@ActRevistas, e)
            }
        }
    }
}
