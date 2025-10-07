package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.databinding.ItemSpinnerBinding
import com.buzzware.powerliftingacademy.model.TrainingSession

class ExercisesListAdapter(
    private val context: Context,
    private val list: ArrayList<String>,
    private val selectedList: (ArrayList<TrainingSession.ExercisePlan>) -> Unit
) : RecyclerView.Adapter<ExercisesListAdapter.ViewHolder>() {

    private val selectedItems = ArrayList<TrainingSession.ExercisePlan>()

    inner class ViewHolder(val binding: ItemSpinnerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemSpinnerBinding.inflate(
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

            checkBox.text = item
            val exists = selectedItems.any { it.title == item }
            checkBox.isChecked = exists

            checkBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectedItems.add(
                        TrainingSession.ExercisePlan(
                            item,
                            "incomplete",
                            arrayListOf(TrainingSession.ExercisePlan.ExerciseSets())
                        )
                    )
                    selectedList.invoke(selectedItems)
                } else {
                    val removeItem = selectedItems.find { it.title.equals(item, ignoreCase = true) }
                    selectedItems.remove(removeItem)
                    selectedList.invoke(selectedItems)
                }
            }
        }
    }
}