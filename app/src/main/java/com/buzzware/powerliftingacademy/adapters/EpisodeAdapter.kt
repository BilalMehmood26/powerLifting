package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.databinding.ItemCourseContentBinding
import com.buzzware.powerliftingacademy.model.TrainingSession
import com.buzzware.powerliftingacademy.model.WorkoutPlan

class EpisodeAdapter(
    private val list: ArrayList<WorkoutPlan.SubWorkOutPlan>,
    private val deleteItem: (Int) -> Unit,
    private val onVideoPickRequested: (position: Int) -> Unit,
    private val selectedList: (ArrayList<WorkoutPlan.SubWorkOutPlan>) -> Unit
) :
    RecyclerView.Adapter<EpisodeAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCourseContentBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: WorkoutPlan.SubWorkOutPlan) {
            binding.apply {
                episoedHeaderTv.text = "Episode ${absoluteAdapterPosition + 1}"

                titleEt.setText(item.title ?: "")
                aboutDescriptionEt.setText(item.aboutDescription ?: "")
                durationEt.setText(item.duration.takeIf { it != 0 }?.toString() ?: "")
                timeEt.setText(item.time ?: "")
                setsEt.setText(item.sets ?: "")
                repsEt.setText(item.reps ?: "")
                lengthEt.setText(item.length ?: "")
                goalsEt.setText(item.goals ?: "")

                lengthEt.doAfterTextChanged {
                    list[absoluteAdapterPosition].length = it.toString()
                }

                goalsEt.doAfterTextChanged {
                    list[absoluteAdapterPosition].goals = it.toString()
                }

                titleEt.doAfterTextChanged {
                    list[absoluteAdapterPosition].title = it.toString()
                }

                aboutDescriptionEt.doAfterTextChanged {
                    list[absoluteAdapterPosition].aboutDescription = it.toString()
                }

                timeEt.doAfterTextChanged {
                    list[absoluteAdapterPosition].time = it.toString()
                }

                setsEt.doAfterTextChanged {
                    list[absoluteAdapterPosition].sets = it.toString()
                }

                durationEt.doAfterTextChanged {
                    val text = it?.toString()
                    list[absoluteAdapterPosition].duration = text?.toIntOrNull() ?: 0
                }

                repsEt.doAfterTextChanged {
                    list[absoluteAdapterPosition].reps = it.toString()
                }

                deleteItemBtn.setOnClickListener {
                    deleteItem.invoke(absoluteAdapterPosition)
                }

                uploadVideoBtn.setOnClickListener {
                    onVideoPickRequested.invoke(absoluteAdapterPosition)
                    triggerCallback()
                }
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemCourseContentBinding.inflate(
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
        holder.bind(list[holder.absoluteAdapterPosition])
    }

    private fun triggerCallback() {
        selectedList.invoke(list)
    }

    fun getAllItems(): List<WorkoutPlan.SubWorkOutPlan> {
        return list
    }

}
