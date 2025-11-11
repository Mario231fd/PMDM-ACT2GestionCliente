package com.example.gestorclientes

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gestorclientes.adapter.ClientesAdapter
import com.example.gestorclientes.database.DatabaseHelper
import com.example.gestorclientes.model.Cliente
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ClientesAdapter
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var fabAgregar: FloatingActionButton
    private lateinit var etBuscar: EditText
    private lateinit var tvContador: TextView
    private lateinit var tvEstadisticas: TextView
    private lateinit var chipGroup: ChipGroup
    private lateinit var viewEmptyState: View
    private lateinit var ivEmptyState: ImageView
    private lateinit var tvEmptyState: TextView

    private var listaCompleta: List<Cliente> = emptyList()
    private var filtroActual = FiltroOrden.NOMBRE_ASC

    companion object {
        const val REQUEST_CODE_AGREGAR = 1
        const val REQUEST_CODE_EDITAR = 2
    }

    enum class FiltroOrden {
        NOMBRE_ASC, NOMBRE_DESC, RECIENTES, ANTIGUOS
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Configurar ActionBar
        supportActionBar?.elevation = 4f

        inicializarVistas()
        configurarRecyclerView()
        configurarBusqueda()
        configurarFiltros()
        configurarFAB()
        cargarClientes()
    }

    private fun inicializarVistas() {
        recyclerView = findViewById(R.id.recyclerViewClientes)
        fabAgregar = findViewById(R.id.fabAgregar)
        etBuscar = findViewById(R.id.etBuscar)
        tvContador = findViewById(R.id.tvContador)
        tvEstadisticas = findViewById(R.id.tvEstadisticas)
        chipGroup = findViewById(R.id.chipGroup)
        viewEmptyState = findViewById(R.id.viewEmptyState)
        ivEmptyState = findViewById(R.id.ivEmptyState)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        dbHelper = DatabaseHelper.getInstance(this)
    }

    private fun configurarRecyclerView() {
        adapter = ClientesAdapter(
            clientes = mutableListOf(),
            onItemClick = { cliente -> editarCliente(cliente) },
            onItemLongClick = { cliente -> mostrarDialogoEliminar(cliente) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Animación al aparecer
        val animation = AnimationUtils.loadLayoutAnimation(
            this,
            R.anim.layout_animation_fall_down
        )
        recyclerView.layoutAnimation = animation
    }

    private fun configurarBusqueda() {
        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filtrarClientes(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun configurarFiltros() {
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener

            when (checkedIds[0]) {
                R.id.chipAZ -> {
                    filtroActual = FiltroOrden.NOMBRE_ASC
                    aplicarFiltro()
                }
                R.id.chipZA -> {
                    filtroActual = FiltroOrden.NOMBRE_DESC
                    aplicarFiltro()
                }
                R.id.chipRecientes -> {
                    filtroActual = FiltroOrden.RECIENTES
                    aplicarFiltro()
                }
                R.id.chipAntiguos -> {
                    filtroActual = FiltroOrden.ANTIGUOS
                    aplicarFiltro()
                }
            }
        }
    }

    private fun aplicarFiltro() {
        val listaFiltrada = when (filtroActual) {
            FiltroOrden.NOMBRE_ASC -> listaCompleta.sortedBy { it.nombre }
            FiltroOrden.NOMBRE_DESC -> listaCompleta.sortedByDescending { it.nombre }
            FiltroOrden.RECIENTES -> listaCompleta.sortedByDescending { it.id }
            FiltroOrden.ANTIGUOS -> listaCompleta.sortedBy { it.id }
        }

        adapter.actualizarLista(listaFiltrada)
        animarLista()
    }

    private fun configurarFAB() {
        fabAgregar.setOnClickListener {
            val intent = Intent(this, FormularioClienteActivity::class.java)
            startActivityForResult(intent, REQUEST_CODE_AGREGAR)

            // Animación del FAB
            it.animate()
                .scaleX(0.8f)
                .scaleY(0.8f)
                .setDuration(100)
                .withEndAction {
                    it.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start()
                }
                .start()
        }
    }

    private fun cargarClientes() {
        listaCompleta = dbHelper.obtenerTodosLosClientes()
        aplicarFiltro()
        actualizarContador()
        actualizarEstadisticas()
        mostrarEmptyStateOLista()
    }

    private fun filtrarClientes(texto: String) {
        val listaFiltrada = if (texto.isEmpty()) {
            listaCompleta
        } else {
            listaCompleta.filter { cliente ->
                cliente.nombre.contains(texto, ignoreCase = true) ||
                        cliente.email.contains(texto, ignoreCase = true) ||
                        cliente.telefono.contains(texto, ignoreCase = true)
            }
        }

        // Aplicar orden actual
        val listaOrdenada = when (filtroActual) {
            FiltroOrden.NOMBRE_ASC -> listaFiltrada.sortedBy { it.nombre }
            FiltroOrden.NOMBRE_DESC -> listaFiltrada.sortedByDescending { it.nombre }
            FiltroOrden.RECIENTES -> listaFiltrada.sortedByDescending { it.id }
            FiltroOrden.ANTIGUOS -> listaFiltrada.sortedBy { it.id }
        }

        adapter.actualizarLista(listaOrdenada)

        val resultados = listaFiltrada.size
        tvContador.text = if (texto.isEmpty()) {
            "📊 Total: $resultados cliente${if (resultados != 1) "s" else ""}"
        } else {
            "🔍 Encontrados: $resultados de ${listaCompleta.size}"
        }

        mostrarEmptyStateOLista()
    }

    private fun actualizarContador() {
        val total = listaCompleta.size
        tvContador.text = "📊 Total: $total cliente${if (total != 1) "s" else ""}"
    }

    private fun actualizarEstadisticas() {
        val total = listaCompleta.size
        val conGmail = listaCompleta.count { it.email.contains("gmail", ignoreCase = true) }
        val conMovil = listaCompleta.count {
            it.telefono.replace(Regex("[^0-9]"), "").startsWith("6") ||
                    it.telefono.replace(Regex("[^0-9]"), "").startsWith("7")
        }

        tvEstadisticas.text = "📧 Gmail: $conGmail  |  📱 Móviles: $conMovil  |  💼 Total: $total"
    }

    private fun mostrarEmptyStateOLista() {
        if (adapter.itemCount == 0) {
            recyclerView.visibility = View.GONE
            viewEmptyState.visibility = View.VISIBLE

            // Animación del empty state
            ivEmptyState.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(500)
                .start()

            if (etBuscar.text.toString().isEmpty()) {
                ivEmptyState.setImageResource(android.R.drawable.ic_menu_add)
                tvEmptyState.text = "No hay clientes registrados\n\n" +
                        "Toca el botón + para agregar tu primer cliente"
            } else {
                ivEmptyState.setImageResource(android.R.drawable.ic_menu_search)
                tvEmptyState.text = "No se encontraron resultados\n\n" +
                        "Intenta con otros términos de búsqueda"
            }
        } else {
            recyclerView.visibility = View.VISIBLE
            viewEmptyState.visibility = View.GONE
        }
    }

    private fun animarLista() {
        val animation = AnimationUtils.loadLayoutAnimation(
            this,
            R.anim.layout_animation_fall_down
        )
        recyclerView.layoutAnimation = animation
        recyclerView.scheduleLayoutAnimation()
    }

    private fun editarCliente(cliente: Cliente) {
        val intent = Intent(this, FormularioClienteActivity::class.java).apply {
            putExtra("CLIENTE", cliente)
        }
        startActivityForResult(intent, REQUEST_CODE_EDITAR)
    }

    private fun mostrarDialogoEliminar(cliente: Cliente) {
        AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setTitle("🗑️ Eliminar Cliente")
            .setMessage("¿Estás seguro de que deseas eliminar a:\n\n" +
                    "👤 ${cliente.nombre}\n" +
                    "📧 ${cliente.email}\n\n" +
                    "⚠️ Esta acción no se puede deshacer")
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarCliente(cliente)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarCliente(cliente: Cliente) {
        val filasEliminadas = dbHelper.eliminarCliente(cliente.id)

        if (filasEliminadas > 0) {
            cargarClientes()
            mostrarMensaje("✅ Cliente eliminado", "success")
        } else {
            mostrarMensaje("❌ Error al eliminar", "error")
        }
    }

    private fun mostrarMensaje(mensaje: String, tipo: String = "info") {
        val builder = AlertDialog.Builder(this, R.style.AlertDialogCustom)

        when (tipo) {
            "success" -> builder.setTitle("✅ Éxito")
            "error" -> builder.setTitle("❌ Error")
            else -> builder.setTitle("ℹ️ Información")
        }

        builder.setMessage(mensaje)
            .setPositiveButton("Aceptar", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_stats -> {
                mostrarEstadisticas()
                true
            }
            R.id.action_delete_all -> {
                confirmarEliminarTodos()
                true
            }
            R.id.action_info -> {
                mostrarInfo()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun mostrarEstadisticas() {
        val total = listaCompleta.size
        val promedioNombre = if (total > 0) {
            listaCompleta.sumOf { it.nombre.length } / total
        } else 0

        val dominiosMasUsados = listaCompleta
            .map { it.email.substringAfter("@") }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(3)

        val mensaje = StringBuilder()
        mensaje.append("📊 ESTADÍSTICAS GENERALES\n\n")
        mensaje.append("👥 Total de clientes: $total\n")
        mensaje.append("📝 Promedio caracteres nombre: $promedioNombre\n\n")

        if (dominiosMasUsados.isNotEmpty()) {
            mensaje.append("📧 Top dominios de email:\n")
            dominiosMasUsados.forEachIndexed { index, entry ->
                mensaje.append("${index + 1}. ${entry.key}: ${entry.value} cliente${if (entry.value != 1) "s" else ""}\n")
            }
        }

        AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setTitle("📈 Estadísticas")
            .setMessage(mensaje.toString())
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun confirmarEliminarTodos() {
        if (listaCompleta.isEmpty()) {
            mostrarMensaje("No hay clientes para eliminar", "info")
            return
        }

        AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setTitle("⚠️ ¡CUIDADO!")
            .setMessage("¿Estás seguro de que deseas eliminar TODOS los clientes?\n\n" +
                    "Se eliminarán ${listaCompleta.size} cliente${if (listaCompleta.size != 1) "s" else ""}.\n\n" +
                    "Esta acción NO se puede deshacer.")
            .setPositiveButton("Eliminar todo") { _, _ ->
                eliminarTodos()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarTodos() {
        listaCompleta.forEach { cliente ->
            dbHelper.eliminarCliente(cliente.id)
        }
        cargarClientes()
        mostrarMensaje("✅ Todos los clientes han sido eliminados", "success")
    }

    private fun mostrarInfo() {
        AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setTitle("ℹ️ Acerca de")
            .setMessage("📱 Gestor de Clientes v1.0\n\n" +
                    "Aplicación CRM desarrollada en Kotlin\n\n" +
                    "✨ Características:\n" +
                    "• CRUD completo de clientes\n" +
                    "• Búsqueda en tiempo real\n" +
                    "• Múltiples opciones de ordenamiento\n" +
                    "• Validaciones avanzadas\n" +
                    "• Estadísticas detalladas\n" +
                    "• Persistencia con SQLite\n\n" +
                    "👨‍💻 Proyecto académico PMDM\n" +
                    "2º DAM - 2024/2025")
            .setPositiveButton("Cerrar", null)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK) {
            when (requestCode) {
                REQUEST_CODE_AGREGAR, REQUEST_CODE_EDITAR -> {
                    cargarClientes()
                    etBuscar.setText("")
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        cargarClientes()
    }
}