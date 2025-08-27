package com.buzzware.powerliftingacademy.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.JsonToken
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.ActivitySignUpBinding
import com.buzzware.powerliftingacademy.model.User
import com.buzzware.powerliftingacademy.utils.LocationUtility
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.app
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.FirebaseMessaging

class SignUpActivity : AppCompatActivity() {

    private val binding: ActivitySignUpBinding by lazy {
        ActivitySignUpBinding.inflate(layoutInflater)
    }

    private lateinit var locationUtility: LocationUtility
    private val REQUEST_CODE = 1000
    private var userLat = 0.0
    private var userLng = 0.0
    private var visibility = false

    lateinit var db : FirebaseFirestore
    lateinit var auth : FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)

        setListener()
        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        if (ActivityCompat.checkSelfPermission(
                this@SignUpActivity,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(
                this@SignUpActivity,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.d("SignUp", "onCreate: ")
            ActivityCompat.requestPermissions(
                this@SignUpActivity,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                REQUEST_CODE
            )
        }

        locationUtility = LocationUtility(this@SignUpActivity)

        binding.apply {
            signUpBtn.setOnClickListener {
                val email = emailEt.text.toString()
                val firstName = firstNameEt.text.toString()
                val lastName = lastNameTv.text.toString()
                val phoneNumber = phoneEt.text.toString()
                val password = passwordEt.text.toString()

                when {
                    firstName.isEmpty() -> firstNameEt.error = "Required"
                    lastName.isEmpty() -> lastNameTv.error = "Required"
                    email.isEmpty() -> emailEt.error = "Required"
                    password.isEmpty() -> passwordEt.error = "Required"
                    phoneNumber.isEmpty() -> phoneEt.error = "Required"
                    else -> signUp(firstName, lastName, email, password, phoneNumber)
                }
            }
        }
    }

    private fun signUp(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        phoneNumber: String
    ) {
        binding.progressBar.visibility = View.VISIBLE
        auth.createUserWithEmailAndPassword(email, password).addOnSuccessListener {
            FirebaseMessaging.getInstance().token.addOnSuccessListener {
                userDetails(firstName, lastName, email, password, phoneNumber, it)
            }.addOnFailureListener {
                Toast.makeText(this, it.message.toString(), Toast.LENGTH_SHORT).show()
                userDetails(firstName, lastName, email, password, phoneNumber, "")
            }
        }.addOnFailureListener {
            binding.progressBar.visibility = View.GONE
            Toast.makeText(this@SignUpActivity, it.message.toString(), Toast.LENGTH_SHORT).show()
        }
    }

    private fun userDetails(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        phoneNumber: String,
        token: String
    ) {
        locationUtility.requestLocationUpdates { currentLocation ->
            userLat = currentLocation.latitude
            userLng = currentLocation.longitude

            val user = hashMapOf(
                "email" to email,
                "userId" to FirebaseAuth.getInstance().currentUser!!.uid,
                "lat" to userLat,
                "lng" to userLng,
                "firstName" to firstName,
                "lastName" to lastName,
                "phoneNumber" to phoneNumber,
                "token" to token,
                "password" to password,
                "userRole" to "coach"
            )

            val userModel = User(
                email = email,
                userId = FirebaseAuth.getInstance().currentUser!!.uid,
                lat = userLat,
                lng = userLng,
                firstName = firstName,
                lastName = lastName,
                phoneNumber = phoneNumber,
                token = token,
                password=password,
                userRole = "coach"
            )
            db.collection("Users").document(FirebaseAuth.getInstance().currentUser!!.uid).set(user)
                .addOnSuccessListener {
                    binding.progressBar.visibility = View.GONE
                    UserSession.user = userModel
                    val intent = Intent(this, DashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    overridePendingTransition(
                        androidx.appcompat.R.anim.abc_fade_in,
                        androidx.appcompat.R.anim.abc_fade_out
                    )
                }.addOnFailureListener {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@SignUpActivity, it.message.toString(), Toast.LENGTH_SHORT)
                        .show()
                }
            locationUtility.removeLocationUpdates()
        }
    }

    private fun setListener() {

        binding.backIV.setOnClickListener { onBackPressed() }

        binding.loginTV.setOnClickListener { onBackPressed() }

        binding.signUpBtn.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

    }

}