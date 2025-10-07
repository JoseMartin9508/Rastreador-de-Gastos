package com.example.rastreadorgastos

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.io.File

class FotoAdapter(private var fotos: List<Foto>) :
    RecyclerView.Adapter<FotoAdapter.FotoViewHolder>() {

    class FotoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivFoto: ImageView = view.findViewById(R.id.ivFotoItem)
        val tvDescripcion: TextView = view.findViewById(R.id.tvDescripcionFotoItem)
        val tvFecha: TextView = view.findViewById(R.id.tvFechaFotoItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FotoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_foto, parent, false)
        return FotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: FotoViewHolder, position: Int) {
        val foto = fotos[position]

        // Cargar imagen desde la ruta
        val imgFile = File(foto.rutaImagen)
        if (imgFile.exists()) {
            val bitmap = BitmapFactory.decodeFile(imgFile.absolutePath)
            holder.ivFoto.setImageBitmap(bitmap)
        }

        holder.tvDescripcion.text = if (foto.descripcion.isEmpty()) {
            "Sin descripción"
        } else {
            foto.descripcion
        }

        holder.tvFecha.text = foto.fecha
    }

    override fun getItemCount(): Int = fotos.size

    fun actualizarFotos(nuevasFotos: List<Foto>) {
        fotos = nuevasFotos
        notifyDataSetChanged()
    }
}