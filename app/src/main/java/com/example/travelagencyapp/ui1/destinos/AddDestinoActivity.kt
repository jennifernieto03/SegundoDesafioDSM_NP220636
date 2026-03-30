package com.example.travelagencyapp.ui1.destinos

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.travelagencyapp.R
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DatabaseReference
import android.content.Intent
import android.app.Activity
import android.net.Uri
class AddDestinoActivity : AppCompatActivity() {

    private val PICK_IMAGE = 100
    private var imageUri: android.net.Uri? = null

    private lateinit var database: DatabaseReference
    private var destinoId: String? = null

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1 && resultCode == Activity.RESULT_OK) {
            val uri = data?.data
            // usar imagen aquí
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_destino)

        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etDescripcion = findViewById<EditText>(R.id.etDescripcion)
        val etPrecio = findViewById<EditText>(R.id.etPrecio)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)

        val btnImage = findViewById<Button>(R.id.btnImagen)

        btnImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, PICK_IMAGE)
        }

        database = FirebaseDatabase.getInstance().getReference("destinos")

        // 👉 MODO EDICIÓN
        destinoId = intent.getStringExtra("id")

        if (destinoId != null) {
            etNombre.setText(intent.getStringExtra("nombre"))
            etDescripcion.setText(intent.getStringExtra("descripcion"))
            etPrecio.setText(intent.getStringExtra("precio"))
        }

        btnGuardar.setOnClickListener {

            val nombre = etNombre.text.toString()
            val descripcion = etDescripcion.text.toString()
            val precio = etPrecio.text.toString()

            if (nombre.isEmpty() || descripcion.isEmpty() || precio.isEmpty()) {
                Toast.makeText(this, "Campos vacíos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val id = database.push().key ?: return@setOnClickListener

            // 🔥 REFERENCIA STORAGE
            val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance()
                .getReference("imagenes/$id")

            // 📸 SI HAY IMAGEN
            imageUri?.let { uri ->

                storageRef.putFile(uri).addOnSuccessListener {

                    storageRef.downloadUrl.addOnSuccessListener { downloadUri ->

                        val destino = Destino(
                            id,
                            nombre,
                            descripcion,
                            precio,
                            downloadUri.toString()
                        )

                        database.child(id).setValue(destino)

                        Toast.makeText(this, "Destino guardado con imagen", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }

            } ?: run {
                // ⚠️ SI NO HAY IMAGEN
                val destino = Destino(
                    id,
                    nombre,
                    descripcion,
                    precio,
                    ""
                )

                database.child(id).setValue(destino)

                Toast.makeText(this, "Destino guardado sin imagen", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }


}