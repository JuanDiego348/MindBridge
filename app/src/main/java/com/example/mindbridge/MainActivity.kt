package com.example.mindbridge

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnAnonimo: Button
    private lateinit var mAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance()

        // Enlazar elementos visuales del XML
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnAnonimo = findViewById(R.id.btnAnonimo)

        // Evento botón ingreso por correo
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                loginConCorreo(email, password)
            } else {
                Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show()
            }
        }

        // Evento botón ingreso anónimo
        btnAnonimo.setOnClickListener {
            loginAnonimo()
        }
    }

    // Verificar si ya existe una sesión activa al abrir la aplicación
    override fun onStart() {
        super.onStart()
        val currentUser = mAuth.currentUser
        if (currentUser != null) {
            irAHome()
        }
    }

    private fun loginConCorreo(email: String, password: String) {
        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "¡Ingreso exitoso!", Toast.LENGTH_SHORT).show()
                    irAHome()
                } else {
                    val error = task.exception?.localizedMessage ?: "Error al ingresar"
                    Toast.makeText(this, "Error: $error", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun loginAnonimo() {
        mAuth.signInAnonymously()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Ingreso anónimo exitoso", Toast.LENGTH_SHORT).show()
                    irAHome()
                } else {
                    val error = task.exception?.localizedMessage ?: "Error en el ingreso anónimo"
                    Toast.makeText(this, "Error: $error", Toast.LENGTH_LONG).show()
                }
            }
    }

    // Función para cambiar de pantalla
    private fun irAHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish() // Cierra MainActivity para evitar volver atrás al autenticarse
    }
}