package com.example.ringtones

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.activity.ComponentActivity

class SplashActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Aquí se conecta el archivo con nuestro diseño XML
        setContentView(R.layout.activity_splash)

        // Buscamos los dos textos en el XML usando sus IDs
        val tvTitulo = findViewById<TextView>(R.id.tvTitulo)
        val tvSubtitulo = findViewById<TextView>(R.id.tvSubtitulo)

        /* El translation es una propiedad visual del elemento en la pantalla. Aquí se bajaron a 100
        en el eje Y para que tenga ese efecto como de "subida" */
        tvTitulo.translationY = 100f
        tvSubtitulo.translationY = 100f

        /* Esta animación lo hace aparecer lentamente tardando 8 segundos hasta ser 100% visible
        y subir a su posición original */

        tvTitulo.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(8000)
            .start()

        /* Aquí la animación del subtitulo, en este caso ringtones empieza 1 segundo después del titulo
        tardando 8 segundos en completarse */
         */
        tvSubtitulo.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(1000)
            .setDuration(8000)
            .start()

        // Temporizador espera 8 segundos y abre MainActivity
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }, 8000)
    }
}