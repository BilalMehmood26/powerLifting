package com.buzzware.powerliftingacademy.model

data class User(
    var email: String? = "",
    var password: String? = "",
    var image: String? = "",
    var userId: String? = "",
    val isActive: Boolean? = false,
    var stripeCustid: String? = "",
    val stripeStatus: String? = "",
    var token: String? = "",
    var dob: Long? = 0,
    var lat: Double? = 0.0,
    var lng: Double? = 0.0,
    var firstName: String? = "",
    var lastName: String? = "",
    var userRole: String? = "",
    var phoneNumber: String? = "",
    var stripeaccount_id: String? = "",
    var subscription_id: String? = "",
    var isSubscribed : Boolean = false,
    var allowedServiceTrainees : HashMap<String,Boolean> = hashMapOf()
)
