package com.buzzware.powerliftingacademy.activities

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.adapters.ConversationAdapter
import com.buzzware.powerliftingacademy.databinding.ActivityConversationBinding
import com.buzzware.powerliftingacademy.databinding.ActivityPersonalChatBinding
import com.buzzware.powerliftingacademy.model.LastMessageModel
import com.buzzware.powerliftingacademy.model.User
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.util.UUID

class PersonalChatActivity : AppCompatActivity() {

    private val binding: ActivityPersonalChatBinding by lazy {
        ActivityPersonalChatBinding.inflate(layoutInflater)
    }

    private var messagingArrayList: ArrayList<LastMessageModel> = ArrayList()
    private var messages: ArrayList<LastMessageModel> = ArrayList()
    private var chatID = ""
    private var senderID = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        chatID = intent.getStringExtra("chatId") ?: ""
        senderID = intent.getStringExtra("senderID") ?: ""
        Log.d("LOGGER", "onCreate: $chatID, $senderID")

        setListener()
        getChats(chatID)
    }

    private fun getChats(chatID: String) {

        messages.clear()
        Firebase.firestore.collection("Chats")
            .document(chatID)
            .collection("Conversations")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { value, error ->

                if (error?.message != null) {
                    showAlert(error.message)
                    return@addSnapshotListener

                }

                messages = value?.toObjects(LastMessageModel::class.java) as ArrayList
                Log.d("LOGGER", "getChats: $messages")
                val messagingScreenAdapter = ConversationAdapter(this@PersonalChatActivity, messages)
                val linearlayout = LinearLayoutManager(this@PersonalChatActivity)
                linearlayout.stackFromEnd = true
                linearlayout.reverseLayout = false
                binding.chatRV.layoutManager = linearlayout
                binding.chatRV.adapter = messagingScreenAdapter

            }
    }

    private fun setListener() {
        binding.backIV.setOnClickListener { onBackPressed() }

        binding.apply {

            Firebase.firestore.collection("Users").document(UserSession.user.userId.toString()).get()
                .addOnSuccessListener {
                    val user = it.toObject(User::class.java)
                    titleTv.text = "${user!!.firstName} ${user!!.lastName}"
                    if(user.image!!.isNotEmpty()){
                        Glide.with(this@PersonalChatActivity).load(user.image).into(profileIV)
                    }
                }

            sendMessageIV.setOnClickListener {
                if (messageET.text.isNotEmpty()) {
                    Toast.makeText(this@PersonalChatActivity, "Hello", Toast.LENGTH_SHORT).show()
                    sendMessage(messageET.text.toString(), UUID.randomUUID().toString())
                    messageET.setText("")
                }else{
                    Toast.makeText(this@PersonalChatActivity, "Empty", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showAlert(message: String?) {
        val builder: AlertDialog.Builder = AlertDialog.Builder(this@PersonalChatActivity)
            .setTitle("Alert")
            .setMessage(message)
            .setPositiveButton("ok") { dialog, _ ->
                dialog.dismiss()
            }

        builder.show()
    }

    private fun sendMessage(message: String, UID: String) {

        if (chatID == "") {
            chatID = UUID.randomUUID().toString()
        }

        val data = (hashMapOf(
            "content" to message,
            "fromID" to UserSession.user.userId,
            "isRead" to false,
            "messageId" to UID,
            "timestamp" to System.currentTimeMillis(),
            "type" to "text"
        ))

        val chatRef = Firebase.firestore.collection("Chats").document(chatID)

        chatRef.get().addOnSuccessListener {
            if (!it.exists()) {
                val newData = mapOf(
                    "lastMessage" to data
                )

                chatRef.set(newData)
                    .addOnSuccessListener {
                        sendDataToConversation(UID, data as HashMap<String, Any>)
                    }
                    .addOnFailureListener {
                        showAlert(it.message)
                    }
            } else {
                sendDataToConversation(UID, data as HashMap<String, Any>)
            }

        }.addOnFailureListener {
            showAlert(it.message)
        }

    }

    private fun sendDataToConversation(UID: String, data: HashMap<String, Any>) {

        Firebase.firestore.collection("Chats").document(chatID)
            .collection("Conversations")
            .document(UID)
            .set(data)
            .addOnSuccessListener {
                Firebase.firestore.collection("Chats")
                    .document(chatID)
                    .update("lastMessage", data)
                    .addOnSuccessListener {
                        checkForPrevoiusChat()
                    }
                    .addOnFailureListener { exception ->
                        showAlert("Error occurred" + exception.message)
                        Log.d("LOGGER", "Error occurred" + exception.message)
                    }
            }
            .addOnFailureListener { exception ->
                showAlert(exception.message)
            }


    }

    private fun checkForPrevoiusChat() {

        messagingArrayList.clear()

        if (chatID.isNotEmpty()) {
            Firebase.firestore.collection("Chats").document(chatID)
                .collection("Conversations")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { value, error ->

                    if (error?.message != null) {
                        showAlert(error.message)
                        return@addSnapshotListener
                    }

                    messagingArrayList = value?.toObjects(LastMessageModel::class.java) as ArrayList

                    Log.d("LOGGER_", "${messagingArrayList}")

                    val messagingScreenAdapter =
                        ConversationAdapter(this@PersonalChatActivity, messagingArrayList)
                    val linearlayout = LinearLayoutManager(this@PersonalChatActivity)
                    linearlayout.stackFromEnd = true
                    linearlayout.reverseLayout = false
                    binding.chatRV.layoutManager = linearlayout
                    binding.chatRV.adapter = messagingScreenAdapter

                }
        }
    }

}