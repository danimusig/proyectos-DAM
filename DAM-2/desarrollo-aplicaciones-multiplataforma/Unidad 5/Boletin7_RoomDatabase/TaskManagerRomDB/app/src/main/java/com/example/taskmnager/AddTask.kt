package com.example.taskmnager

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.taskmnager.database.toEntity
import com.example.taskmnager.databinding.ActivityAddTaskBinding
import kotlinx.coroutines.launch

class AddTask : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val opcionesFecha = arrayOf("Hoy", "Mañana", "Próxima semana")
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, opcionesFecha)
        binding.spinnerFecha.setAdapter(adapterSpinner)
        binding.spinnerFecha.setText(opcionesFecha[0], false)

        binding.btGuardar.setOnClickListener {
            val nombre = binding.etAddNombre.text.toString().trim()
            val descripcion = binding.etAddDescripcion.text.toString().trim()
            val fecha = binding.spinnerFecha.text.toString()
            val prioridad = when {
                binding.rbAlta.isChecked -> "Alta"
                binding.rbMedia.isChecked -> "Media"
                binding.rbBaja.isChecked -> "Baja"
                else -> "Media"
            }
            val completada = binding.cbCompletada.isChecked

            if (nombre.isEmpty()) {
                Toast.makeText(this, "El nombre de la tarea es obligatorio", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val nuevaTarea = Tarea(
                    id = 0,
                    nombre = nombre,
                    descripcion = descripcion,
                    fechaVencimiento = fecha,
                    prioridad = prioridad,
                    completada = completada
                )
                TaskManagerApp.database.taskDao().addTask(nuevaTarea.toEntity())
                Toast.makeText(this@AddTask, "Tarea guardada correctamente", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        binding.btVolver.setOnClickListener { finish() }
    }
}
