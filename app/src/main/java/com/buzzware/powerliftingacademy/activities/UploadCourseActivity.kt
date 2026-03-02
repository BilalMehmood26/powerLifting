package com.buzzware.powerliftingacademy.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.ActivityUploadCourseBinding
import com.buzzware.powerliftingacademy.fragments.CourseContentFragment
import com.buzzware.powerliftingacademy.model.WorkoutPlan
import com.buzzware.powerliftingacademy.utils.UserSession
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class UploadCourseActivity : BaseActivity() {

    private val binding: ActivityUploadCourseBinding by lazy {
        ActivityUploadCourseBinding.inflate(layoutInflater)
    }

    private var imageURI: Uri? = null
    private var categoryList: ArrayList<String> = arrayListOf()
    private var episodeList: ArrayList<WorkoutPlan.SubWorkOutPlan> = arrayListOf()
    private var category = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        categoryList = arrayListOf(
            getString(R.string.basic),
            getString(R.string.intermediate),
            getString(R.string.expert)
        )

        setListener()

    }

    private fun setListener() {

        binding.apply {
            backIV.setOnClickListener { onBackPressed() }

            binding.categoryEt.setItems(categoryList)
            binding.categoryEt.setOnSpinnerItemSelectedListener<String> { oldIndex, oldItem, newIndex, newText ->
                category = categoryList[newIndex]
            }

            uploadVideoBtn.setOnClickListener {
                val dialog = CourseContentFragment {
                    Log.d("episodeList", "setListener: $it")
                    episodeList.addAll(it)
                }
                dialog.show(supportFragmentManager, "FullScreenDialog")
            }

            saveBtn.setOnClickListener {
                val title = titleEt.text.toString()
                val duration = durationEt.text.toString()
                val price = priceEt.text.toString()
                val description = descriptionEt.text.toString()

                when {
                    title.isEmpty() -> titleEt.error = "require"
                    duration.isEmpty() -> durationEt.error = "require"
                    price.isEmpty() -> priceEt.error = "require"
                    description.isEmpty() -> descriptionEt.error = "require"
                    category.isEmpty() -> Toast.makeText(
                        this@UploadCourseActivity,
                        "Please select category",
                        Toast.LENGTH_SHORT
                    ).show()

                    episodeList.isEmpty() -> Toast.makeText(
                        this@UploadCourseActivity,
                        "Please add video",
                        Toast.LENGTH_SHORT
                    ).show()

                    else -> {
                        uploadCourse(
                            title,
                            duration.toInt(),
                            price,
                            description,
                            category,
                            imageURI
                        )
                    }
                }
            }

            uploadImageIv.setOnClickListener {
                openGalleryOrFilePicker()
            }
        }
    }

    private fun uploadCourse(
        title: String,
        duration: Int,
        price: String,
        description: String,
        category: String,
        imageURI: Uri?
    ) {
        binding.progressBar.visibility = View.VISIBLE
        val courseID = UUID.randomUUID().toString()
        var listCount = episodeList.size
        if (imageURI != null) {
            val storage = FirebaseStorage.getInstance().reference.child("coursePlan/$courseID.jpg")
            val uploadTask = storage.putFile(imageURI)
            uploadTask.addOnSuccessListener {
                storage.downloadUrl.addOnSuccessListener {
                    val coursePlan = hashMapOf(
                        "courseID" to courseID,
                        "title" to title,
                        "duration" to duration,
                        "price" to price,
                        "description" to description,
                        "category" to category,
                        "userId" to UserSession.user.userId,
                        "thumbnail" to it.toString(),
                    )
                    Firebase.firestore.collection("courses").document(courseID).set(coursePlan)
                        .addOnSuccessListener {
                            episodeList.forEach { episode ->
                                val episodeID = UUID.randomUUID().toString()
                                val episodeStorage =
                                    FirebaseStorage.getInstance().reference.child("episodePlan/$episodeID.jpg")
                                val uploadEpisode =
                                    episodeStorage.putFile(episode.videoUri!!.toUri())
                                uploadEpisode.addOnSuccessListener {
                                    episodeStorage.downloadUrl.addOnSuccessListener {
                                        val episodePlan = hashMapOf(
                                            "episodeID" to episodeID,
                                            "title" to episode.title,
                                            "time" to episode.time,
                                            "aboutDescription" to episode.aboutDescription,
                                            "duration" to episode.duration,
                                            "sets" to episode.sets,
                                            "reps" to episode.reps,
                                            "length" to episode.length,
                                            "goals" to episode.goals,
                                            "videoUri" to it.toString(),
                                        )

                                        Firebase.firestore.collection("courses").document(courseID)
                                            .collection("Episode").document(episodeID)
                                            .set(episodePlan).addOnSuccessListener {
                                                Log.d("Episode", "uploadCourse: $episode")
                                                createCourseChat(
                                                    courseID,
                                                    title,
                                                    UserSession.user.userId.toString()
                                                )
                                                listCount--
                                                if (listCount == 0) {
                                                    binding.progressBar.visibility = View.GONE
                                                    finish()
                                                }
                                            }.addOnFailureListener {
                                                binding.progressBar.visibility = View.GONE
                                                Toast.makeText(
                                                    this@UploadCourseActivity,
                                                    "${it.message}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                    }
                                }
                            }
                        }.addOnFailureListener {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(this, "${it.message}", Toast.LENGTH_SHORT)
                                .show()
                        }
                }
            }
        } else {
            binding.progressBar.visibility = View.GONE
            Toast.makeText(this, "Please add image", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createCourseChat(courseId: String, courseName: String, creatorId: String) {
        val chatData = hashMapOf(
            "chatType" to "many",
            "chatName" to courseName,
            "ownerId" to creatorId,
            "participants" to hashMapOf(creatorId to true),
            "lastMessage" to null
        )

        Firebase.firestore.collection("Chats").document(courseId)
            .set(chatData)
            .addOnSuccessListener {
                Log.d("Chat", "Group chat created for course $courseName")
            }
            .addOnFailureListener {
                Log.e("Chat", "Error creating chat: ${it.message}")
            }
    }


    private fun openGalleryOrFilePicker() {
        ImagePicker.with(this)
            .cropSquare()
            .compress(1024)
            .maxResultSize(1080, 1080)
            .start()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            binding.imageIv.visibility = View.VISIBLE
            Glide.with(this).load(data?.data).into(binding.imageIv)
            imageURI = data!!.data
        } else if (resultCode == ImagePicker.RESULT_ERROR) {
            binding.imageIv.visibility = View.GONE
            Toast.makeText(
                this@UploadCourseActivity,
                ImagePicker.getError(data),
                Toast.LENGTH_SHORT
            ).show()
        } else {
            binding.imageIv.visibility = View.GONE
        }
    }
}