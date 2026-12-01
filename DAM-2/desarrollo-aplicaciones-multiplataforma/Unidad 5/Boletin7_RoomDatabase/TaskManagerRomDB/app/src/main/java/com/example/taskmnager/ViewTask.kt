package com.example.taskmnager

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.taskmnager.databinding.ActivityViewTaskBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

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

        lifecycleScope.launch {
            val entity = TaskManagerApp.database.taskDao().getTaskById(idTarea.toLong())
            val tarea = entity?.toTarea()
            tarea?.let {
                binding.tvTituloTarea.text = it.nombre
                binding.tvViewNombre.text = it.nombre
                binding.tvViewDescripcion.text = it.descripcion.ifEmpty { "(Sin descripción)" }
                binding.tvViewFecha.text = it.fechaVencimiento
                binding.tvViewPrioridad.text = it.prioridad
                binding.tvViewCompletada.text = if (it.completada) "Sí" else "No"
            }
        }
    }

    private fun eliminarTarea() {
        if (idTarea == -1) return

        lifecycleScope.launch {
            val entity = TaskManagerApp.database.taskDao().getTaskById(idTarea.toLong())
            if (entity != null) {
                TaskManagerApp.database.taskDao().deleteTask(entity)
                Toast.makeText(this@ViewTask, "Tarea eliminada correctamente", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@ViewTask, "No se pudo eliminar la tarea", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
