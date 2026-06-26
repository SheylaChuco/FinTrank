package com.tecsup.fintrack.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.tecsup.fintrack.data.local.Movimiento
import com.tecsup.fintrack.data.local.MovimientoDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MovimientoRepository(private val movimientoDao: MovimientoDao) {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Scope propio para operaciones del Repository
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Referencia al listener de Firestore para poder cancelarlo
    private var firestoreListener: ListenerRegistration? = null

    private val uid get() = auth.currentUser?.uid ?: ""

    private val coleccionMovimientos
        get() = firestore
            .collection("usuarios")
            .document(uid)
            .collection("movimientos")

    // ─── Lectura reactiva desde Room (RF-27: Room como cache local) ───────────
    fun obtenerTodos(): Flow<List<Movimiento>> {
        if (uid.isEmpty()) return flowOf(emptyList())
        return movimientoDao.obtenerTodosPorUid(uid)
    }

    suspend fun obtenerPorId(id: Int): Movimiento? =
        movimientoDao.obtenerPorId(id)

    // ─── Inicia la escucha de Firestore → actualiza Room automaticamente ──────
    // Firestore notifica cambios en tiempo real y Room los persiste localmente
    // Esto garantiza acceso offline desde Room (RF-27, RNF-18)
    fun iniciarEscuchaFirestore() {
        if (uid.isEmpty()) return

        firestoreListener?.remove()

        // Limpia de Room los datos de otros usuarios antes de cargar los del actual
        scope.launch {
            val otrosUids = movimientoDao.obtenerUidsDistintos()
                .filter { it != uid }
            otrosUids.forEach { uidAjeno ->
                movimientoDao.eliminarPorUid(uidAjeno)
            }
        }

        firestoreListener = coleccionMovimientos
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                scope.launch {
                    val movimientosFirestore = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Movimiento::class.java)
                    }
                    movimientosFirestore.forEach { movimientoDao.insertar(it) }

                    val idsFirestore = movimientosFirestore.map { it.id }
                    val idsRoom = movimientoDao.obtenerIdsPorUid(uid)
                    idsRoom.filter { it !in idsFirestore }
                        .forEach { movimientoDao.eliminarPorId(it) }
                }
            }
    }

    // ─── Detiene la escucha de Firestore al cerrar sesion ────────────────────
    fun detenerEscuchaFirestore() {
        firestoreListener?.remove()
        firestoreListener = null
    }

    // ─── Insertar: Room primero, luego Firestore ──────────────────────────────
    suspend fun insertar(movimiento: Movimiento) {
        val movimientoConUid = movimiento.copy(uid = uid)
        movimientoDao.insertar(movimientoConUid)
        val guardado = movimientoDao.obtenerUltimoInsertado() ?: return
        coleccionMovimientos
            .document(guardado.id.toString())
            .set(guardado.toMap())
            .await()
    }

    // ─── Actualizar: Room primero, luego Firestore ────────────────────────────
    suspend fun actualizar(movimiento: Movimiento) {
        val movimientoConUid = movimiento.copy(uid = uid)
        movimientoDao.actualizar(movimientoConUid)
        coleccionMovimientos
            .document(movimientoConUid.id.toString())
            .set(movimientoConUid.toMap())
            .await()
    }

    // ─── Eliminar: Room primero, luego Firestore ──────────────────────────────
    suspend fun eliminar(movimiento: Movimiento) {
        movimientoDao.eliminar(movimiento)
        coleccionMovimientos
            .document(movimiento.id.toString())
            .delete()
            .await()
    }

    // ─── Extension: Movimiento → Map para Firestore ───────────────────────────
    private fun Movimiento.toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "titulo" to titulo,
        "monto" to monto,
        "tipo" to tipo,
        "categoria" to categoria,
        "descripcion" to descripcion,
        "fecha" to fecha,
        "uid" to uid
    )
}