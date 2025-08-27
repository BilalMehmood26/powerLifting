package com.buzzware.powerliftingacademy.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.adapters.NotificationAdapter
import com.buzzware.powerliftingacademy.databinding.ActivityNotificationBinding

class NotificationActivity : AppCompatActivity() {

    private val binding : ActivityNotificationBinding by lazy {
        ActivityNotificationBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setListener()
        setAdapter()

    }

    private fun setAdapter() {
        binding.itemRV.layoutManager = LinearLayoutManager(this)
        binding.itemRV.adapter = NotificationAdapter(this, arrayListOf())
    }

    private fun setListener() {
        binding.backIV.setOnClickListener { onBackPressed() }
    }
}