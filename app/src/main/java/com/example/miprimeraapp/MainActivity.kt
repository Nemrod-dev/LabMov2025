package com.example.miprimeraapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Configuración para manejar los insets del sistema (barras de estado y navegación)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Obtén referencias a los elementos de la UI definidos en activity_main.xml
        val textViewHello: TextView = findViewById(R.id.textViewHello)
        val buttonChangeText: Button = findViewById(R.id.buttonChangeText)

        // Configura un ClickListener para el botón
        buttonChangeText.setOnClickListener {
            // Cuando el botón es clickeado, cambia el texto del TextView usando recursos de strings
            textViewHello.text = getString(R.string.changed_text)
        }
    }
}