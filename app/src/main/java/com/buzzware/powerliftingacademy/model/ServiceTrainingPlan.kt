package com.buzzware.powerliftingacademy.model

import com.buzzware.powerliftingacademy.model.TrainingSession.ExercisePlan

data class ServiceTrainingPlan(
    var title: String = "",
    var trainingList: ArrayList<ExercisePlan> = arrayListOf(),
)
