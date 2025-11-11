package com.example.gestorclientes

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.gestorclientes.database.DatabaseHelper
import com.example.gestorclientes.model.Cliente
import com.google.android.material.textfield.TextInputLayout

class FormularioClienteActivity : AppCompatActivity() {

    private lateinit var tilNombre: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilTelefono: TextInputLayout
    private lateinit var etNombre: EditText
    private lateinit var etEmail: EditText
    private lateinit var etTelefono: EditText
    private lateinit var btnGuardar: Button
    private lateinit var btnCancelar: Button

    private lateinit var dbHelper: DatabaseHelper
    private var clienteActual: Cliente? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_formulario_cliente)

        inicializarVistas()
        configurarValidacionTiempoReal()
        configurarBotones()
        cargarDatosCliente()
    }

    private fun inicializarVistas() {
        tilNombre = findViewById(R.id.tilNombre)
        tilEmail = findViewById(R.id.tilEmail)
        tilTelefono = findViewById(R.id.tilTelefono)
        etNombre = findViewById(R.id.etNombre)
        etEmail = findViewById(R.id.etEmail)
        etTelefono = findViewById(R.id.etTelefono)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnCancelar = findViewById(R.id.btnCancelar)

        dbHelper = DatabaseHelper.getInstance(this)
    }

    private fun configurarValidacionTiempoReal() {
        // Validación en tiempo real para Nombre
        etNombre.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validarNombreTiempoReal()
            }
        })

        // Validación en tiempo real para Email
        etEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validarEmailTiempoReal()
            }
        })

        // Validación en tiempo real para Teléfono
        etTelefono.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validarTelefonoTiempoReal()
            }
        })
    }

    private fun validarNombreTiempoReal() {
        val nombre = etNombre.text.toString().trim()

        when {
            nombre.isEmpty() -> {
                // No mostrar error si está vacío (solo cuando intente guardar)
                tilNombre.error = null
                tilNombre.helperText = "Introduce el nombre completo"
            }
            nombre.length < 2 -> {
                tilNombre.error = "Demasiado corto (mín. 2 caracteres)"
                tilNombre.helperText = null
            }
            nombre.matches(Regex("^[0-9]+$")) -> {
                tilNombre.error = "El nombre no puede ser solo números"
                tilNombre.helperText = null
            }
            nombre.contains(Regex("[0-9]{3,}")) -> {
                tilNombre.error = "Nombre sospechoso. Evita usar muchos números"
                tilNombre.helperText = null
            }
            !nombre.matches(Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s'-]+$")) -> {
                tilNombre.error = "Solo se permiten letras, espacios, guiones y apóstrofes"
                tilNombre.helperText = null
            }
            else -> {
                tilNombre.error = null
                tilNombre.helperText = "✓ Nombre válido"
                tilNombre.setHelperTextColor(ContextCompat.getColorStateList(this, android.R.color.holo_green_dark))
            }
        }
    }

    private fun validarEmailTiempoReal() {
        val email = etEmail.text.toString().trim()

        when {
            email.isEmpty() -> {
                tilEmail.error = null
                tilEmail.helperText = "ejemplo@correo.com"
            }
            !email.contains("@") -> {
                tilEmail.error = "Falta el símbolo @"
                tilEmail.helperText = null
            }
            email.startsWith("@") || email.endsWith("@") -> {
                tilEmail.error = "El @ no puede estar al inicio o final"
                tilEmail.helperText = null
            }
            email.contains("@") && !email.substringAfter("@").contains(".") -> {
                tilEmail.error = "Falta el dominio completo (ej: @gmail.com)"
                tilEmail.helperText = null
            }
            email.count { it == '@' } > 1 -> {
                tilEmail.error = "Solo puede haber un símbolo @"
                tilEmail.helperText = null
            }
            email.contains("..") -> {
                tilEmail.error = "No se permiten puntos consecutivos"
                tilEmail.helperText = null
            }
            email.contains(" ") -> {
                tilEmail.error = "No se permiten espacios en el email"
                tilEmail.helperText = null
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                tilEmail.error = "Formato de email inválido"
                tilEmail.helperText = "Verifica que sea correcto"
            }
            else -> {
                tilEmail.error = null
                tilEmail.helperText = "✓ Email válido"
                tilEmail.setHelperTextColor(ContextCompat.getColorStateList(this, android.R.color.holo_green_dark))
            }
        }
    }

    private fun validarTelefonoTiempoReal() {
        val telefono = etTelefono.text.toString().trim()

        // Limpiar el teléfono de espacios, guiones y paréntesis para contar dígitos
        val soloDigitos = telefono.replace(Regex("[\\s()+-]"), "")

        when {
            telefono.isEmpty() -> {
                tilTelefono.error = null
                tilTelefono.helperText = "Mínimo 9 dígitos"
            }
            telefono.contains(Regex("[a-zA-Z]")) -> {
                tilTelefono.error = "No se permiten letras"
                tilTelefono.helperText = null
            }
            !telefono.matches(Regex("^[0-9+\\s()-]+$")) -> {
                tilTelefono.error = "Solo números y símbolos: + - ( ) espacio"
                tilTelefono.helperText = null
            }
            soloDigitos.length < 9 -> {
                tilTelefono.error = "Faltan dígitos (tienes ${soloDigitos.length}/9)"
                tilTelefono.helperText = null
            }
            soloDigitos.length > 15 -> {
                tilTelefono.error = "Demasiados dígitos (máx. 15)"
                tilTelefono.helperText = null
            }
            // Validación específica para España
            soloDigitos.length == 9 && !soloDigitos.startsWith("6") && !soloDigitos.startsWith("7") && !soloDigitos.startsWith("8") && !soloDigitos.startsWith("9") -> {
                tilTelefono.error = "Los teléfonos españoles empiezan por 6, 7, 8 o 9"
                tilTelefono.helperText = "Si es internacional, añade el prefijo (ej: +34)"
            }
            else -> {
                tilTelefono.error = null
                tilTelefono.helperText = "✓ Teléfono válido (${soloDigitos.length} dígitos)"
                tilTelefono.setHelperTextColor(ContextCompat.getColorStateList(this, android.R.color.holo_green_dark))
            }
        }
    }

    private fun configurarBotones() {
        btnGuardar.setOnClickListener {
            if (validarFormularioCompleto()) {
                guardarCliente()
            }
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }

    private fun validarFormularioCompleto(): Boolean {
        var esValido = true

        // Validar Nombre
        val nombre = etNombre.text.toString().trim()
        if (nombre.isEmpty()) {
            tilNombre.error = "⚠️ El nombre es obligatorio"
            esValido = false
        } else if (nombre.length < 2) {
            tilNombre.error = "⚠️ El nombre debe tener al menos 2 caracteres"
            esValido = false
        } else if (nombre.matches(Regex("^[0-9]+$"))) {
            tilNombre.error = "⚠️ El nombre no puede ser solo números"
            esValido = false
        } else if (!nombre.matches(Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s'-]+$"))) {
            tilNombre.error = "⚠️ Solo letras, espacios y guiones"
            esValido = false
        }

        // Validar Email
        val email = etEmail.text.toString().trim()
        if (email.isEmpty()) {
            tilEmail.error = "⚠️ El email es obligatorio"
            esValido = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "⚠️ Formato de email inválido"
            tilEmail.helperText = "Ejemplo: usuario@correo.com"
            esValido = false
        }

        // Validar Teléfono
        val telefono = etTelefono.text.toString().trim()
        val soloDigitos = telefono.replace(Regex("[\\s()+-]"), "")

        if (telefono.isEmpty()) {
            tilTelefono.error = "⚠️ El teléfono es obligatorio"
            esValido = false
        } else if (soloDigitos.length < 9) {
            tilTelefono.error = "⚠️ Debe tener al menos 9 dígitos (tienes ${soloDigitos.length})"
            esValido = false
        } else if (!telefono.matches(Regex("^[0-9+\\s()-]+$"))) {
            tilTelefono.error = "⚠️ Solo números y símbolos: + - ( ) espacio"
            esValido = false
        }

        // Mostrar mensaje general si hay errores
        if (!esValido) {
            Toast.makeText(
                this,
                "❌ Por favor, corrige los errores antes de guardar",
                Toast.LENGTH_LONG
            ).show()
        }

        return esValido
    }

    private fun cargarDatosCliente() {
        clienteActual = intent.getParcelableExtra("CLIENTE")

        clienteActual?.let { cliente ->
            title = "Editar Cliente"
            etNombre.setText(cliente.nombre)
            etEmail.setText(cliente.email)
            etTelefono.setText(cliente.telefono)
            btnGuardar.text = "Actualizar"
        } ?: run {
            title = "Nuevo Cliente"
        }
    }

    private fun guardarCliente() {
        val nombre = etNombre.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()

        if (clienteActual != null) {
            // Actualizar cliente existente
            val clienteActualizado = Cliente(
                id = clienteActual!!.id,
                nombre = nombre,
                email = email,
                telefono = telefono
            )

            val filasActualizadas = dbHelper.actualizarCliente(clienteActualizado)

            if (filasActualizadas > 0) {
                Toast.makeText(this, "✅ Cliente actualizado correctamente", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            } else {
                Toast.makeText(this, "❌ Error al actualizar el cliente", Toast.LENGTH_SHORT).show()
            }
        } else {
            // Insertar nuevo cliente
            val nuevoCliente = Cliente(
                nombre = nombre,
                email = email,
                telefono = telefono
            )

            val id = dbHelper.insertarCliente(nuevoCliente)

            if (id != -1L) {
                Toast.makeText(this, "✅ Cliente agregado correctamente", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            } else {
                Toast.makeText(this, "❌ Error al agregar el cliente", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onBackPressed() {
        if (hayCambios()) {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("⚠️ Descartar cambios")
                .setMessage("¿Estás seguro de que deseas salir sin guardar los cambios realizados?")
                .setPositiveButton("Salir sin guardar") { _, _ -> super.onBackPressed() }
                .setNegativeButton("Continuar editando", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show()
        } else {
            super.onBackPressed()
        }
    }

    private fun hayCambios(): Boolean {
        val nombre = etNombre.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()

        return clienteActual?.let { cliente ->
            nombre != cliente.nombre ||
                    email != cliente.email ||
                    telefono != cliente.telefono
        } ?: (nombre.isNotEmpty() || email.isNotEmpty() || telefono.isNotEmpty())
    }
}