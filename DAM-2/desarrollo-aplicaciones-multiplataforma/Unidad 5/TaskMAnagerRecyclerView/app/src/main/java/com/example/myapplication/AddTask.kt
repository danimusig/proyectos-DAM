package com.example.myapplication

import android.content.ContentValues
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityAddTaskBinding
import com.example.myapplication.service.AdminSQLiteOpenHelper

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
            val completada = if (binding.cbCompletada.isChecked) 1 else 0

            if (nombre.isEmpty()) {
                Toast.makeText(this, "El nombre de la tarea es obligatorio", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val admin = AdminSQLiteOpenHelper(this, "agendaTareas", null, 1)
            val bd = admin.writableDatabase
            val registro = ContentValues().apply {
                put("nombre", nombre)
                put("descripcion", descripcion)
                put("fecha_vencimiento", fecha)
                put("prioridad", prioridad)
                put("completada", completada)
            }
            bd.insert("tareas", null, registro)
            bd.close()

            Toast.makeText(this, "Tarea guardada correctamente", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btVolver.setOnClickListener { finish() }
    }
}