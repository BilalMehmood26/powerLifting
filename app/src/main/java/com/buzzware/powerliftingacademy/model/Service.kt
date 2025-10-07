package com.buzzware.powerliftingacademy.model

import android.os.Parcelable
import com.buzzware.powerliftingacademy.model.TrainingSession.ExercisePlan.ExerciseSets
import kotlinx.parcelize.Parcelize


@Parcelize
data class Service(
    var serviceID: String? = "",
    var title: String? = "",
    var price: String? = "",
    var subscriptionPlan: String? = "",
    var category: String? = "",
    var description: ArrayList<String>? = arrayListOf(),
    var userId: String? = "",
    val ExercisePlan: Map<String, List<Exercise>> = emptyMap()
):Parcelable{

    @Parcelize
    data class Exercise(
        val title: String = "",
        val status: String = "",
        val exerciseDetails: ArrayList<ExerciseSets> = arrayListOf()
    ):Parcelable

}
