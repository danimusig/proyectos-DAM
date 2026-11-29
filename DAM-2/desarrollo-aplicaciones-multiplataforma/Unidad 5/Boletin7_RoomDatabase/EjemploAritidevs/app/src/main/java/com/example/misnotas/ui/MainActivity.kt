package com.example.misnotas.ui

import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.misnotas.MisNotasApp
import com.example.misnotas.R
import com.example.misnotas.adapter.TasksAdapter
import com.example.misnotas.database.TaskEntity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TasksAdapter
    private lateinit var etTask: EditText
    private lateinit var btnAddTask: Button
    private val tasks: MutableList<TaskEntity> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etTask = findViewById(R.id.etTask)
        btnAddTask = findViewById(R.id.btnAddTask)

        setUpRecyclerView()
        getTasks()

        btnAddTask.setOnClickListener {
            val name = etTask.text.toString().trim()
            if (name.isNotEmpty()) {
                addTask(TaskEntity(name = name))
            }
        }
    }

    private fun getTasks() {
        lifecycleScope.launch {
            val savedTasks = MisNotasApp.database.taskDao().getAllTasks()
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

    private fun addTask(task: TaskEntity) {
        lifecycleScope.launch {
            val id = MisNotasApp.database.taskDao().addTask(task)
            val recoveryTask = MisNotasApp.database.taskDao().getTaskById(id)
            tasks.add(recoveryTask)
            adapter.notifyItemInserted(tasks.size - 1)
            clearFocus()
            hideKeyboard()
        }
    }

    private fun setUpRecyclerView() {
        adapter = TasksAdapter(
            tasks = tasks,
            checkTask = { updateTask(it) },
            deleteTask = { deleteTask(it) }
        )
        recyclerView = findViewById(R.id.rvTask)
        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun updateTask(task: TaskEntity) {
        lifecycleScope.launch {
            task.isDone = !task.isDone
            MisNotasApp.database.taskDao().updateTask(task)
        }
    }

    private fun deleteTask(task: TaskEntity) {
        lifecycleScope.launch {
            val position = tasks.indexOf(task)
            MisNotasApp.database.taskDao().deleteTask(task)
            if (position != -1) {
                tasks.removeAt(position)
                adapter.notifyItemRemoved(position)
            }
        }
    }

    private fun clearFocus() {
        etTask.setText("")
        etTask.clearFocus()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(etTask.windowToken, 0)
    }
}