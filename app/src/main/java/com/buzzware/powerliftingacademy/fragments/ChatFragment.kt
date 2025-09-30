package com.buzzware.powerliftingacademy.fragments

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.NotificationActivity
import com.buzzware.powerliftingacademy.adapters.ChatAdapter
import com.buzzware.powerliftingacademy.adapters.PersonalChatAdapter
import com.buzzware.powerliftingacademy.databinding.FragmentChatBinding
import com.buzzware.powerliftingacademy.model.ChatsModel
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlin.math.log

class ChatFragment : Fragment() {

    private val binding: FragmentChatBinding by lazy {
        FragmentChatBinding.inflate(layoutInflater)
    }

    private val chatList: ArrayList<ChatsModel> = ArrayList()
    private val personalChatList: ArrayList<ChatsModel> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        setListener()
        getChatData()

        return binding.root
    }

    private fun getChatData() {
        Firebase.firestore.collection("Chats")
            .addSnapshotListener { value, error ->
                chatList.clear()
                if (error != null) {
                    Log.d("LOGGER_ERROR", "${error.message}")
                    return@addSnapshotListener
                }

                personalChatList.clear()
                chatList.clear()
                value?.forEach {
                    val model = it.toObject(ChatsModel::class.java)
                    model.chatID = it.id
                    when (model.chatType) {
                        "one" -> {
                            Log.d("LOGEER", "getChatData: one $model")
                            val participants = model.participants.keys
                            participants.forEach { userID ->
                                if (userID == UserSession.user.userId) {
                                    personalChatList.add(model)
                                }
                            }
                            setPersonalChatAdapter()
                        }

                        "many" -> {
                            Log.d("LOGEER", "getChatData: many $model")
                            if (model.ownerId == UserSession.user.userId) {
                                chatList.add(model)
                                Log.d("LOGEER", "list $chatList")
                                setAdapter()
                            }
                        }
                    }
                }

            }
    }

    private fun setListener() {
        binding.notificationIV.setOnClickListener {
            startActivity(Intent(fragmentContext, NotificationActivity::class.java))
        }


        binding.apply {
            personalChats.setOnClickListener {
                personalChats.setBackgroundResource(R.drawable.round_corner_blue_bg)
                groupChats.setBackgroundResource(0)
                personalChats.setTextColor(Color.WHITE)
                groupChats.setTextColor(Color.BLACK)
                itemRV.visibility = View.GONE
                personalItemRv.visibility = View.VISIBLE
                setPersonalChatAdapter()
            }

            groupChats.setOnClickListener {
                groupChats.setBackgroundResource(R.drawable.round_corner_blue_bg)
                personalChats.setBackgroundResource(0)
                groupChats.setTextColor(Color.WHITE)
                personalChats.setTextColor(Color.BLACK)
                itemRV.visibility = View.VISIBLE
                personalItemRv.visibility = View.GONE
                setAdapter()
            }
        }
    }

    private fun setAdapter() {
        binding.itemRV.layoutManager = LinearLayoutManager(fragmentContext)
        binding.itemRV.adapter = ChatAdapter(fragmentContext, chatList)
    }

    private fun setPersonalChatAdapter() {
        binding.personalItemRv.layoutManager = LinearLayoutManager(fragmentContext)
        binding.personalItemRv.adapter = PersonalChatAdapter(fragmentContext, personalChatList)
    }


    private lateinit var fragmentContext: Context
    override fun onAttach(context: Context) {
        super.onAttach(context)
        fragmentContext = context
    }
}