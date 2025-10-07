package com.buzzware.powerliftingacademy.adapters

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.ItemServiceWorkoutPlanBinding
import com.buzzware.powerliftingacademy.model.TrainingSession
import com.google.android.flexbox.FlexboxLayoutManager

class ServiceWorkoutPlanAdapter(
    private val context: Context,
    private val list: List<Int>,
    private val callbackList: (HashMap<String, Any>) -> Unit,
) : RecyclerView.Adapter<ServiceWorkoutPlanAdapter.ViewHolder>() {

    private lateinit var exerciseDialog: Dialog
    private lateinit var exerciseListAdapter: ExercisesListAdapter
    private val exerciseList = arrayListOf(
        "Leg Press",
        "Bench Press",
        "Dead Lift",
        "Incline Bench Press",
        "Squat",
        "Deficit Deadlift",
        "Deadlift From Blocks",
        "Narrow Grip Bench Press",
        "Front Squat",
        "Millitary press",
        "Good Mornings",
        "Romanian Deadlift",
        "Bulgarian split squat",
        "Barbell Rows",
        "Dumbell Rows",
        "Shrugs",
        "Pull Ups",
        "Dumbell Bench Press",
        "Dumbell Presses",
        "Wide Grip Bench Press",
        "Lunges",
        "Power clean",
        "Snatch pull",
        "Snatch",
        "Tricep Extension",
        "Bicep curl Barbell",
        "Bicep curl Dumbell"
    )
    private var outerList = ArrayList<TrainingSession.ExercisePlan>()
    private lateinit var outerAdapter: ExerciseSetAdapter
    private var selectedList = ArrayList<String>()
    private var daysMap : HashMap<String, Any> = hashMapOf()

    inner class ViewHolder(val binding: ItemServiceWorkoutPlanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemServiceWorkoutPlanBinding.inflate(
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
        val model = list[position]

        holder.binding.apply {
            dayOfWorkoutTv.text = "Day: ${position + 1}"

            Log.d("LOGGER", "ServiceWorkoutPlanAdapter: onBindViewHolder: $model")
            dropDownBtn.setOnClickListener {
                siteIdDialog(holder.binding, "Day: ${position + 1}")
            }
        }
    }

    private fun siteIdDialog(binding: ItemServiceWorkoutPlanBinding, days: String) {
        exerciseDialog = Dialog(context)
        exerciseDialog.apply {
            setContentView(R.layout.layout_exercise_list)
            window!!.setLayout(900, 1000)
            window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            show()

            val siteRC = exerciseDialog.findViewById<RecyclerView>(R.id.site_rv)
            val doneBtn = exerciseDialog.findViewById<TextView>(R.id.done_tv)

            exerciseListAdapter = ExercisesListAdapter(context, exerciseList, selectedList = {
                outerList.clear()
                it.forEach {
                    it.status = "incomplete"
                }
                outerList.addAll(it)
                Log.d("LOGGER", "ExercisesListAdapter: callback: ${outerList.size}")
            })

            siteRC.apply {
                adapter = exerciseListAdapter
                layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            }

            doneBtn.setOnClickListener {
                exerciseDialog.dismiss()
                val titles: ArrayList<String> = ArrayList(outerList.map { it.title })
                updateExerciseAdapter(titles, outerList, binding, days)
                Log.d("LOGGER", "siteIdDialog: doneBtn: ${outerList.size}")
            }
        }
    }

    private fun updateExerciseAdapter(
        exercisesList: ArrayList<String>,
        planList: ArrayList<TrainingSession.ExercisePlan>,
        binding: ItemServiceWorkoutPlanBinding,
        days: String
    ) {
        val layoutManagerOne = FlexboxLayoutManager(context)
        binding.exerciseRv.layoutManager = layoutManagerOne

        Log.d("LOGGER_PLAN", "PLan list size: ${planList.size}")
        outerAdapter = ExerciseSetAdapter(context, planList, days) {
            if (daysMap.containsKey(days)){
                val value = it.getValue(days)
                val daylist = daysMap.get(days) as ArrayList<TrainingSession.ExercisePlan>
                daylist.add(value)
                daysMap[days] = daylist
            }else{
                daysMap[days] = arrayListOf(it.getValue(days))
            }
            callbackList.invoke(daysMap)
            Log.d("LOGGER_FINAL", "daysMap: ExerciseSetAdapter: $daysMap}")
        }

        binding.exerciseSetsRv.layoutManager = LinearLayoutManager(context)
        binding.exerciseSetsRv.adapter = outerAdapter

        binding.exerciseRv.adapter = ExerciseAdapter(context, exercisesList,
            removeString = { removedItem ->
                val item = planList.find { it.title.equals(removedItem, ignoreCase = true) }
                if (item != null) {
                    planList.remove(item)
                }

            }, selectedList = { updatedList ->
                Log.d("LOGGER", "selectedList: ExerciseAdapter: ${updatedList.size}")
                selectedList = updatedList

            })
    }
}