package com.example.taskmnager

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.taskmnager.adapter.TareaAdapter
import com.example.taskmnager.database.toEntity
import com.example.taskmnager.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TareaAdapter
    private val tasks: MutableList<Tarea> = mutableListOf()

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
            taskList = tasks,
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
        lifecycleScope.launch {
            val savedEntities = TaskManagerApp.database.taskDao().getAllTasks()
            val savedTasks = savedEntities.map { it.toTarea() }
            val oldSize = tasks.size
            if (oldSize > 0) {
                tasks.clear()
                adapter.notifyItemRangeRemoved(0, oldSize)
            }
            tasks.addAll(savedTasks)
            if (savedTasks.isNotEmpty()) {
                adapter.notifyItemRangeInserted(0, savedTasks.size)
            }
        }
    }

    private fun actualizarEstadoTarea(tarea: Tarea, completada: Boolean) {
        lifecycleScope.launch {
            val tareaActualizada = tarea.copy(completada = completada)
            TaskManagerApp.database.taskDao().updateTask(tareaActualizada.toEntity())
            val index = tasks.indexOfFirst { it.id == tarea.id }
            if (index != -1) {
                tasks[index] = tareaActualizada
                adapter.notifyItemChanged(index)
            }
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
        lifecycleScope.launch {
            val position = tasks.indexOf(tarea)
            TaskManagerApp.database.taskDao().deleteTask(tarea.toEntity())
            if (position != -1) {
                tasks.removeAt(position)
                adapter.notifyItemRemoved(position)
            }
            Toast.makeText(this@MainActivity, "Tarea eliminada correctamente", Toast.LENGTH_SHORT).show()
        }
    }
}
