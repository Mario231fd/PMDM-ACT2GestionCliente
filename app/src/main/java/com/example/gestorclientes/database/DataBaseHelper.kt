package com.example.gestorclientes.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.gestorclientes.model.Cliente

class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "clientes.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_CLIENTES = "clientes"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NOMBRE = "nombre"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_TELEFONO = "telefono"

        @Volatile
        private var INSTANCE: DatabaseHelper? = null

        fun getInstance(context: Context): DatabaseHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DatabaseHelper(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_CLIENTES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NOMBRE TEXT NOT NULL,
                $COLUMN_EMAIL TEXT NOT NULL,
                $COLUMN_TELEFONO TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CLIENTES")
        onCreate(db)
    }

    fun insertarCliente(cliente: Cliente): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOMBRE, cliente.nombre)
            put(COLUMN_EMAIL, cliente.email)
            put(COLUMN_TELEFONO, cliente.telefono)
        }
        return db.insert(TABLE_CLIENTES, null, values)
    }

    fun actualizarCliente(cliente: Cliente): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOMBRE, cliente.nombre)
            put(COLUMN_EMAIL, cliente.email)
            put(COLUMN_TELEFONO, cliente.telefono)
        }
        return db.update(
            TABLE_CLIENTES,
            values,
            "$COLUMN_ID = ?",
            arrayOf(cliente.id.toString())
        )
    }

    fun eliminarCliente(id: Int): Int {
        val db = writableDatabase
        return db.delete(
            TABLE_CLIENTES,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun obtenerTodosLosClientes(): List<Cliente> {
        val clientes = mutableListOf<Cliente>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_CLIENTES,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_NOMBRE ASC"
        )

        with(cursor) {
            while (moveToNext()) {
                val cliente = Cliente(
                    id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                    nombre = getString(getColumnIndexOrThrow(COLUMN_NOMBRE)),
                    email = getString(getColumnIndexOrThrow(COLUMN_EMAIL)),
                    telefono = getString(getColumnIndexOrThrow(COLUMN_TELEFONO))
                )
                clientes.add(cliente)
            }
            close()
        }
        return clientes
    }

    fun buscarClientes(query: String): List<Cliente> {
        val clientes = mutableListOf<Cliente>()
        val db = readableDatabase
        val selection = "$COLUMN_NOMBRE LIKE ? OR $COLUMN_EMAIL LIKE ?"
        val selectionArgs = arrayOf("%$query%", "%$query%")

        val cursor = db.query(
            TABLE_CLIENTES,
            null,
            selection,
            selectionArgs,
            null,
            null,
            "$COLUMN_NOMBRE ASC"
        )

        with(cursor) {
            while (moveToNext()) {
                val cliente = Cliente(
                    id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                    nombre = getString(getColumnIndexOrThrow(COLUMN_NOMBRE)),
                    email = getString(getColumnIndexOrThrow(COLUMN_EMAIL)),
                    telefono = getString(getColumnIndexOrThrow(COLUMN_TELEFONO))
                )
                clientes.add(cliente)
            }
            close()
        }
        return clientes
    }

    fun contarClientes(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_CLIENTES", null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        return count
    }
}