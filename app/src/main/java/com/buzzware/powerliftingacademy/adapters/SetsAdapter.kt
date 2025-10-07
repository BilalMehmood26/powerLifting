package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.databinding.ItemSetsRepsBinding
import com.buzzware.powerliftingacademy.model.TrainingSession

class SetsAdapter(
    private val list: ArrayList<TrainingSession.ExercisePlan.ExerciseSets>,
    private val items: String,
    private val selectedList: (Map<String, Any>) -> Unit
) : RecyclerView.Adapter<SetsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemSetsRepsBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: TrainingSession.ExercisePlan.ExerciseSets, position: Int) {
            binding.apply {
                weightEt.setText(item.weight)
                setsEt.setText(item.set)
                repsEt.setText(item.reps)

                weightEt.doAfterTextChanged {
                    list[position].weight = it.toString()
                    triggerCallback()
                }

                setsEt.doAfterTextChanged {
                    list[position].set = it.toString()
                }

                repsEt.doAfterTextChanged {
                    list[position].reps = it.toString()
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemSetsRepsBinding.inflate(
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
        holder.bind(list[position], position)
        /*  val item = list[position]

          holder.binding.apply {
              weightEt.setText(item.weight)
              setsEt.setText(item.set)
              repsEt.setText(item.reps)

              weightEt.doAfterTextChanged { list[position].weight = it.toString() }
              setsEt.doAfterTextChanged { list[position].set = it.toString() }
              repsEt.doAfterTextChanged { list[position].reps = it.toString() }

              val map : Map<String, Any> = mapOf(items to list)
              selectedList.invoke(map)
          }*/
    }

    fun addItem() {
        list.add(TrainingSession.ExercisePlan.ExerciseSets())
        notifyItemInserted(list.size - 1)
        triggerCallback()
    }

    private fun triggerCallback() {
        val map: Map<String, Any> = mapOf(items to list)
        selectedList.invoke(map)
    }
}