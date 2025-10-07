package com.example.rastreadorgastos

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "rastreador_gastos.db"
        private const val DATABASE_VERSION = 2 // Incrementamos la versión

        // Tabla de gastos
        const val TABLE_GASTOS = "gastos"
        const val COLUMN_ID = "id"
        const val COLUMN_MONTO = "monto"
        const val COLUMN_CATEGORIA = "categoria"
        const val COLUMN_DESCRIPCION = "descripcion"
        const val COLUMN_FECHA = "fecha"
        const val COLUMN_HORA = "hora"

        // Tabla de fotos
        const val TABLE_FOTOS = "fotos"
        const val COLUMN_FOTO_ID = "id"
        const val COLUMN_RUTA_IMAGEN = "ruta_imagen"
        const val COLUMN_FOTO_DESCRIPCION = "descripcion"
        const val COLUMN_FOTO_FECHA = "fecha"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Crear tabla de gastos
        val createTableGastos = """
            CREATE TABLE $TABLE_GASTOS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_MONTO REAL NOT NULL,
                $COLUMN_CATEGORIA TEXT NOT NULL,
                $COLUMN_DESCRIPCION TEXT,
                $COLUMN_FECHA TEXT NOT NULL,
                $COLUMN_HORA TEXT NOT NULL
            )
        """.trimIndent()

        // Crear tabla de fotos
        val createTableFotos = """
            CREATE TABLE $TABLE_FOTOS (
                $COLUMN_FOTO_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_RUTA_IMAGEN TEXT NOT NULL,
                $COLUMN_FOTO_DESCRIPCION TEXT,
                $COLUMN_FOTO_FECHA TEXT NOT NULL
            )
        """.trimIndent()

        db?.execSQL(createTableGastos)
        db?.execSQL(createTableFotos)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_GASTOS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_FOTOS")
        onCreate(db)
    }
}