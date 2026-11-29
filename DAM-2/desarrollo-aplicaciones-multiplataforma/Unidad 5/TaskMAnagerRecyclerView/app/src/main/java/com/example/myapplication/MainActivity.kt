package com.example.myapplication

import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.adapter.TareaAdapter
import com.example.myapplication.databinding.ActivityMainBinding
import com.example.myapplication.service.AdminSQLiteOpenHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TareaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initRecyclerView()

        binding.btAdd.setOnClickListener {
            startActivity(Intent(this, AddTask::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        cargarTareasBD()
    }

    private fun initRecyclerView() {
        adapter = TareaAdapter(
            taskList = TareaProvider.taskList,
            onClickListener = { tarea ->
                val intent = Intent(this, ViewTask::class.java).apply {
                    putExtra("id", tarea.id)
                }
                startActivity(intent)
            },
            onToggleComplete = { tarea, isChecked ->
                actualizarEstadoTarea(tarea, isChecked)
            },
            onDeleteClick = { tarea ->
                confirmarEliminarTarea(tarea)
            }
        )
        binding.rvTareas.layoutManager = LinearLayoutManager(this)
        binding.rvTareas.adapter = adapter
    }

    private fun cargarTareasBD() {
        TareaProvider.taskList.clear()
        val admin = AdminSQLiteOpenHelper(this, "agendaTareas", null, 1)
        val bd = admin.readableDatabase
        val fila = bd.rawQuery(
            "SELECT id, nombre, descripcion, fecha_vencimiento, prioridad, completada FROM tareas",
            null
        )

        if (fila.moveToFirst()) {
            do {
                TareaProvider.taskList.add(
                    Tarea(
                        id = fila.getInt(0),
                        nombre = fila.getString(1),
                        descripcion = fila.getString(2) ?: "",
                        fechaVencimiento = fila.getString(3) ?: "",
                        prioridad = fila.getString(4) ?: "",
                        completada = fila.getInt(5) == 1
                    )
                )
            } while (fila.moveToNext())
        }
        fila.close()
        bd.close()
        adapter.notifyDataSetChanged()
    }

    private fun actualizarEstadoTarea(tarea: Tarea, completada: Boolean) {
        val admin = AdminSQLiteOpenHelper(this, "agendaTareas", null, 1)
        val bd = admin.writableDatabase
        val registro = ContentValues().apply {
            put("completada", if (completada) 1 else 0)
        }
        val filasModificadas = bd.update("tareas", registro, "id = ?", arrayOf(tarea.id.toString()))
        bd.close()

        if (filasModificadas > 0) {
            val index = TareaProvider.taskList.indexOfFirst { it.id == tarea.id }
            if (index != -1) {
                TareaProvider.taskList[index] = tarea.copy(completada = completada)
                binding.rvTareas.post { adapter.notifyItemChanged(index) }
            }
        } else {
            Toast.makeText(this, "No se pudo actualizar la tarea", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmarEliminarTarea(tarea: Tarea) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Eliminar tarea")
            .setMessage("¿Seguro que quieres eliminar esta tarea?")
            .setPositiveButton("Sí") { _, _ -> eliminarTarea(tarea) }
            .setNegativeButton("No", null)
            .show()
    }

    private fun eliminarTarea(tarea: Tarea) {
        val admin = AdminSQLiteOpenHelper(this, "agendaTareas", null, 1)
        val bd = admin.writableDatabase
        val filasEliminadas = bd.delete("tareas", "id = ?", arrayOf(tarea.id.toString()))
        bd.close()

        if (filasEliminadas > 0) {
            val index = TareaProvider.taskList.indexOfFirst { it.id == tarea.id }
            if (index != -1) {
                TareaProvider.taskList.removeAt(index)
                adapter.notifyItemRemoved(index)
            }
            Toast.makeText(this, "Tarea eliminada correctamente", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "No se pudo eliminar la tarea", Toast.LENGTH_SHORT).show()
        }
    }
}