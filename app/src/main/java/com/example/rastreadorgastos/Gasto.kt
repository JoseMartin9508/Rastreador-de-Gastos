package com.example.rastreadorgastos

data class Gasto(
    val id: Long = 0,
    val monto: Double,
    val categoria: String,
    val descripcion: String,
    val fecha: String, // Formato: "yyyy-MM-dd"
    val hora: String   // Formato: "HH:mm"
)