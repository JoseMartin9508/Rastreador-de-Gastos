package com.example.rastreadorgastos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GastoAdapter(private var gastos: List<Gasto>) :
    RecyclerView.Adapter<GastoAdapter.GastoViewHolder>() {

    class GastoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCategoria: TextView = view.findViewById(R.id.tvCategoriaItem)
        val tvDescripcion: TextView = view.findViewById(R.id.tvDescripcionItem)
        val tvFechaHora: TextView = view.findViewById(R.id.tvFechaHoraItem)
        val tvMonto: TextView = view.findViewById(R.id.tvMontoItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GastoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gasto, parent, false)
        return GastoViewHolder(view)
    }

    override fun onBindViewHolder(holder: GastoViewHolder, position: Int) {
        val gasto = gastos[position]

        holder.tvCategoria.text = gasto.categoria
        holder.tvDescripcion.text = if (gasto.descripcion.isEmpty()) {
            "Sin descripción"
        } else {
            gasto.descripcion
        }
        holder.tvFechaHora.text = "${gasto.fecha} ${gasto.hora}"
        holder.tvMonto.text = "$${String.format("%.2f", gasto.monto)}"
    }

    override fun getItemCount(): Int = gastos.size

    fun actualizarGastos(nuevosGastos: List<Gasto>) {
        gastos = nuevosGastos
        notifyDataSetChanged()
    }
}