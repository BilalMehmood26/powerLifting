package com.buzzware.powerliftingacademy.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.adapters.ConversationAdapter
import com.buzzware.powerliftingacademy.databinding.ActivityConversationBinding

class ConversationActivity : AppCompatActivity() {

    private val binding : ActivityConversationBinding by lazy {
        ActivityConversationBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setListener()
        setAdapter()

    }

    private fun setListener() {
        binding.backIV.setOnClickListener { onBackPressed() }
    }

    private fun setAdapter() {
        binding.chatRV.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, true)
        binding.chatRV.adapter = ConversationAdapter(this, arrayListOf())
    }
}