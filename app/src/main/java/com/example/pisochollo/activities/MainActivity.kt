package com.example.pisochollo.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pisochollo.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tvDatosUsuario = findViewById<TextView>(R.id.tvDatosUsuario)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE)
        val usuarioRecibido = intent.getStringExtra("EXTRA_USER")
            ?: prefs.getString(LoginActivity.KEY_EMAIL, "Invitado")

        tvDatosUsuario.text = usuarioRecibido

        btnLogout.setOnClickListener {
            cerrarSesion()
        }
    }

    private fun cerrarSesion() {
        // 1. Cerrar sesión en Firebase
        Firebase.auth.signOut()

        // 2. Borrar SharedPreferences
        val prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE)
        prefs.edit().clear().apply()

        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()

        // 3. Volver al Login
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}
