package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityViewTaskBinding
import com.example.myapplication.service.AdminSQLiteOpenHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ViewTask : AppCompatActivity() {

    private lateinit var binding: ActivityViewTaskBinding
    private var idTarea: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        idTarea = intent.getIntExtra("id", -1)

        binding.btEditar.setOnClickListener {
            if (idTarea != -1) {
                val intent = Intent(this, EditTask::class.java).apply {
                    putExtra("id", idTarea)
                }
                startActivity(intent)
            }
        }

        binding.btEliminar.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar tarea")
                .setMessage("¿Seguro que quieres eliminar esta tarea?")
                .setPositiveButton("Sí") { _, _ -> eliminarTarea() }
                .setNegativeButton("No", null)
                .show()
        }

        binding.btVolver.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        cargarTareaBD()
    }

    private fun cargarTareaBD() {
        if (idTarea == -1) return

        val admin = AdminSQLiteOpenHelper(this, "agendaTareas", null, 1)
        val bd = admin.readableDatabase
        val fila = bd.rawQuery(
            "SELECT nombre, descripcion, fecha_vencimiento, prioridad, completada FROM tareas WHERE id = ?",
            arrayOf(idTarea.toString())
        )

        if (fila.moveToFirst()) {
            val nombre = fila.getString(0)
            val descripcion = fila.getString(1) ?: ""
            val fecha = fila.getString(2) ?: ""
            val prioridad = fila.getString(3) ?: ""
            val completada = fila.getInt(4) == 1

            binding.tvTituloTarea.text = nombre
            binding.tvViewNombre.text = nombre
            binding.tvViewDescripcion.text = if (descripcion.isEmpty()) "(Sin descripción)" else descripcion
            binding.tvViewFecha.text = fecha
            binding.tvViewPrioridad.text = prioridad
            binding.tvViewCompletada.text = if (completada) "Sí" else "No"
        }
        fila.close()
        bd.close()
    }

    private fun eliminarTarea() {
        if (idTarea == -1) return

        val admin = AdminSQLiteOpenHelper(this, "agendaTareas", null, 1)
        val bd = admin.writableDatabase
        val filasEliminadas = bd.delete("tareas", "id = ?", arrayOf(idTarea.toString()))
        bd.close()

        if (filasEliminadas > 0) {
            Toast.makeText(this, "Tarea eliminada correctamente", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "No se pudo eliminar la tarea", Toast.LENGTH_SHORT).show()
        }
    }
}