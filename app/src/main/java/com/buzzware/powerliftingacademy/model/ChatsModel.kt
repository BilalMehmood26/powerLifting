package com.buzzware.powerliftingacademy.model

data class ChatsModel(
    var chatID : String = "",
    var chatName : String = "",
    var chatType : String = "",
    var ownerId : String = "",
    val participants : HashMap<String,Boolean> = hashMapOf(),
    var lastMessage : LastMessageModel ? = null
)
