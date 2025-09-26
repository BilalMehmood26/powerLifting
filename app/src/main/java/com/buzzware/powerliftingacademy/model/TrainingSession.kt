package com.buzzware.powerliftingacademy.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class TrainingSession(
    var trainingList: ArrayList<ExercisePlan> = arrayListOf(),
    var date: Long = 0L,
    var userId: String? = "",
    var Id: String? = "",
    var videoURL: String? = "",
    var videoThumbnail: String? = "",
    var sessionName: String = "",
    var notes: String = ""
) : Parcelable {

    @Parcelize
    data class ExercisePlan(
        var title: String = "",
        var status: String = "",
        val exerciseDetails: ArrayList<ExerciseSets> = arrayListOf(ExerciseSets())
    ) : Parcelable {

        @Parcelize
        data class ExerciseSets(
            var set: String = "",
            var reps: String = "",
            var weight: String = ""
        ) : Parcelable
    }
}
