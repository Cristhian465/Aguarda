package com.example.aguardapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.aguardapp.feature.notificaciones.data.EXTRA_DESTINO

class MainActivity : ComponentActivity() {
    private var destino by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) destino = intent.getStringExtra(EXTRA_DESTINO)
        setContent {
            App(destinoPendiente = destino, onDestinoAbierto = { destino = null })
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        destino = intent.getStringExtra(EXTRA_DESTINO)
    }
}
