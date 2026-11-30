// Dirección del archivo dentro del proyecto
package com.example.ringtones

// Herramientas de Android que importamos para no programar desde cero
import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageButton
import android.widget.ListView
import android.widget.TextView
import androidx.activity.ComponentActivity

// Aquí representamos la ficha técnica de cada ringtone como por ejemplo el nombre del ringtone que verá el usuario

data class Ringtone(
    val nombre: String,
    val audioResId: Int
)

// A partir de aquí es la pantalla principal o main activity
class MainActivity : ComponentActivity() {

    // Esta es la herramienta para la reproducción del audio que importamos
    private var mediaPlayer: MediaPlayer? = null

    private var posicionReproduciendo: Int = -1

    private lateinit var adapter: RingtoneAdapter

    // Este método se ejecuta al abrir la pantalla

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        // Aquí creamos el catálogo de ringtones en una lista

        val listaRingtones = listOf(
            Ringtone("Alerta Nextel", R.raw.alerta_nextel),
            Ringtone("Auto Fantástico", R.raw.auto_fantastico_1),
            Ringtone("Bart - Ay Caramba", R.raw.bart_ay_caramba),
            Ringtone("iPhone Ding", R.raw.iphone_ding_notificacion),
            Ringtone("iPhone Notificación", R.raw.iphone_notificacion),
            Ringtone("Mario Moneda", R.raw.mario_moneda),
            Ringtone("Pacman Game Over", R.raw.pacman_game_over),
            Ringtone("Puerta de Coche", R.raw.puerta_coche_1),
            Ringtone("Teléfono Antiguo", R.raw.telefono_antiguo_ring_largo),
            Ringtone("WhatsApp Silbido", R.raw.whatsapp_silbido)
        )

        val listView = findViewById<ListView>(R.id.lvRingtones)

        adapter = RingtoneAdapter(listaRingtones)

        listView.adapter = adapter
    }

    // Esta función es para detener el audio y regresar los íconos
    private fun detenerAudio() {
        // Si el reproductor existe y está sonando, lo detenemos
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.stop()
        }
        mediaPlayer?.release()
        mediaPlayer = null

        posicionReproduciendo = -1

        adapter.notifyDataSetChanged()
    }

    // A partir de aquí es la función para reproducir los ringtones

    private fun reproducirAudio(audioResId: Int, posicion: Int) {
        detenerAudio()

        mediaPlayer = MediaPlayer.create(this, audioResId)
        posicionReproduciendo = posicion


        mediaPlayer?.setOnCompletionListener {
            detenerAudio()
        }

        mediaPlayer?.start()

        adapter.notifyDataSetChanged()
    }

    // Este bloque se ejecuta cuando el usuario cierra la app o sale de la pantalla

    override fun onDestroy() {
        super.onDestroy()
        // Apagamos y liberamos el reproductor para que no siga sonando ni gaste batería
        mediaPlayer?.release()
        mediaPlayer = null
    }

    inner class RingtoneAdapter(private val items: List<Ringtone>) : BaseAdapter() {


        override fun getCount(): Int = items.size

        override fun getItem(position: Int): Any = items[position]

        override fun getItemId(position: Int): Long = position.toLong()


        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {

            val vista = convertView ?: LayoutInflater.from(this@MainActivity)
                .inflate(R.layout.item_ringtone, parent, false)

            val ringtone = items[position]

            val tvNombre = vista.findViewById<TextView>(R.id.tvNombreRingtone)
            val btnPlay = vista.findViewById<ImageButton>(R.id.btnPlay)

            tvNombre.text = ringtone.nombre

            if (position == posicionReproduciendo) {
                btnPlay.setImageResource(android.R.drawable.ic_media_pause)
            } else {
                btnPlay.setImageResource(android.R.drawable.ic_media_play)
            }

            // Aquí se interrumpe cuando el usuario toca el botón
            btnPlay.setOnClickListener {
                if (position == posicionReproduciendo) {
                    detenerAudio()
                } else {
                    reproducirAudio(ringtone.audioResId, position)
                }
            }

            return vista
        }
    }
}
