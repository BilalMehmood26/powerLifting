package com.buzzware.powerliftingacademy.model

data class ChatsModel(
    var chatID : String = "",
    val participants : HashMap<String,Boolean> = hashMapOf(),
    var lastMessage : LastMessageModel = LastMessageModel(),
    var chatPersonNames : ArrayList<String> = ArrayList()
)
