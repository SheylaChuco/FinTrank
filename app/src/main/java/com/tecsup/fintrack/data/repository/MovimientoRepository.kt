package com.tecsup.fintrack.data.repository

import com.tecsup.fintrack.data.local.Movimiento
import com.tecsup.fintrack.data.local.MovimientoDao
import kotlinx.coroutines.flow.Flow

class MovimientoRepository(private val movimientoDao: MovimientoDao) {

    fun obtenerTodos(): Flow<List<Movimiento>> = movimientoDao.obtenerTodos()

    suspend fun obtenerPorId(id: Int): Movimiento? = movimientoDao.obtenerPorId(id)

    suspend fun insertar(movimiento: Movimiento) = movimientoDao.insertar(movimiento)

    suspend fun actualizar(movimiento: Movimiento) = movimientoDao.actualizar(movimiento)

    suspend fun eliminar(movimiento: Movimiento) = movimientoDao.eliminar(movimiento)
}