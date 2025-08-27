package com.buzzware.powerliftingacademy.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.ActivityStartUpBinding
import com.buzzware.powerliftingacademy.model.User
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class StartUpActivity : AppCompatActivity() {

    private val binding : ActivityStartUpBinding by lazy {
        ActivityStartUpBinding.inflate(layoutInflater)
    }

    private lateinit var auth: FirebaseAuth
    private val db = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        auth = FirebaseAuth.getInstance()
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        setListener()

    }

    private fun setListener() {

        binding.signInBtn.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
        }

        binding.signUpBtn.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

    }
    override fun onStart() {
        super.onStart()
        binding.progressBar.visibility = View.VISIBLE
        if (auth.currentUser != null) {
            val userId = auth.currentUser!!.uid
            db.collection("Users").document(userId)
                .get().addOnSuccessListener { task ->
                    if (task.exists()) {
                        val user = task.toObject(User::class.java)
                        user!!.userId = userId
                        binding.progressBar.visibility = View.GONE
                        UserSession.user = user
                            val intent = Intent(this@StartUpActivity, DashboardActivity::class.java)
                            intent.putExtra("user", "user")
                            startActivity(intent)
                            finish()
                            overridePendingTransition(
                                androidx.appcompat.R.anim.abc_fade_in,
                                androidx.appcompat.R.anim.abc_fade_out
                            )

                    }
                }.addOnFailureListener {
                    binding.progressBar.visibility = View.GONE
                }
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }
}