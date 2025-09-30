package com.buzzware.powerliftingacademy.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.AccountActivity
import com.buzzware.powerliftingacademy.activities.LanguageActivity
import com.buzzware.powerliftingacademy.activities.NotificationActivity
import com.buzzware.powerliftingacademy.activities.SignInActivity
import com.buzzware.powerliftingacademy.databinding.FragmentProfileBinding
import com.buzzware.powerliftingacademy.utils.FragmentListener
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class ProfileFragment : Fragment() {

    private val binding: FragmentProfileBinding by lazy {
        FragmentProfileBinding.inflate(layoutInflater)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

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

        binding.languageLL.setOnClickListener {
            startActivity(Intent(fragmentContext, LanguageActivity::class.java))
        }

        binding.serviceLL.setOnClickListener {
            (activity as FragmentListener).loadFragment("services")
        }

        binding.courseLL.setOnClickListener {
            (activity as FragmentListener).loadFragment("courses")
        }

        binding.apply {
            if (UserSession.user.image!!.isNotEmpty()) {
                Glide.with(fragmentContext).load(UserSession.user.image).into(profileIV)
            } else {
                Glide.with(fragmentContext).load(R.drawable.place_holder).into(profileIV)
            }

            nameTv.text = "${UserSession.user.firstName} ${UserSession.user.lastName}"

            logoutLL.setOnClickListener {
                progressBar.visibility = View.VISIBLE
                Handler(Looper.myLooper()!!).postDelayed({
                    Firebase.auth.signOut()
                    requireActivity().finish()
                    startActivity(Intent(fragmentContext, SignInActivity::class.java))
                    progressBar.visibility = View.VISIBLE
                }, 1000)
            }

            deleteLL.setOnClickListener {
                AlertDialog.Builder(fragmentContext)
                    .setTitle("Delete Account")
                    .setMessage("Are you sure to delete account?")
                    .setPositiveButton("Yes") { dialog, _ ->
                        deleteAccount()
                        dialog.dismiss()
                    }
                    .setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }.show()
            }
        }
    }

    private fun deleteAccount() {

        binding.progressBar.visibility = View.VISIBLE
        Firebase.auth.currentUser?.delete()
            ?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    binding.progressBar.visibility = View.GONE
                    startActivity(Intent(fragmentContext, SignInActivity::class.java))
                    Toast.makeText(fragmentContext, "Account deleted", Toast.LENGTH_SHORT).show()
                } else {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(
                        fragmentContext,
                        "Error: ${task.exception?.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    private lateinit var fragmentContext: Context
    override fun onAttach(context: Context) {
        super.onAttach(context)
        fragmentContext = context
    }
}