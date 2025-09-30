package com.buzzware.powerliftingacademy.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.ActivitySignInBinding
import com.buzzware.powerliftingacademy.model.User
import com.buzzware.powerliftingacademy.utils.ForgotPasswordDialog
import com.buzzware.powerliftingacademy.utils.LocationUtility
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.FirebaseMessaging

class SignInActivity : BaseActivity() {

    private val binding: ActivitySignInBinding by lazy {
        ActivitySignInBinding.inflate(layoutInflater)
    }

    private lateinit var mGoogleSignInClient: GoogleSignInClient
    private val RC_SIGN_IN = 100
    private var token = ""
    private lateinit var locationUtility: LocationUtility
    private var userLat = 0.0
    private var userLng = 0.0
    private lateinit var dialog: ForgotPasswordDialog

    val REQUEST_CODE = 1000
    val db = Firebase.firestore
    private var visibility = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("63523408937-hup6g4c8sn3o52i50mrb0uq2pe4in87p.apps.googleusercontent.com")
            .requestEmail()
            .build()

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso)

        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
            false


        setListener()
        locationUtility = LocationUtility(this@SignInActivity)

        if (ActivityCompat.checkSelfPermission(
                this@SignInActivity,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this@SignInActivity,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this@SignInActivity,
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ),
                REQUEST_CODE
            )
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_SIGN_IN) {
            binding.progressBar.visibility = View.VISIBLE
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                account?.let {
                    val idToken = account.idToken

                    FirebaseMessaging.getInstance().token.addOnCompleteListener {
                        token = it.result
                        Log.d("GoogleSignIn", "token : $token");
                    }
                    val credential = GoogleAuthProvider.getCredential(idToken, null)
                    Firebase.auth.signInWithCredential(credential)
                        .addOnSuccessListener { authResult ->
                            val userId = Firebase.auth.currentUser?.uid.toString()

                            Log.d("GoogleSignIn", "Google Auth Success: $userId")
                            db.collection("Users").document(userId)
                                .get()
                                .addOnSuccessListener { document ->
                                    if (document.exists()) {
                                        Log.d("GoogleSignIn", "Google Auth User Exists")
                                        getUserDetails(userId)
                                    } else {
                                        Log.d("GoogleSignIn", "Google Auth New User")
                                        signUpDetails(
                                            account.displayName.toString(),
                                            account.email.toString(),
                                            token,
                                            account.idToken!!,
                                            account.photoUrl.toString()
                                        )
                                    }
                                }
                                .addOnFailureListener { exception ->
                                    binding.progressBar.visibility = View.GONE
                                    Log.d(
                                        "GoogleSignIn",
                                        "Error fetching user: ${exception.message}"
                                    )
                                    Toast.makeText(
                                        this@SignInActivity,
                                        "Failed to fetch user data.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        }
                        .addOnFailureListener { exception ->
                            Log.d("GoogleSignIn", "Google Auth Failed: ${exception.message}")
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(
                                this@SignInActivity,
                                "Authentication Failed: ${exception.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                }
            } catch (e: ApiException) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Authentication failed: ${e.message}", Toast.LENGTH_SHORT)
                    .show()
                Log.e("GoogleSignIn", "Google sign-in failed with ApiException: ${e.statusCode}")
                e.printStackTrace()
            }
        }
    }

    private fun signUpDetails(
        fullName: String,
        email: String,
        token: String,
        authToken: String,
        image: String
    ) {
        locationUtility.requestLocationUpdates { currentLocation ->
            userLat = currentLocation.latitude
            userLng = currentLocation.longitude

            val user = hashMapOf(
                "email" to email,
                "userId" to FirebaseAuth.getInstance().currentUser!!.uid,
                "lat" to userLat,
                "lng" to userLng,
                "firstName" to fullName,
                "lastName" to "",
                "phoneNumber" to "",
                "authToken" to authToken,
                "token" to token,
                "image" to image,
                "password" to "",
                "userRole" to "coach"
            )

            val userModel = User(
                email = email,
                userId = FirebaseAuth.getInstance().currentUser!!.uid,
                lat = userLat,
                lng = userLng,
                firstName = fullName,
                lastName = "",
                token = token,
                image = image,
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
                    Toast.makeText(this@SignInActivity, it.message.toString(), Toast.LENGTH_SHORT)
                        .show()
                }
            locationUtility.removeLocationUpdates()
        }

    }

    private fun setListener() {

        binding.backIV.setOnClickListener { onBackPressed() }
        binding.registerTV.setOnClickListener { onBackPressed() }
        binding.forgetTV.setOnClickListener {
            dialog = ForgotPasswordDialog(this)
            dialog.show()
        }
        /*  binding.apply {
              iconVisibility.setOnClickListener {

                  if (visibility) {

                      iconVisibility.setImageResource(R.drawable.eye_visibility)
                      passwordEt.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                      passwordEt.setSelection(passwordEt.text.length)
                      visibility = false

                  } else {

                      iconVisibility.setImageResource(R.drawable.eye_invisible)
                      passwordEt.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                      passwordEt.setSelection(passwordEt.text.length)
                      visibility = true
                  }
              }

          }*/

        binding.googleSignInBtn.setOnClickListener {
            mGoogleSignInClient.signOut().addOnCompleteListener(this) {
                val signInIntent = mGoogleSignInClient.signInIntent
                startActivityForResult(signInIntent, RC_SIGN_IN)
            }
        }

        binding.signInBtn.setOnClickListener {
            val email = binding.emailEt.text.toString()
            val password = binding.passwordEt.text.toString()

            when {
                email.isEmpty() -> binding.emailEt.error = "Required"
                password.isEmpty() -> binding.passwordEt.error = "Required"
                else -> login(email, password)
            }
        }

    }

    private fun login(email: String, password: String) {
        binding.progressBar.visibility = View.VISIBLE
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    FirebaseMessaging.getInstance().token.addOnSuccessListener {
                        updateToken(it, task.result.user!!.uid)
                    }.addOnFailureListener {
                        Toast.makeText(this, it.message.toString(), Toast.LENGTH_SHORT).show()
                        getUserDetails(task.result.user!!.uid)
                    }
                } else {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, task.exception!!.message, Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun updateToken(token: String, userID: String) {
        val user = hashMapOf(
            "token" to token,
            "isOnline" to true
        ) as Map<String, Any>
        db.collection("Users").document(userID).update(user)
            .addOnSuccessListener {
                getUserDetails(userID)
            }.addOnFailureListener {
                Toast.makeText(this@SignInActivity, it.message.toString(), Toast.LENGTH_SHORT)
                    .show()
                getUserDetails(userID)
            }
    }

    private fun getUserDetails(uid: String) {
        db.collection("Users").document(uid).get().addOnSuccessListener { response ->

            if (response.exists()) {
                binding.progressBar.visibility = View.GONE
                val user = response.toObject(User::class.java)
                UserSession.user = user!!

                if (user.userRole.equals("coach")) {
                    val intent = Intent(this, DashboardActivity::class.java)
                    startActivity(intent)
                    finish()
                    overridePendingTransition(
                        androidx.appcompat.R.anim.abc_fade_in,
                        androidx.appcompat.R.anim.abc_fade_out
                    )
                } else {
                    FirebaseAuth.getInstance().signOut()
                    Toast.makeText(this@SignInActivity, "Access not granted", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }.addOnFailureListener { error ->
            binding.progressBar.visibility = View.GONE
            Toast.makeText(this, error.message, Toast.LENGTH_SHORT).show()
        }
    }
}