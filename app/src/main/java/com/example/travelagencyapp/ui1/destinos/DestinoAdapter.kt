package com.example.travelagencyapp.ui1.destinos

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.travelagencyapp.R

class DestinoAdapter(
    private val lista: List<Destino>,
    private val onClick: (Destino) -> Unit
    ) :
    RecyclerView.Adapter<DestinoAdapter.ViewHolder>() {
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nombre: TextView = itemView.findViewById(R.id.tvNombre)
        val descripcion: TextView = itemView.findViewById(R.id.tvDescripcion)
        val precio: TextView = itemView.findViewById(R.id.tvPrecio)

        val img: ImageView = itemView.findViewById(R.id.imgDestino)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_destino, parent, false)
        return ViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val destino = lista[position]

        holder.itemView.setOnClickListener {
            onClick(destino)
        }
        holder.nombre.text = destino.nombre
        holder.descripcion.text = destino.descripcion
        holder.precio.text = "$${destino.precio}"

        // 📸 AQUÍ VA GLIDE
        Glide.with(holder.itemView.context)
            .load(destino.imagen)
            .into(holder.img)

        // ✏️ CLICK PARA EDITAR
        holder.itemView.setOnClickListener {
            onClick(destino)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, AddDestinoActivity::class.java)
            intent.putExtra("id", destino.id)
            intent.putExtra("nombre", destino.nombre)
            intent.putExtra("descripcion", destino.descripcion)
            intent.putExtra("precio", destino.precio) // 🔥 ESTE ES EL QUE FALTABA
            holder.itemView.context.startActivity(intent)
        }


    }

    override fun getItemCount(): Int = lista.size


}