package com.example.myapplication.adapter

import android.graphics.Paint
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.Tarea
import com.example.myapplication.databinding.ItemTareaBinding

class TareaViewHolder(view: View) : RecyclerView.ViewHolder(view) {

    val binding = ItemTareaBinding.bind(view)

    fun render(
        tareaModel: Tarea,
        onClickListener: (Tarea) -> Unit,
        onToggleComplete: (Tarea, Boolean) -> Unit,
        onDeleteClick: (Tarea) -> Unit
    ) {
        binding.textTitle.text = tareaModel.nombre
        binding.textDescription.text =
            if (tareaModel.descripcion.isEmpty()) "(Sin descripción)" else tareaModel.descripcion

        binding.textTitle.paintFlags = if (tareaModel.completada) {
            binding.textTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            binding.textTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        binding.checkboxCompleted.setOnCheckedChangeListener(null)
        binding.checkboxCompleted.isChecked = tareaModel.completada
        binding.checkboxCompleted.setOnCheckedChangeListener { _, isChecked ->
            onToggleComplete(tareaModel, isChecked)
        }

        itemView.setOnClickListener {
            onClickListener(tareaModel)
        }

        binding.buttonDelete.setOnClickListener {
            onDeleteClick(tareaModel)
        }
    }
}