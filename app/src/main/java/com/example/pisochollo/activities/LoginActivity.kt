package com.example.pisochollo.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pisochollo.R
import com.example.pisochollo.activities.RegisterActivity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.auth

class LoginActivity : AppCompatActivity() {

    companion object {
        const val PREFS_NAME = "PisoCholloPrefs"
        const val KEY_EMAIL = "USER_EMAIL"
    }

    private lateinit var etUsuario: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnValidar: Button
    private lateinit var btnRegistrar: Button
    private lateinit var btnRecoverPass: Button
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val emailGuardado = prefs.getString(KEY_EMAIL, null)
        if (!emailGuardado.isNullOrEmpty()) {
            irAMainActivity(emailGuardado)
            return
        }

        setContentView(R.layout.activity_login)

        init()
        start()
    }

    private fun init() {
        etUsuario = findViewById(R.id.etUsuario)
        etPassword = findViewById(R.id.etPassword)
        btnValidar = findViewById(R.id.btnValidar)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        btnRecoverPass = findViewById(R.id.btnRecoverPass)
        auth = Firebase.auth
    }

    private fun start() {
        btnValidar.setOnClickListener {
            val email = etUsuario.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (email.isNotEmpty() && pass.isNotEmpty()) {
                startLogin(email, pass) { result, msg ->
                    Toast.makeText(this@LoginActivity, msg, Toast.LENGTH_LONG).show()
                    if (result) {
                        guardarSesionEnPreferencias(email)
                        irAMainActivity(email)
                    }
                }
            } else {
                Toast.makeText(this, "Tienes algún campo vacío", Toast.LENGTH_LONG).show()
            }
        }

        btnRegistrar.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        btnRecoverPass.setOnClickListener {
            val email = etUsuario.text.toString().trim()
            if (email.isNotEmpty()) {
                recoverPassword(email) { result, msg ->
                    Toast.makeText(this@LoginActivity, msg, Toast.LENGTH_LONG).show()
                    if (!result) {
                        etUsuario.setText("")
                    }
                }
            } else {
                Toast.makeText(this, "Escribe tu email arriba para recuperar la contraseña", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun guardarSesionEnPreferencias(email: String) {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        prefs.edit().putString(KEY_EMAIL, email).apply()
    }

    private fun irAMainActivity(email: String) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("EXTRA_USER", email)
        startActivity(intent)
        finish()
    }

    private fun recoverPassword(email: String, onResult: (Boolean, String) -> Unit) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { taskResetEmail ->
                if (taskResetEmail.isSuccessful) {
                    onResult(true, "Te hemos enviado un correo para restaurar tu contraseña")
                } else {
                    val msg = try {
                        throw taskResetEmail.exception ?: Exception("Error de reseteo inesperado")
                    } catch (e: FirebaseAuthInvalidCredentialsException) {
                        "El formato del email es incorrecto"
                    } catch (e: Exception) {
                        e.message.toString()
                    }
                    onResult(false, msg)
                }
            }
    }

    private fun startLogin(user: String, pass: String, onResult: (Boolean, String) -> Unit) {
        auth.signInWithEmailAndPassword(user, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val posibleUser = auth.currentUser
                    if (posibleUser?.isEmailVerified == true) {
                        onResult(true, "Usuario logueado satisfactoriamente")
                    } else {
                        auth.signOut()
                        onResult(false, "Debes verificar tu correo antes de loguearte")
                    }
                } else {
                    val msg = try {
                        throw task.exception ?: Exception("Error desconocido")
                    } catch (e: FirebaseAuthInvalidUserException) {
                        "El usuario no existe o está deshabilitado"
                    } catch (e: FirebaseAuthInvalidCredentialsException) {
                        "Usuario no existe o contraseña incorrecta"
                    } catch (e: Exception) {
                        e.message.toString()
                    }
                    onResult(false, msg)
                }
            }
    }
}
