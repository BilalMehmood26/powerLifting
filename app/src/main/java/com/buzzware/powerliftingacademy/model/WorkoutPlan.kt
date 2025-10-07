package com.buzzware.powerliftingacademy.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class WorkoutPlan(
    var title: String? = "",
    var description: String? = "",
    var thumbnail: String? = "",
    var price: String? = "",
    var courseID: String? = "",
    var category: String? = "",
    var userId: String? = "",
    var duration: Int? = 0,
    val subWorkOutPlan: SubWorkOutPlan = SubWorkOutPlan()
) :Parcelable{

    @Parcelize
    data class SubWorkOutPlan(
        var title: String? = "",
        var aboutDescription: String? = "",
        var time: String? = "",
        var sets: String? = "",
        var reps: String? = "",
        var length: String? = "",
        var goals: String? = "",
        var thumbnailUri: String? = "",
        var videoUri: String? = "",
        var duration: Int? = 0,
        var episodeId: String? = ""
    ):Parcelable
}