package com.example.rastreadorgastos

import android.content.Context
import android.content.SharedPreferences

class PreferenciasManager(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("RastreadorGastosPrefs", Context.MODE_PRIVATE)

    fun guardarPresupuesto(monto: Float) {
        sharedPreferences.edit().putFloat("presupuesto_mensual", monto).apply()
    }

    fun obtenerPresupuesto(): Float {
        return sharedPreferences.getFloat("presupuesto_mensual", 0f)
    }

    fun guardarMeta(nombre: String, monto: Float) {
        sharedPreferences.edit()
            .putString("meta_nombre", nombre)
            .putFloat("meta_monto", monto)
            .apply()
    }

    fun obtenerNombreMeta(): String {
        return sharedPreferences.getString("meta_nombre", "") ?: ""
    }

    fun obtenerMontoMeta(): Float {
        return sharedPreferences.getFloat("meta_monto", 0f)
    }

    fun guardarCategorias(categorias: List<String>) {
        val categoriasString = categorias.joinToString(",")
        sharedPreferences.edit().putString("categorias", categoriasString).apply()
    }

    fun obtenerCategorias(): List<String> {
        val categoriasString = sharedPreferences.getString("categorias",
            "Alimentación,Transporte,Entretenimiento,Salud,Educación") ?: ""
        return if (categoriasString.isEmpty()) {
            listOf()
        } else {
            categoriasString.split(",")
        }
    }

    fun agregarCategoria(nuevaCategoria: String) {
        val categoriasActuales = obtenerCategorias().toMutableList()
        if (!categoriasActuales.contains(nuevaCategoria)) {
            categoriasActuales.add(nuevaCategoria)
            guardarCategorias(categoriasActuales)
        }
    }
}