package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.databinding.ItemExerciseBinding

class ExerciseAdapter(
    private val context: Context,
    private val list: ArrayList<String>,
    private val removeString :(String) ->Unit,
    private val selectedList :(ArrayList<String>) ->Unit
) : RecyclerView.Adapter<ExerciseAdapter.ViewHolder>() {


    inner class ViewHolder(val binding: ItemExerciseBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemExerciseBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.binding.apply {
            titleTv.text = item
            selectedList.invoke(list)

            closeIv.setOnClickListener {
                removeString.invoke(item)
                list.removeAt(position)
                notifyItemRemoved(position)
                notifyItemRangeChanged(position, list.size)
                Log.d("LOGGER", "onBindViewHolder: $item")
                selectedList.invoke(list)
            }
        }

    }
}