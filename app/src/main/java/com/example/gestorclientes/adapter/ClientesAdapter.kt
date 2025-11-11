package com.example.gestorclientes.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gestorclientes.R
import com.example.gestorclientes.model.Cliente

class ClientesAdapter(
    private var clientes: MutableList<Cliente>,
    private val onItemClick: (Cliente) -> Unit,
    private val onItemLongClick: (Cliente) -> Unit
) : RecyclerView.Adapter<ClientesAdapter.ClienteViewHolder>() {

    class ClienteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)
        val tvTelefono: TextView = itemView.findViewById(R.id.tvTelefono)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cliente, parent, false)
        return ClienteViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        val cliente = clientes[position]

        holder.tvNombre.text = cliente.nombre
        holder.tvEmail.text = cliente.email
        holder.tvTelefono.text = cliente.telefono

        holder.itemView.setOnClickListener {
            onItemClick(cliente)
        }

        holder.itemView.setOnLongClickListener {
            onItemLongClick(cliente)
            true
        }
    }

    override fun getItemCount(): Int = clientes.size

    fun actualizarLista(nuevaLista: List<Cliente>) {
        clientes.clear()
        clientes.addAll(nuevaLista)
        notifyDataSetChanged()
    }

    fun filtrar(listaCompleta: List<Cliente>, textoBusqueda: String) {
        val listaFiltrada = if (textoBusqueda.isEmpty()) {
            listaCompleta
        } else {
            listaCompleta.filter { cliente ->
                cliente.nombre.contains(textoBusqueda, ignoreCase = true) ||
                        cliente.email.contains(textoBusqueda, ignoreCase = true)
            }
        }

        clientes.clear()
        clientes.addAll(listaFiltrada)
        notifyDataSetChanged()
    }
}