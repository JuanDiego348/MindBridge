package com.example.mindbridge

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class ProfileActivity : AppCompatActivity() {

    private lateinit var tvCorreo: TextView
    private lateinit var tvUid: TextView
    private lateinit var tvTipo: TextView
    private lateinit var btnCerrarSesion: Button

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        tvCorreo = findViewById(R.id.tvCorreo)
        tvUid = findViewById(R.id.tvUid)
        tvTipo = findViewById(R.id.tvTipo)
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion)

        auth = FirebaseAuth.getInstance()

        mostrarDatosUsuario()

        btnCerrarSesion.setOnClickListener {

            auth.signOut()

            val intent = Intent(
                this,
                MainActivity::class.java
            )

            startActivity(intent)
            finish()
        }
    }

    private fun mostrarDatosUsuario() {

        val usuario = auth.currentUser

        if (usuario != null) {

            tvUid.text = "UID: ${usuario.uid}"

            if (usuario.isAnonymous) {

                tvCorreo.text =
                    "Correo: Usuario Anónimo"

                tvTipo.text =
                    "Tipo de acceso: Anónimo"

            } else {

                tvCorreo.text =
                    "Correo: ${usuario.email}"

                tvTipo.text =
                    "Tipo de acceso: Correo Electrónico"
            }
        }
    }
}