package com.example.mindbridge

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HistoryActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private val historial = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        listView = findViewById(R.id.listViewHistorial)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        cargarHistorial()
    }

    private fun cargarHistorial() {

        val uid = auth.currentUser?.uid ?: return

        db.collection("diario_emociones")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { documents ->

                historial.clear()

                for (document in documents) {

                    val emocion =
                        document.getString("emocion") ?: ""

                    val nota =
                        document.getString("nota") ?: ""

                    historial.add(
                        "$emocion\n$nota"
                    )
                }

                val adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_list_item_1,
                    historial
                )

                listView.adapter = adapter
            }

            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Error cargando historial",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}