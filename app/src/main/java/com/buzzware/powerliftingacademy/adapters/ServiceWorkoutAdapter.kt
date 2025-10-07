package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.databinding.ItemServiceSessionOverviewBinding
import com.buzzware.powerliftingacademy.model.Service.Exercise
import com.buzzware.powerliftingacademy.model.TrainingSession

class ServiceWorkoutAdapter(
    private val context:Context,
    service: Map<String, List<Exercise>>,
    private val list: ArrayList<TrainingSession.ExercisePlan>
) : RecyclerView.Adapter<ServiceWorkoutAdapter.ViewHolder>() {


    private val entries: List<Map.Entry<String, List<Exercise>>> = service.entries.toList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemServiceSessionOverviewBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return  entries.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val model = list[position]

        holder.binding.apply {
            val entry = entries[position]
            daysTv.text = entry.key

           workoutRv.layoutManager = LinearLayoutManager(context)
           workoutRv.adapter = TrainingSessionOverviewAdapter("",list)
           /* daysTv.text = model.setsTV.text = model.exerciseDetails.joinToString("\n") { set ->
                "set: ${set.set}  reps: ${set.reps}  weight: ${set.weight}"
            }

            holder.binding.check1.visibility = View.GONE*/
        }
    }

    inner class ViewHolder(val binding: ItemServiceSessionOverviewBinding) :
        RecyclerView.ViewHolder(binding.root)


}