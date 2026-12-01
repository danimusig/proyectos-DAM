package com.example.taskmnager.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.taskmnager.Tarea

@Entity(tableName = "task_entity")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,
    var nombre: String = "",
    var descripcion: String = "",
    var fechaVencimiento: String = "",
    var prioridad: String = "",
    var completada: Boolean = false
) {
    fun toTarea(): Tarea = Tarea(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        fechaVencimiento = fechaVencimiento,
        prioridad = prioridad,
        completada = completada
    )

    companion object {
        fun fromTarea(tarea: Tarea): TaskEntity = TaskEntity(
            id = tarea.id,
            nombre = tarea.nombre,
            descripcion = tarea.descripcion,
            fechaVencimiento = tarea.fechaVencimiento,
            prioridad = tarea.prioridad,
            completada = tarea.completada
        )
    }
}

fun Tarea.toEntity(): TaskEntity = TaskEntity.fromTarea(this)
