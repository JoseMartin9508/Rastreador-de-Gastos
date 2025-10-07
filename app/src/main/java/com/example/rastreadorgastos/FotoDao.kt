package com.example.rastreadorgastos

import android.content.ContentValues
import android.content.Context
import android.database.Cursor

class FotoDao(context: Context) {

    private val dbHelper = DatabaseHelper(context)

    // Insertar una foto
    fun insertarFoto(foto: Foto): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_RUTA_IMAGEN, foto.rutaImagen)
            put(DatabaseHelper.COLUMN_FOTO_DESCRIPCION, foto.descripcion)
            put(DatabaseHelper.COLUMN_FOTO_FECHA, foto.fecha)
        }

        val id = db.insert(DatabaseHelper.TABLE_FOTOS, null, values)
        db.close()
        return id
    }

    // Obtener todas las fotos
    fun obtenerTodasLasFotos(): List<Foto> {
        val fotos = mutableListOf<Foto>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_FOTOS,
            null,
            null,
            null,
            null,
            null,
            "${DatabaseHelper.COLUMN_FOTO_FECHA} DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val foto = Foto(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FOTO_ID)),
                    rutaImagen = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RUTA_IMAGEN)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FOTO_DESCRIPCION)) ?: "",
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FOTO_FECHA))
                )
                fotos.add(foto)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return fotos
    }

    // Eliminar una foto
    fun eliminarFoto(id: Long): Int {
        val db = dbHelper.writableDatabase
        val resultado = db.delete(
            DatabaseHelper.TABLE_FOTOS,
            "${DatabaseHelper.COLUMN_FOTO_ID} = ?",
            arrayOf(id.toString())
        )
        db.close()
        return resultado
    }
}