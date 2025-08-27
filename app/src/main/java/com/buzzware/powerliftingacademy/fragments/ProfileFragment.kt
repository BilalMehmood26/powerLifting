package com.buzzware.powerliftingacademy.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.AccountActivity
import com.buzzware.powerliftingacademy.activities.NotificationActivity
import com.buzzware.powerliftingacademy.databinding.FragmentProfileBinding
import com.buzzware.powerliftingacademy.utils.UserSession

class ProfileFragment : Fragment() {

    private val binding : FragmentProfileBinding by lazy {
        FragmentProfileBinding.inflate(layoutInflater)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View? {

        setListener()

        return binding.root
    }

    private fun setListener() {
        binding.accountLL.setOnClickListener {
            startActivity(Intent(fragmentContext, AccountActivity::class.java))
        }

        binding.notificationtLL.setOnClickListener {
            startActivity(Intent(fragmentContext, NotificationActivity::class.java))
        }

        binding.apply {
            if (UserSession.user.image!!.isNotEmpty()) {
                Glide.with(fragmentContext).load(UserSession.user.image).into(profileIV)
            } else {
                Glide.with(fragmentContext).load(R.drawable.place_holder).into(profileIV)
            }

            nameTv.text = "${UserSession.user.firstName} ${UserSession.user.lastName}"
        }
    }


    private lateinit var fragmentContext : Context
    override fun onAttach(context: Context) {
        super.onAttach(context)
        fragmentContext = context
    }

}