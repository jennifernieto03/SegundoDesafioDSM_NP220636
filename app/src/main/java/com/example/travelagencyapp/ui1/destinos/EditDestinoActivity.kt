package com.example.travelagencyapp.ui1.destinos

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.travelagencyapp.R
import com.google.firebase.database.FirebaseDatabase

class EditDestinoActivity : AppCompatActivity() {

    private lateinit var database: com.google.firebase.database.DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_destino)

        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etDescripcion = findViewById<EditText>(R.id.etDescripcion)
        val etPrecio = findViewById<EditText>(R.id.etPrecio)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)

        database = FirebaseDatabase.getInstance().getReference("destinos")

        val id = intent.getStringExtra("id") ?: ""

        etNombre.setText(intent.getStringExtra("nombre"))
        etDescripcion.setText(intent.getStringExtra("descripcion"))
        etPrecio.setText(intent.getStringExtra("precio"))

        btnGuardar.setOnClickListener {

            val destino = Destino(
                id,
                etNombre.text.toString(),
                etDescripcion.text.toString(),
                etPrecio.text.toString()
            )

            database.child(id).setValue(destino)
            Toast.makeText(this, "Actualizado", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}