package com.example.myapplication

data class Tarea(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val fechaVencimiento: String,
    val prioridad: String,
    val completada: Boolean
)