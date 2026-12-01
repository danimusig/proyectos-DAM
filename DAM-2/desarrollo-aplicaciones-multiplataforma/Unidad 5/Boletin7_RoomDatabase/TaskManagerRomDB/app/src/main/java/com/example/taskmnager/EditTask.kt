package com.example.taskmnager

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.taskmnager.database.toEntity
import com.example.taskmnager.databinding.ActivityEditTaskBinding
import kotlinx.coroutines.launch

class EditTask : AppCompatActivity() {

    private lateinit var binding: ActivityEditTaskBinding
    private var idTarea: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val opcionesFecha = arrayOf("Hoy", "Mañana", "Próxima semana")
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, opcionesFecha)
        binding.spinnerEditFecha.setAdapter(adapterSpinner)

        idTarea = intent.getIntExtra("id", -1)
        cargarDatos()

        binding.btGuardarCambios.setOnClickListener {
            val nombre = binding.etEditNombre.text.toString().trim()
            val descripcion = binding.etEditDescripcion.text.toString().trim()
            val fecha = binding.spinnerEditFecha.text.toString()
            val prioridad = when {
                binding.rbEditAlta.isChecked -> "Alta"
                binding.rbEditMedia.isChecked -> "Media"
                binding.rbEditBaja.isChecked -> "Baja"
                else -> "Media"
            }
            val completada = binding.cbEditCompletada.isChecked

            if (nombre.isEmpty()) {
                Toast.makeText(this, "El nombre de la tarea es obligatorio", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val tareaActualizada = Tarea(
                    id = idTarea,
                    nombre = nombre,
                    descripcion = descripcion,
                    fechaVencimiento = fecha,
                    prioridad = prioridad,
                    completada = completada
                )
                TaskManagerApp.database.taskDao().updateTask(tareaActualizada.toEntity())
                Toast.makeText(this@EditTask, "Tarea actualizada correctamente", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        binding.btVolver.setOnClickListener { finish() }
    }

    private fun cargarDatos() {
        if (idTarea == -1) return

        lifecycleScope.launch {
            val entity = TaskManagerApp.database.taskDao().getTaskById(idTarea.toLong())
            val tarea = entity?.toTarea()
            tarea?.let {
                binding.etEditNombre.setText(it.nombre)
                binding.etEditDescripcion.setText(it.descripcion)
                binding.spinnerEditFecha.setText(it.fechaVencimiento, false)

                when (it.prioridad) {
                    "Alta" -> binding.rbEditAlta.isChecked = true
                    "Media" -> binding.rbEditMedia.isChecked = true
                    "Baja" -> binding.rbEditBaja.isChecked = true
                }
                binding.cbEditCompletada.isChecked = it.completada
            }
        }
    }
}
