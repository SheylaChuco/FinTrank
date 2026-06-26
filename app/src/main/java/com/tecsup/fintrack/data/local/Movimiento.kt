package com.tecsup.fintrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.annotation.Keep
@Keep
@Entity(tableName = "movimientos")
data class Movimiento(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String = "",
    val monto: Double = 0.0,
    val tipo: String = "",
    val categoria: String = "",
    val descripcion: String = "",
    val fecha: String = "",
    val uid: String = ""
)

object TipoMovimiento {
    const val INGRESO = "INGRESO"
    const val GASTO = "GASTO"
}