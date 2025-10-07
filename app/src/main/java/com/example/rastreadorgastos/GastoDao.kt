package com.example.rastreadorgastos

import android.content.ContentValues
import android.content.Context
import android.database.Cursor

class GastoDao(context: Context) {

    private val dbHelper = DatabaseHelper(context)

    // Insertar un gasto
    fun insertarGasto(gasto: Gasto): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_MONTO, gasto.monto)
            put(DatabaseHelper.COLUMN_CATEGORIA, gasto.categoria)
            put(DatabaseHelper.COLUMN_DESCRIPCION, gasto.descripcion)
            put(DatabaseHelper.COLUMN_FECHA, gasto.fecha)
            put(DatabaseHelper.COLUMN_HORA, gasto.hora)
        }

        val id = db.insert(DatabaseHelper.TABLE_GASTOS, null, values)
        db.close()
        return id
    }

    // Obtener todos los gastos
    fun obtenerTodosLosGastos(): List<Gasto> {
        val gastos = mutableListOf<Gasto>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_GASTOS,
            null,
            null,
            null,
            null,
            null,
            "${DatabaseHelper.COLUMN_FECHA} DESC, ${DatabaseHelper.COLUMN_HORA} DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val gasto = Gasto(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)),
                    monto = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MONTO)),
                    categoria = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORIA)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPCION)),
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FECHA)),
                    hora = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HORA))
                )
                gastos.add(gasto)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return gastos
    }

    // Obtener gastos por categoría
    fun obtenerGastosPorCategoria(categoria: String): List<Gasto> {
        val gastos = mutableListOf<Gasto>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_GASTOS,
            null,
            "${DatabaseHelper.COLUMN_CATEGORIA} = ?",
            arrayOf(categoria),
            null,
            null,
            "${DatabaseHelper.COLUMN_FECHA} DESC, ${DatabaseHelper.COLUMN_HORA} DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val gasto = Gasto(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)),
                    monto = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MONTO)),
                    categoria = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORIA)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPCION)),
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FECHA)),
                    hora = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HORA))
                )
                gastos.add(gasto)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return gastos
    }

    // Calcular total de gastos
    fun calcularTotalGastos(): Double {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM(${DatabaseHelper.COLUMN_MONTO}) FROM ${DatabaseHelper.TABLE_GASTOS}",
            null
        )

        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }

        cursor.close()
        db.close()
        return total
    }

    // Calcular total por categoría
    fun calcularTotalPorCategoria(categoria: String): Double {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM(${DatabaseHelper.COLUMN_MONTO}) FROM ${DatabaseHelper.TABLE_GASTOS} WHERE ${DatabaseHelper.COLUMN_CATEGORIA} = ?",
            arrayOf(categoria)
        )

        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }

        cursor.close()
        db.close()
        return total
    }

    // Eliminar un gasto
    fun eliminarGasto(id: Long): Int {
        val db = dbHelper.writableDatabase
        val resultado = db.delete(
            DatabaseHelper.TABLE_GASTOS,
            "${DatabaseHelper.COLUMN_ID} = ?",
            arrayOf(id.toString())
        )
        db.close()
        return resultado
    }

    // Eliminar todos los gastos
    fun eliminarTodosLosGastos(): Int {
        val db = dbHelper.writableDatabase
        val resultado = db.delete(DatabaseHelper.TABLE_GASTOS, null, null)
        db.close()
        return resultado
    }
}