package com.buzzware.powerliftingacademy.model

import java.util.ArrayList

data class Service(
    var serviceID: String? = "",
    var title: String? = "",
    var price: String? = "",
    var subscriptionPlan: String? = "",
    var category: String? = "",
    var description: ArrayList<String>? = arrayListOf(),
    var userId: String? = ""
)
