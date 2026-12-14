package com.example.pisochollo.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pisochollo.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.auth

class RegisterActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etRepeatPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var btnVolverLogin: Button
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        init()
        start()
    }

    private fun init() {
        etEmail = findViewById(R.id.etEmailRegister)
        etPassword = findViewById(R.id.etPassRegister)
        etRepeatPassword = findViewById(R.id.etRepeatPassRegister)
        btnRegister = findViewById(R.id.btnRegisterConfirm)
        btnVolverLogin = findViewById(R.id.btnVolverLogin)
        auth = Firebase.auth
    }

    private fun start() {
        btnRegister.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()
            val repeatPass = etRepeatPassword.text.toString().trim()

            if (email.isEmpty() || pass.isEmpty() || repeatPass.isEmpty() || pass != repeatPass) {
                Toast.makeText(this, "Campos vacíos o las contraseñas no coinciden", Toast.LENGTH_LONG).show()
            } else {
                registerUser(email, pass) { result, msg ->
                    Toast.makeText(this@RegisterActivity, msg, Toast.LENGTH_LONG).show()
                    if (result) {
                        startActivityLogin()
                    }
                }
            }
        }

        btnVolverLogin.setOnClickListener {
            startActivityLogin()
        }
    }

    private fun startActivityLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun registerUser(email: String, pass: String, onResult: (Boolean, String) -> Unit) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    user?.sendEmailVerification()
                        ?.addOnCompleteListener { taskVerification ->
                            val msg = if (taskVerification.isSuccessful) {
                                "Usuario registrado. Verifica tu correo antes de iniciar sesión"
                            } else {
                                "Usuario registrado, pero falló el envío: ${taskVerification.exception?.message}"
                            }
                            auth.signOut()
                            onResult(true, msg)
                        }
                        ?.addOnFailureListener { exception ->
                            Log.e("RegisterActivity", "Fallo al enviar verificación: ${exception.message}")
                            onResult(false, "No se pudo enviar el correo de verificación: ${exception.message}")
                        }
                } else {
                    try {
                        throw task.exception ?: Exception("Error desconocido")
                    } catch (e: FirebaseAuthUserCollisionException) {
                        onResult(false, "Ese usuario ya existe")
                    } catch (e: FirebaseAuthWeakPasswordException) {
                        onResult(false, "La contraseña es débil (mínimo 6 caracteres)")
                    } catch (e: FirebaseAuthInvalidCredentialsException) {
                        onResult(false, "El correo electrónico no es válido")
                    } catch (e: Exception) {
                        onResult(false, e.message.toString())
                    }
                }
            }
    }
}
