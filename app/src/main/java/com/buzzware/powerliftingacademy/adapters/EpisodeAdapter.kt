package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.databinding.ItemCourseContentBinding
import com.buzzware.powerliftingacademy.model.WorkoutPlan

class EpisodeAdapter(
    private val context: Context,
    private val list: ArrayList<WorkoutPlan.SubWorkOutPlan>,
    private val deleteItem: (Int) -> Unit,
    private val onVideoPickRequested: (position: Int) -> Unit
) :
    RecyclerView.Adapter<EpisodeAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCourseContentBinding) :
        RecyclerView.ViewHolder(binding.root)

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
        val item = list[position]

        holder.binding.apply {
            episoedHeaderTv.text = "Episode ${position + 1}"

            titleEt.setText(item.title ?: "")
            caloriesBurnEt.setText(item.caloriesBurn ?: "")
            durationEt.setText(item.duration.takeIf { it != 0 }?.toString() ?: "")
            timeEt.setText(item.time ?: "")
            setsEt.setText(item.sets ?: "")
            repsEt.setText(item.reps ?: "")

            titleEt.doAfterTextChanged {
                list[position].title = it.toString()
            }

            caloriesBurnEt.doAfterTextChanged {
                list[position].caloriesBurn = it.toString()
            }

            timeEt.doAfterTextChanged {
                list[position].time = it.toString()
            }

            setsEt.doAfterTextChanged {
                list[position].sets = it.toString()
            }

            durationEt.doAfterTextChanged {
                val text = it?.toString()
                list[position].duration = text?.toIntOrNull() ?: 0
            }

            repsEt.doAfterTextChanged {
                list[position].reps = it.toString()
            }

            deleteItemBtn.setOnClickListener {
                deleteItem.invoke(position)
            }

            uploadVideoBtn.setOnClickListener {
                onVideoPickRequested.invoke(position)
            }
        }
    }

}
