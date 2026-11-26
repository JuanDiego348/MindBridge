package com.example.mindbridge

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeActivity : AppCompatActivity() {

    private lateinit var rgEmociones: RadioGroup
    private lateinit var etNota: EditText
    private lateinit var btnGuardarEmocion: Button
    private lateinit var btnHistorial: Button
    private lateinit var btnPerfil: Button

    private lateinit var db: FirebaseFirestore
    private lateinit var mAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Inicializar Firebase
        db = FirebaseFirestore.getInstance()
        mAuth = FirebaseAuth.getInstance()

        // Enlazar vistas del XML
        rgEmociones = findViewById(R.id.rgEmociones)
        etNota = findViewById(R.id.etNota)
        btnGuardarEmocion = findViewById(R.id.btnGuardarEmocion)
        btnHistorial = findViewById(R.id.btnHistorial)
        btnPerfil = findViewById(R.id.btnPerfil)

        // Botón guardar emoción
        btnGuardarEmocion.setOnClickListener {

            val selectedId = rgEmociones.checkedRadioButtonId

            if (selectedId != -1) {

                val radioButton = findViewById<RadioButton>(selectedId)

                val emocion = radioButton.text.toString()

                val nota = etNota.text.toString().trim()

                guardarEnFirestore(emocion, nota)

            } else {

                Toast.makeText(
                    this,
                    "Selecciona una opción de ánimo",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Botón historial
        btnHistorial.setOnClickListener {

            val intent = Intent(
                this,
                HistoryActivity::class.java
            )

            startActivity(intent)
        }

        btnPerfil.setOnClickListener {

            val intent = Intent(
                this,
                ProfileActivity::class.java
            )

            startActivity(intent)
        }
    }

    private fun guardarEnFirestore(emocion: String, nota: String) {

        val userId = mAuth.currentUser?.uid ?: "Anonimo"

        val registroEmocional = hashMapOf(
            "userId" to userId,
            "emocion" to emocion,
            "nota" to nota,
            "fecha" to System.currentTimeMillis()
        )

        db.collection("diario_emociones")
            .add(registroEmocional)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "¡Registro guardado! Ganaste +10 Pts 🌟",
                    Toast.LENGTH_LONG
                ).show()

                etNota.text.clear()
                rgEmociones.clearCheck()

                ocultarTeclado()
            }
            .addOnFailureListener { e ->

                Toast.makeText(
                    this,
                    "Error al guardar en Firestore: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun ocultarTeclado() {

        val view = currentFocus

        if (view != null) {

            val imm =
                getSystemService(Context.INPUT_METHOD_SERVICE)
                        as InputMethodManager

            imm.hideSoftInputFromWindow(
                view.windowToken,
                0
            )
        }
    }
}