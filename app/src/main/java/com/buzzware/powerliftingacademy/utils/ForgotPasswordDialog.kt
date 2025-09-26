package com.buzzware.powerliftingacademy.utils

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.buzzware.powerliftingacademy.databinding.LayoutForgotPasswordBinding
import com.google.firebase.auth.FirebaseAuth


class ForgotPasswordDialog(context: Context) : Dialog(context) {

    private val binding: LayoutForgotPasswordBinding =
        LayoutForgotPasswordBinding.inflate(LayoutInflater.from(context))

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    init {
        setContentView(binding.root)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        setCancelable(true)

        binding.backIV.setOnClickListener { dismiss() }

        binding.signInBtn.setOnClickListener {
            val email = binding.emailEt.text.toString().trim()
            if (email.isEmpty()) {
                binding.emailEt.error = "Email required"
                return@setOnClickListener
            }

            binding.progressBar.visibility = View.VISIBLE
            binding.signInBtn.isEnabled = false

            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    binding.progressBar.visibility = View.GONE
                    binding.signInBtn.isEnabled = true
                    if (task.isSuccessful) {
                        Toast.makeText(context, "Reset link sent to $email", Toast.LENGTH_LONG).show()
                        dismiss()
                    } else {
                        Toast.makeText(
                            context,
                            "Error: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }
}

