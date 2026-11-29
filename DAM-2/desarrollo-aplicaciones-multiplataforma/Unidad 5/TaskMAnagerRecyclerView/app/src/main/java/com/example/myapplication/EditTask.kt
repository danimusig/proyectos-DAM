package com.example.myapplication

import android.content.ContentValues
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityEditTaskBinding
import com.example.myapplication.service.AdminSQLiteOpenHelper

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
            val completada = if (binding.cbEditCompletada.isChecked) 1 else 0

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
            val filasModificadas = bd.update("tareas", registro, "id = ?", arrayOf(idTarea.toString()))
            bd.close()

            if (filasModificadas > 0) {
                Toast.makeText(this, "Tarea actualizada correctamente", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "No se pudo actualizar la tarea", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btVolver.setOnClickListener { finish() }
    }

    private fun cargarDatos() {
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

            binding.etEditNombre.setText(nombre)
            binding.etEditDescripcion.setText(descripcion)
            binding.spinnerEditFecha.setText(fecha, false)

            when (prioridad) {
                "Alta" -> binding.rbEditAlta.isChecked = true
                "Media" -> binding.rbEditMedia.isChecked = true
                "Baja" -> binding.rbEditBaja.isChecked = true
            }
            binding.cbEditCompletada.isChecked = completada
        }
        fila.close()
        bd.close()
    }
}