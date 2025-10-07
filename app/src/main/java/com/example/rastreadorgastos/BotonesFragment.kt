package com.example.rastreadorgastos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BotonesFragment : Fragment() {

    private lateinit var preferenciasManager: PreferenciasManager
    private lateinit var gastoDao: GastoDao
    private lateinit var gastoAdapter: GastoAdapter

    private lateinit var etMontoGasto: TextInputEditText
    private lateinit var spinnerCategoria: Spinner
    private lateinit var etDescripcionGasto: TextInputEditText
    private lateinit var btnRegistrarGasto: Button

    private lateinit var tvPresupuestoResumen: TextView
    private lateinit var tvGastadoResumen: TextView
    private lateinit var tvDisponibleResumen: TextView

    private lateinit var btnVerHistorial: Button
    private lateinit var btnVerInformes: Button

    private lateinit var rvGastosRecientes: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_botones, container, false)

        // Inicializar managers
        preferenciasManager = PreferenciasManager(requireContext())
        gastoDao = GastoDao(requireContext())

        // Inicializar vistas
        inicializarVistas(view)

        // Configurar spinner de categorías
        configurarSpinnerCategorias()

        // Configurar RecyclerView
        configurarRecyclerView()

        // Cargar datos
        cargarResumen()
        cargarGastosRecientes()

        // Configurar listeners
        configurarListeners()

        return view
    }

    private fun inicializarVistas(view: View) {
        etMontoGasto = view.findViewById(R.id.etMontoGasto)
        spinnerCategoria = view.findViewById(R.id.spinnerCategoria)
        etDescripcionGasto = view.findViewById(R.id.etDescripcionGasto)
        btnRegistrarGasto = view.findViewById(R.id.btnRegistrarGasto)

        tvPresupuestoResumen = view.findViewById(R.id.tvPresupuestoResumen)
        tvGastadoResumen = view.findViewById(R.id.tvGastadoResumen)
        tvDisponibleResumen = view.findViewById(R.id.tvDisponibleResumen)

        btnVerHistorial = view.findViewById(R.id.btnVerHistorial)
        btnVerInformes = view.findViewById(R.id.btnVerInformes)

        rvGastosRecientes = view.findViewById(R.id.rvGastosRecientes)
    }

    private fun configurarSpinnerCategorias() {
        val categorias = preferenciasManager.obtenerCategorias()
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categorias
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategoria.adapter = adapter
    }

    private fun configurarRecyclerView() {
        gastoAdapter = GastoAdapter(emptyList())
        rvGastosRecientes.layoutManager = LinearLayoutManager(requireContext())
        rvGastosRecientes.adapter = gastoAdapter
    }

    private fun configurarListeners() {
        btnRegistrarGasto.setOnClickListener {
            registrarGasto()
        }

        btnVerHistorial.setOnClickListener {
            Toast.makeText(requireContext(), "Función en desarrollo", Toast.LENGTH_SHORT).show()
        }

        btnVerInformes.setOnClickListener {
            Toast.makeText(requireContext(), "Función en desarrollo", Toast.LENGTH_SHORT).show()
        }
    }

    private fun registrarGasto() {
        val montoTexto = etMontoGasto.text.toString()
        val categoria = spinnerCategoria.selectedItem.toString()
        val descripcion = etDescripcionGasto.text.toString()

        if (montoTexto.isEmpty()) {
            Toast.makeText(requireContext(), "Ingresa un monto", Toast.LENGTH_SHORT).show()
            return
        }

        val monto = montoTexto.toDoubleOrNull()

        if (monto == null || monto <= 0) {
            Toast.makeText(requireContext(), "Monto inválido", Toast.LENGTH_SHORT).show()
            return
        }

        // Obtener fecha y hora actual
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val fechaActual = dateFormat.format(Date())
        val horaActual = timeFormat.format(Date())

        // Crear objeto Gasto
        val gasto = Gasto(
            monto = monto,
            categoria = categoria,
            descripcion = descripcion,
            fecha = fechaActual,
            hora = horaActual
        )

        // Guardar en base de datos
        val id = gastoDao.insertarGasto(gasto)

        if (id > 0) {
            Toast.makeText(requireContext(), "Gasto registrado", Toast.LENGTH_SHORT).show()

            // Limpiar campos
            etMontoGasto.text?.clear()
            etDescripcionGasto.text?.clear()

            // Actualizar vista
            cargarResumen()
            cargarGastosRecientes()
        } else {
            Toast.makeText(requireContext(), "Error al registrar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cargarResumen() {
        val presupuesto = preferenciasManager.obtenerPresupuesto()
        val totalGastado = gastoDao.calcularTotalGastos()
        val disponible = presupuesto - totalGastado

        tvPresupuestoResumen.text = "$${String.format("%.2f", presupuesto)}"
        tvGastadoResumen.text = "$${String.format("%.2f", totalGastado)}"
        tvDisponibleResumen.text = "Disponible: $${String.format("%.2f", disponible)}"

        // Cambiar color según disponibilidad
        tvDisponibleResumen.setTextColor(
            if (disponible >= 0) {
                resources.getColor(R.color.primary, null)
            } else {
                resources.getColor(android.R.color.holo_red_dark, null)
            }
        )
    }

    private fun cargarGastosRecientes() {
        val gastos = gastoDao.obtenerTodosLosGastos().take(5) // Últimos 5 gastos
        gastoAdapter.actualizarGastos(gastos)
    }

    override fun onResume() {
        super.onResume()
        // Recargar datos al volver al fragmento
        configurarSpinnerCategorias()
        cargarResumen()
        cargarGastosRecientes()
    }
}