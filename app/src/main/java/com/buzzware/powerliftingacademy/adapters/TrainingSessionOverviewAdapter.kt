package com.buzzware.powerliftingacademy.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.ItemDesignSessionOverviewBinding
import com.buzzware.powerliftingacademy.model.TrainingSession
import com.google.api.Context
import com.google.firebase.firestore.FirebaseFirestore

class TrainingSessionOverviewAdapter(
    private val Id: String,
    private val list: ArrayList<TrainingSession.ExercisePlan>
) : RecyclerView.Adapter<TrainingSessionOverviewAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemDesignSessionOverviewBinding.inflate(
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

            if(Id.isEmpty()){
                titleTV.text = model.title
                holder.binding.check1.visibility = View.INVISIBLE

                setsTV.text = model.exerciseDetails.joinToString("\n") { set ->
                    "set: ${set.set}  reps: ${set.reps}  weight: ${set.weight}"
                }
            }else{

                titleTV.text = model.title

                setsTV.text = model.exerciseDetails.joinToString("\n") { set ->
                    "set: ${set.set}  reps: ${set.reps}  weight: ${set.weight}"
                }

                if (model.status == "complete") {
                    holder.binding.check1.setImageResource(R.drawable.ic_blue_check)
                }



                holder.binding.check1.setOnClickListener {
                    holder.binding.check1.setImageResource(R.drawable.ic_blue_check)
                    Log.d("LOGGER", "$position")
                    if(Id.isNotEmpty()){
                        updateStatus(Id, position)
                    }

                }
            }
        }
    }

    private fun updateStatus(Id: String, position: Int) {
        val docRef = FirebaseFirestore.getInstance().collection("TrainingSessions").document(Id)

        docRef.get().addOnSuccessListener { document ->
            if (document.exists()) {
                val trainingList = document.get("trainingList") as? MutableList<Map<String, Any>>
                trainingList?.let {
                    val item = it[position].toMutableMap()
                    item["status"] = "complete"
                    it[position] = item
                    docRef.update("trainingList", it)
                        .addOnSuccessListener {
                            Log.d("FirestoreUpdate", "Status updated successfully")
                        }
                        .addOnFailureListener { e ->
                            Log.e("FirestoreUpdate", "Error updating", e)
                        }
                }
            }
        }
    }

    inner class ViewHolder(val binding: ItemDesignSessionOverviewBinding) :
        RecyclerView.ViewHolder(binding.root)


}