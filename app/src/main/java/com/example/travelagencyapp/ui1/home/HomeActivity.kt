package com.example.travelagencyapp.ui1.home

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.travelagencyapp.R
import com.example.travelagencyapp.ui1.destinos.DestinoAdapter
import com.example.travelagencyapp.ui1.destinos.AddDestinoActivity
import com.example.travelagencyapp.ui1.destinos.Destino
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import androidx.recyclerview.widget.ItemTouchHelper
import android.widget.Toast
import com.example.travelagencyapp.ui1.destinos.EditDestinoActivity



class HomeActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var lista: MutableList<Destino>
    private lateinit var adapter: DestinoAdapter
    private lateinit var database: DatabaseReference

    private lateinit var btnAdd: com.google.android.material.floatingactionbutton.FloatingActionButton
    private lateinit var tvUser: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // 🔹 Inicializar vistas
        recycler = findViewById(R.id.recyclerDestinos)
        btnAdd = findViewById(R.id.btnAddDestino)
        tvUser = findViewById(R.id.tvUser)

        // 🔹 Usuario actual
        val user = FirebaseAuth.getInstance().currentUser
        tvUser.text = "Bienvenido: ${user?.email ?: "Usuario"}"

        // 🔹 RecyclerView
        lista = mutableListOf()
        adapter = DestinoAdapter(lista) { destino ->
            val intent = Intent(this, EditDestinoActivity::class.java)
            intent.putExtra("id", destino.id)
            intent.putExtra("nombre", destino.nombre)
            intent.putExtra("descripcion", destino.descripcion)
            intent.putExtra("precio", destino.precio)
            startActivity(intent)
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // 🔹 Firebase referencia
        database = FirebaseDatabase.getInstance().getReference("destinos")

        cargarDatos()

        // 🔹 Botón agregar
        btnAdd.setOnClickListener {
            startActivity(Intent(this, AddDestinoActivity::class.java))
        }

        // 🔥 SWIPE PARA ELIMINAR
        val itemTouchHelper = ItemTouchHelper(
            object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ) = false

                override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {

                    val posicion = viewHolder.adapterPosition
                    val destino = lista[posicion]

                    if (destino.id.isNotEmpty()) {
                        database.child(destino.id).removeValue()
                    }

                    Toast.makeText(this@HomeActivity, "🗑 Eliminado", Toast.LENGTH_SHORT).show()
                }
            }
        )

        itemTouchHelper.attachToRecyclerView(recycler)

        // 🔻 BOTTOM NAVIGATION
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)

        bottomNav.setOnItemSelectedListener {

            when (it.itemId) {

                R.id.nav_home -> true

                R.id.nav_add -> {
                    startActivity(Intent(this, AddDestinoActivity::class.java))
                    true
                }

                R.id.nav_profile -> {
                    Toast.makeText(this, "Perfil próximamente", Toast.LENGTH_SHORT).show()
                    true
                }

                else -> false
            }
        }
    }

    private fun cargarDatos() {
        database.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {
                lista.clear()

                for (dato in snapshot.children) {
                    val destino = dato.getValue(Destino::class.java)
                    if (destino != null) {
                        lista.add(destino)
                    }
                }

                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                // Manejo de error opcional
            }
        })
    }
}