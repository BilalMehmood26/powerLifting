package com.buzzware.powerliftingacademy.activities

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.adapters.PlanDescriptionAdapter
import com.buzzware.powerliftingacademy.adapters.ServiceWorkoutAdapter
import com.buzzware.powerliftingacademy.databinding.ActivityServiceDetailBinding
import com.buzzware.powerliftingacademy.model.Service
import com.buzzware.powerliftingacademy.model.Service.Exercise
import com.buzzware.powerliftingacademy.model.TrainingSession

class ServiceDetailActivity : AppCompatActivity() {

    private val binding: ActivityServiceDetailBinding by lazy {
        ActivityServiceDetailBinding.inflate(layoutInflater)
    }

    private var myServicesAdapter: PlanDescriptionAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        val service = intent.getParcelableExtra<Service>("service")

        binding.apply {
            service?.let {
                serviceTitle.text = service.title
                categoryTv.text = service.category
                subscriptionTv.text = service.subscriptionPlan
                priceTv.text = service.price
                setAdapter(service.description ?: arrayListOf())

                Log.d("Logger","$service")
                val exercisePlanList = arrayListOf<TrainingSession.ExercisePlan>()

                for ((dayKey, exercises) in service.ExercisePlan) {
                    exercises.forEach { exercise ->
                        exercisePlanList.add(
                            TrainingSession.ExercisePlan(
                                title = "$dayKey - ${exercise.title}",
                                exerciseDetails = exercise.exerciseDetails
                            )
                        )
                    }
                }
                setWorkoutAdapter(service.ExercisePlan, exercisePlanList)
            }
        }
    }

    private fun setAdapter(description: ArrayList<String>) {
        binding.apply {
            descriptionRv.layoutManager = LinearLayoutManager(this@ServiceDetailActivity)
            myServicesAdapter = PlanDescriptionAdapter(this@ServiceDetailActivity, description)
            descriptionRv.adapter = myServicesAdapter
        }
    }

    private fun setWorkoutAdapter(
        service: Map<String, List<Exercise>>,
        trainingSession: ArrayList<TrainingSession.ExercisePlan>
    ) {
        Log.d("LOGGER", "setWorkoutAdapter: $service")
        binding.workoutRv.layoutManager = LinearLayoutManager(this@ServiceDetailActivity)
        binding.workoutRv.adapter = ServiceWorkoutAdapter(this,service,trainingSession)
    }
}