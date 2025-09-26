package com.buzzware.powerliftingacademy.activities

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.adapters.ConversationAdapter
import com.buzzware.powerliftingacademy.databinding.ActivityConversationBinding
import com.buzzware.powerliftingacademy.model.LastMessageModel
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.util.UUID

class ConversationActivity : AppCompatActivity() {

    private val binding: ActivityConversationBinding by lazy {
        ActivityConversationBinding.inflate(layoutInflater)
    }

    private var messagingArrayList: ArrayList<LastMessageModel> = ArrayList()
    private var messages: ArrayList<LastMessageModel> = ArrayList()
    private var chatID = ""
    private var title = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        chatID = intent.getStringExtra("chatId") ?: ""
        title = intent.getStringExtra("title") ?: ""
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

                val messagingScreenAdapter =
                    ConversationAdapter(this@ConversationActivity, messages)
                val linearlayout = LinearLayoutManager(this@ConversationActivity)
                linearlayout.stackFromEnd = true
                linearlayout.reverseLayout = false
                binding.chatRV.layoutManager = linearlayout
                binding.chatRV.adapter = messagingScreenAdapter

            }
    }


    private fun showAlert(message: String?) {
        val builder: AlertDialog.Builder = AlertDialog.Builder(this@ConversationActivity)
            .setTitle("Alert")
            .setMessage(message)
            .setPositiveButton("ok") { dialog, _ ->
                dialog.dismiss()
            }

        builder.show()
    }

    private fun setListener() {
        binding.backIV.setOnClickListener { onBackPressed() }

        binding.apply {
            titleTv.text = title
            Firebase.firestore.collection("courses").document(chatID).get()
                .addOnSuccessListener {
                    val courseThumbnail = it.getString("thumbnail")
                    if(courseThumbnail!!.isNotEmpty()){
                        Glide.with(this@ConversationActivity).load(courseThumbnail).into(profileIV)
                    }
                }
            sendMessageIV.setOnClickListener {
                if (messageET.text.isNotEmpty()) {
                    sendMessage(messageET.text.toString(), UUID.randomUUID().toString())
                    messageET.setText("")
                }
            }
        }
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
                        ConversationAdapter(this@ConversationActivity, messagingArrayList)
                    val linearlayout = LinearLayoutManager(this@ConversationActivity)
                    linearlayout.stackFromEnd = true
                    linearlayout.reverseLayout = false
                    binding.chatRV.layoutManager = linearlayout
                    binding.chatRV.adapter = messagingScreenAdapter

                }
        }
    }
}