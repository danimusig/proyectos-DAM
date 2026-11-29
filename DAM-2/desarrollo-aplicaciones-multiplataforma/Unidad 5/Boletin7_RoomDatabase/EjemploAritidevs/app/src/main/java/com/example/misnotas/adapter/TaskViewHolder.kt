package com.example.misnotas.adapter

import android.view.View
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.misnotas.R
import com.example.misnotas.database.TaskEntity

class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    private val tvTask: TextView = view.findViewById(R.id.tvTask)
    private val cbIsDone: CheckBox = view.findViewById(R.id.cbIsDone)

    fun bind(
        task: TaskEntity,
        checkTask: (TaskEntity) -> Unit,
        deleteTask: (TaskEntity) -> Unit
    ) {
        tvTask.text = task.name
        cbIsDone.isChecked = task.isDone
        cbIsDone.setOnClickListener { checkTask(task) }
        itemView.setOnClickListener { deleteTask(task) }
    }
}