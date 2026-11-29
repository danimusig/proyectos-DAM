package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.Tarea

class TareaAdapter(
    private val taskList: List<Tarea>,
    private val onClickListener: (Tarea) -> Unit,
    private val onToggleComplete: (Tarea, Boolean) -> Unit,
    private val onDeleteClick: (Tarea) -> Unit
) : RecyclerView.Adapter<TareaViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TareaViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        return TareaViewHolder(layoutInflater.inflate(R.layout.item_tarea, parent, false))
    }

    override fun onBindViewHolder(
        holder: TareaViewHolder,
        position: Int
    ) {
        val item = taskList[position]
        holder.render(item, onClickListener, onToggleComplete, onDeleteClick)
    }

    override fun getItemCount(): Int = taskList.size
}