package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.databinding.ItemExerciseSetsBinding
import com.buzzware.powerliftingacademy.model.TrainingSession

class ExerciseSetAdapter(
    private val context: Context,
    private val list: ArrayList<TrainingSession.ExercisePlan>,
    private val days: String,
    //private val callBack: (TrainingSession.ExercisePlan) -> Unit
    private val callBack: (Map<String, TrainingSession.ExercisePlan>) -> Unit
) : RecyclerView.Adapter<ExerciseSetAdapter.ViewHolder>() {


    inner class ViewHolder(val binding: ItemExerciseSetsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemExerciseSetsBinding.inflate(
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
            titleTv.text = item.title
            Log.d("LOGGER", "ExerciseSetAdapter: onBindViewHolder $item")
            val adapter = SetsAdapter(item.exerciseDetails, item.title) {
                Log.d("LOGGER", "SetsAdapter callback: $it")
                val setsList = mapToExercisePlan(it)
                val map = mapOf(days to setsList)
                callBack.invoke(map as Map<String, TrainingSession.ExercisePlan>)
            }
            setsRv.layoutManager = LinearLayoutManager(context)
            setsRv.adapter = adapter

            titleTv.setOnClickListener {
                adapter.addItem()
            }
        }

    }

    private fun mapToExercisePlan(data: Map<String, Any>): TrainingSession.ExercisePlan? {
        val entry = data.entries.firstOrNull() ?: return null

        val title = entry.key
        val details =
            entry.value as? ArrayList<TrainingSession.ExercisePlan.ExerciseSets> ?: arrayListOf()

        return TrainingSession.ExercisePlan(
            title = title,
            status = "incomplete",
            exerciseDetails = details
        )
    }
}