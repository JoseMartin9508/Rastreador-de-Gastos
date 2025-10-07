package com.example.rastreadorgastos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText

class PerfilFragment : Fragment() {

    private lateinit var preferenciasManager: PreferenciasManager

    private lateinit var etPresupuesto: TextInputEditText
    private lateinit var btnGuardarPresupuesto: Button
    private lateinit var tvPresupuestoActual: TextView

    private lateinit var etNombreMeta: TextInputEditText
    private lateinit var etMontoMeta: TextInputEditText
    private lateinit var btnGuardarMeta: Button
    private lateinit var tvMetaActual: TextView

    private lateinit var etNuevaCategoria: TextInputEditText
    private lateinit var btnAgregarCategoria: Button
    private lateinit var tvCategorias: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_perfil, container, false)

        // Inicializar PreferenciasManager
        preferenciasManager = PreferenciasManager(requireContext())

        // Inicializar vistas
        inicializarVistas(view)

        // Cargar datos guardados
        cargarDatosGuardados()

        // Configurar listeners
        configurarListeners()

        return view
    }

    private fun inicializarVistas(view: View) {
        // Presupuesto
        etPresupuesto = view.findViewById(R.id.etPresupuesto)
        btnGuardarPresupuesto = view.findViewById(R.id.btnGuardarPresupuesto)
        tvPresupuestoActual = view.findViewById(R.id.tvPresupuestoActual)

        // Metas
        etNombreMeta = view.findViewById(R.id.etNombreMeta)
        etMontoMeta = view.findViewById(R.id.etMontoMeta)
        btnGuardarMeta = view.findViewById(R.id.btnGuardarMeta)
        tvMetaActual = view.findViewById(R.id.tvMetaActual)

        // Categorías
        etNuevaCategoria = view.findViewById(R.id.etNuevaCategoria)
        btnAgregarCategoria = view.findViewById(R.id.btnAgregarCategoria)
        tvCategorias = view.findViewById(R.id.tvCategorias)
    }

    private fun cargarDatosGuardados() {
        // Cargar presupuesto
        val presupuesto = preferenciasManager.obtenerPresupuesto()
        tvPresupuestoActual.text = "Presupuesto actual: $${String.format("%.2f", presupuesto)}"

        // Cargar meta
        val nombreMeta = preferenciasManager.obtenerNombreMeta()
        val montoMeta = preferenciasManager.obtenerMontoMeta()

        if (nombreMeta.isNotEmpty()) {
            tvMetaActual.text = "$nombreMeta: $${String.format("%.2f", montoMeta)}"
        } else {
            tvMetaActual.text = "Sin meta definida"
        }

        // Cargar categorías
        actualizarListaCategorias()
    }

    private fun configurarListeners() {
        // Botón guardar presupuesto
        btnGuardarPresupuesto.setOnClickListener {
            val montoTexto = etPresupuesto.text.toString()

            if (montoTexto.isEmpty()) {
                Toast.makeText(requireContext(), "Ingresa un monto", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val monto = montoTexto.toFloatOrNull()

            if (monto == null || monto <= 0) {
                Toast.makeText(requireContext(), "Monto inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            preferenciasManager.guardarPresupuesto(monto)
            tvPresupuestoActual.text = "Presupuesto actual: $${String.format("%.2f", monto)}"
            etPresupuesto.text?.clear()
            Toast.makeText(requireContext(), "Presupuesto guardado", Toast.LENGTH_SHORT).show()
        }

        // Botón guardar meta
        btnGuardarMeta.setOnClickListener {
            val nombre = etNombreMeta.text.toString()
            val montoTexto = etMontoMeta.text.toString()

            if (nombre.isEmpty() || montoTexto.isEmpty()) {
                Toast.makeText(requireContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val monto = montoTexto.toFloatOrNull()

            if (monto == null || monto <= 0) {
                Toast.makeText(requireContext(), "Monto inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            preferenciasManager.guardarMeta(nombre, monto)
            tvMetaActual.text = "$nombre: $${String.format("%.2f", monto)}"
            etNombreMeta.text?.clear()
            etMontoMeta.text?.clear()
            Toast.makeText(requireContext(), "Meta guardada", Toast.LENGTH_SHORT).show()
        }

        // Botón agregar categoría
        btnAgregarCategoria.setOnClickListener {
            val nuevaCategoria = etNuevaCategoria.text.toString().trim()

            if (nuevaCategoria.isEmpty()) {
                Toast.makeText(requireContext(), "Ingresa una categoría", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            preferenciasManager.agregarCategoria(nuevaCategoria)
            actualizarListaCategorias()
            etNuevaCategoria.text?.clear()
            Toast.makeText(requireContext(), "Categoría agregada", Toast.LENGTH_SHORT).show()
        }
    }

    private fun actualizarListaCategorias() {
        val categorias = preferenciasManager.obtenerCategorias()
        val categoriasTexto = categorias.joinToString("\n") { "• $it" }
        tvCategorias.text = categoriasTexto
    }
}