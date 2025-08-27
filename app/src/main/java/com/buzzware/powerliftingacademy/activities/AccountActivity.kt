package com.buzzware.powerliftingacademy.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.ActivityAccountBinding
import com.buzzware.powerliftingacademy.utils.UserSession
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage

class AccountActivity : AppCompatActivity() {

    private val binding: ActivityAccountBinding by lazy {
        ActivityAccountBinding.inflate(layoutInflater)
    }

    private var imageURI: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setListener()

    }

    private fun setListener() {

        binding.backIV.setOnClickListener { onBackPressed() }

        binding.apply {
            firstNameEt.setText(UserSession.user.firstName)
            lastNameEt.setText(UserSession.user.lastName)
            emailEt.setText(UserSession.user.email)
            passwordEt.setText(UserSession.user.password)
            phoneEt.setText(UserSession.user.phoneNumber)

            if (UserSession.user.image!!.isNotEmpty()) {
                Glide.with(this@AccountActivity).load(UserSession.user.image)
                    .into(profileIV)
            } else {
                Glide.with(this@AccountActivity).load(R.drawable.place_holder).into(profileIV)
            }

            profileIV.setOnClickListener {
                openGalleryOrFilePicker()
            }

            uploadBtn.setOnClickListener {
                saveInfo(
                    firstNameEt.text.toString(),
                    lastNameEt.text.toString(),
                    emailEt.text.toString(),
                    phoneEt.text.toString()
                )
            }
        }
    }

    private fun openGalleryOrFilePicker() {
        ImagePicker.with(this)
            .cropSquare()
            .compress(1024)
            .maxResultSize(1080, 1080)
            .start()
    }

    private fun saveInfo(
        firstName: String,
        lastName: String,
        email: String,
        phone: String
    ) {
        binding.progressBar.visibility = View.VISIBLE
        if (imageURI != null) {
            val storage = FirebaseStorage.getInstance().reference.child("Users/${UserSession.user.userId}.jpg")
            Log.d("EditProfile", "saveInfo:$imageURI ")
            val uploadTask = storage.putFile(imageURI!!)
            uploadTask.addOnSuccessListener {
                Log.d("EditProfile", "saveInfo:${it.metadata} ")
                storage.downloadUrl.addOnSuccessListener {
                    Log.d("EditProfile", "saveInfo:${it} ")
                    val userUpdate = hashMapOf(
                        "firstName" to firstName,
                        "lastName" to firstName,
                        "phoneNumber" to phone,
                        "image" to it.toString()
                    ) as Map<String, Any>
                    UserSession.user.image = it.toString()

                    Firebase.firestore.collection("Users").document(UserSession.user.userId!!)
                        .update(userUpdate)
                        .addOnSuccessListener {
                            UserSession.user.firstName = firstName
                            UserSession.user.lastName = lastName
                            UserSession.user.email = email
                            UserSession.user.phoneNumber = phone

                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(
                                this@AccountActivity,
                                "Profile Updated!",
                                Toast.LENGTH_SHORT
                            ).show()

                        }.addOnFailureListener {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(
                                this@AccountActivity,
                                it.message.toString(),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }.addOnFailureListener {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@AccountActivity,
                        it.message.toString(),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }.addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "${it.message}", Toast.LENGTH_SHORT).show()
                Log.d("EditProfile", "saveInfo:addOnFailureListener ${it.message} ")
            }
        } else {
            val userUpdate = hashMapOf(
                "firstName" to firstName,
                "lastName" to lastName,
                "email" to email,
                "phoneNumber" to phone
            ) as Map<String, Any>
            Log.d("EditProfile", "saveInfo:else ")
            Firebase.firestore.collection("Users").document(UserSession.user.userId!!)
                .update(userUpdate)
                .addOnSuccessListener {
                    UserSession.user.firstName = firstName
                    UserSession.user.lastName = lastName
                    UserSession.user.email = email
                    UserSession.user.phoneNumber = phone
                    binding.progressBar.visibility = View.GONE
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@AccountActivity, "Profile Updated", Toast.LENGTH_SHORT)
                        .show()
                }.addOnFailureListener {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@AccountActivity,
                        it.message.toString(),
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            Glide.with(this).load(data?.data).into(binding.profileIV)
            imageURI = data!!.data
        } else if (resultCode == ImagePicker.RESULT_ERROR) {
            Toast.makeText(this@AccountActivity, ImagePicker.getError(data), Toast.LENGTH_SHORT).show()
        }
    }
}