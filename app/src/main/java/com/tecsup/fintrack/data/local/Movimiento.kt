package com.tecsup.fintrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movimientos")
data class Movimiento(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val monto: Double,
    val tipo: String,            // "INGRESO" o "GASTO"
    val categoria: String,
    val descripcion: String = "",
    val fecha: String,           // formato dd/MM/aaaa
    val uid: String = ""         // se usará recién en la Parte 2 (Firebase Auth)
)

object TipoMovimiento {
    const val INGRESO = "INGRESO"
    const val GASTO = "GASTO"
}