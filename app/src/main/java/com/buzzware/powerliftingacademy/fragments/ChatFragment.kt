package com.buzzware.powerliftingacademy.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.NotificationActivity
import com.buzzware.powerliftingacademy.adapters.ChatAdapter
import com.buzzware.powerliftingacademy.databinding.FragmentChatBinding

class ChatFragment : Fragment() {

    private val binding : FragmentChatBinding by lazy {
        FragmentChatBinding.inflate(layoutInflater)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View {

        setListener()
        setAdapter()

        return binding.root
    }

    private fun setListener() {
        binding.notificationIV.setOnClickListener {
            startActivity(Intent(fragmentContext, NotificationActivity::class.java))
        }
    }

    private fun setAdapter() {
        binding.itemRV.layoutManager = LinearLayoutManager(fragmentContext)
        binding.itemRV.adapter = ChatAdapter(fragmentContext, arrayListOf())
    }


    private lateinit var fragmentContext : Context
    override fun onAttach(context: Context) {
        super.onAttach(context)
        fragmentContext = context
    }
}