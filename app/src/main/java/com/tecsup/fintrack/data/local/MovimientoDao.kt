package com.tecsup.fintrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(movimiento: Movimiento)

    @Update
    suspend fun actualizar(movimiento: Movimiento)

    @Delete
    suspend fun eliminar(movimiento: Movimiento)


    @Query("SELECT * FROM movimientos WHERE uid = :uid ORDER BY id DESC")
    fun obtenerTodosPorUid(uid: String): Flow<List<Movimiento>>

    @Query("SELECT * FROM movimientos WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Movimiento?

    @Query("SELECT * FROM movimientos ORDER BY id DESC LIMIT 1")
    suspend fun obtenerUltimoInsertado(): Movimiento?


    @Query("DELETE FROM movimientos WHERE uid = :uid")
    suspend fun eliminarPorUid(uid: String)

    @Query("SELECT id FROM movimientos WHERE uid = :uid")
    suspend fun obtenerIdsPorUid(uid: String): List<Int>

    @Query("DELETE FROM movimientos WHERE id = :id")
    suspend fun eliminarPorId(id: Int)

    @Query("SELECT DISTINCT uid FROM movimientos")
    suspend fun obtenerUidsDistintos(): List<String>



}