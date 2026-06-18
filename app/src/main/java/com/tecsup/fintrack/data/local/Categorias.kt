package com.tecsup.fintrack.data.local

object Categorias {

    data class Categoria(val nombre: String, val emoji: String)

    val GASTO = listOf(
        Categoria("Alimentación", "🍔"),
        Categoria("Transporte", "🚌"),
        Categoria("Hogar", "🏠"),
        Categoria("Estudios", "🎓"),
        Categoria("Salud", "❤️"),
        Categoria("Ropa", "👕"),
        Categoria("Ocio", "🎮"),
        Categoria("Regalos", "🎁"),
        Categoria("Tecnología", "📱"),
        Categoria("Servicios", "⚡"),
        Categoria("Mascotas", "🐾"),
        Categoria("Otros", "•••")
    )

    val INGRESO = listOf(
        Categoria("Sueldo", "💼"),
        Categoria("Freelance", "💻"),
        Categoria("Beca", "🎓"),
        Categoria("Venta", "🛍️"),
        Categoria("Propina", "💵"),
        Categoria("Otros", "•••")
    )

    val TODOS = GASTO + INGRESO

    fun obtenerEmoji(categoria: String): String {
        return TODOS.find { it.nombre == categoria }?.emoji ?: "💰"
    }
}