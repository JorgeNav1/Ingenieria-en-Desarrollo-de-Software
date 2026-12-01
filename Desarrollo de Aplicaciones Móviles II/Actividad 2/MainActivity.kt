// Dirección del archivo dentro del proyecto
package com.example.ringtones

// Herramientas de Android que importamos para no programar desde cero
import android.content.Intent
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
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

// Aquí representamos la ficha técnica de cada ringtone (nombre visible e ID del audio)
data class Ringtone(
    val nombre: String,
    val audioResId: Int
)

// A partir de aquí es la pantalla principal o MainActivity
class MainActivity : ComponentActivity() {

    // Herramienta para la reproducción del audio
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
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.stop()
        }
        mediaPlayer?.release()
        mediaPlayer = null

        posicionReproduciendo = -1
        adapter.notifyDataSetChanged()
    }

    // Función para reproducir los ringtones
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

    // Función para copiar el .mp3 a caché y abrir el menú de compartir de Android
    private fun compartirRingtone(nombreTono: String, audioResId: Int) {
        try {
            // Se crea la subcarpeta temporal dentro del caché de la app
            val carpetaCache = File(cacheDir, "audios_compartidos")
            if (!carpetaCache.exists()) {
                carpetaCache.mkdirs()
            }

            // Se prepara el nombre del archivo temporal
            val nombreArchivo = "${nombreTono.replace(" ", "_")}.mp3"
            val archivoTemporal = File(carpetaCache, nombreArchivo)

            // Copiamos el audio desde res/raw hacia el archivo temporal
            resources.openRawResource(audioResId).use { entrada ->
                FileOutputStream(archivoTemporal).use { salida ->
                    entrada.copyTo(salida)
                }
            }

            // Se obtiene una dirección segura mediante el FileProvider
            val uriSegura = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                archivoTemporal
            )

            // Se prepara el Intent para enviar un archivo de audio
            val intentCompartir = Intent(Intent.ACTION_SEND).apply {
                type = "audio/mpeg"
                putExtra(Intent.EXTRA_STREAM, uriSegura)
                putExtra(Intent.EXTRA_SUBJECT, "Te comparto este ringtone: $nombreTono")
                putExtra(Intent.EXTRA_TEXT, "Escucha el tono $nombreTono de JLNL Ringtones")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            // Se abre el menú nativo de Android para compartir
            val selector = Intent.createChooser(intentCompartir, "Compartir $nombreTono vía...")
            startActivity(selector)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Este bloque se ejecuta cuando el usuario cierra la app o sale de la pantalla
    override fun onDestroy() {
        super.onDestroy()
        // Apagamos y liberamos el reproductor para que no siga sonando ni gaste batería
        mediaPlayer?.release()
        mediaPlayer = null
    }

    // Adaptador que dibuja cada fila de la lista
    inner class RingtoneAdapter(private val items: List<Ringtone>) : BaseAdapter() {

        override fun getCount(): Int = items.size

        override fun getItem(position: Int): Any = items[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {

            val vista = convertView ?: LayoutInflater.from(this@MainActivity)
                .inflate(R.layout.item_ringtone, parent, false)

            val ringtone = items[position]

            // Aquí se buscan los elementos visuales de esta fila en el item_ringtone.xml
            val tvNombre = vista.findViewById<TextView>(R.id.tvNombreRingtone)
            val btnPlay = vista.findViewById<ImageButton>(R.id.btnPlay)
            val btnCompartir = vista.findViewById<ImageButton>(R.id.btnCompartir) // <--- AQUÍ INCRUSTADO (1)

            tvNombre.text = ringtone.nombre

            if (position == posicionReproduciendo) {
                btnPlay.setImageResource(android.R.drawable.ic_media_pause)
            } else {
                btnPlay.setImageResource(android.R.drawable.ic_media_play)
            }

            // Acción del botón reproducir/detener
            btnPlay.setOnClickListener {
                if (position == posicionReproduciendo) {
                    detenerAudio()
                } else {
                    reproducirAudio(ringtone.audioResId, position)
                }
            }

            // Acción del botón Compartir
            btnCompartir.setOnClickListener {
                compartirRingtone(ringtone.nombre, ringtone.audioResId)
            }

            return vista
        }
    }
}