package com.example.gestorclientes.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Clase de datos que representa un Cliente en el CRM
 */
@Parcelize
data class Cliente(
    val id: Int = 0,
    val nombre: String,
    val email: String,
    val telefono: String
) : Parcelable
