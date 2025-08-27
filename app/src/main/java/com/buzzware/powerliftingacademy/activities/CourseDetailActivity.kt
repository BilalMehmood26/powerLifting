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
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.adapters.CoursesContentAdapter
import com.buzzware.powerliftingacademy.databinding.ActivityCourseDetailBinding
import com.buzzware.powerliftingacademy.model.WorkoutPlan
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class CourseDetailActivity : AppCompatActivity() {

    private val binding: ActivityCourseDetailBinding by lazy {
        ActivityCourseDetailBinding.inflate(layoutInflater)
    }

    private val subWorkoutPlanList: ArrayList<WorkoutPlan.SubWorkOutPlan> = arrayListOf()

    private var player: ExoPlayer? = null
    private var documentID = ""
    private var category = ""
    private var title = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)


        documentID = intent.getStringExtra("itemId")!!
        category = intent.getStringExtra("type")!!
        title = intent.getStringExtra("title")!!


        getSubWorkoutPlan()
        setListener()

    }

    private fun initializePlayer(videoUrl: String) {
        player = ExoPlayer.Builder(this).build()
        binding.playerView.player = player

        val mediaItem = MediaItem.fromUri(Uri.parse(videoUrl))
        player?.setMediaItem(mediaItem)
        player?.prepare()
        player?.playWhenReady = true
    }

    private fun getSubWorkoutPlan() {
        binding.progressBar.visibility = View.VISIBLE
        Firebase.firestore.collection("courses").document(documentID)
            .collection("Episode")
            .addSnapshotListener { value, error ->

                if (error != null) {
                    Toast.makeText(
                        this@CourseDetailActivity,
                        "${error.message}",
                        Toast.LENGTH_SHORT
                    )
                        .show()
                    Log.d("getQuoteAlertList", "getQuoteAlertList: ${error.message}")
                    binding.progressBar.visibility = View.GONE
                    return@addSnapshotListener
                }

                subWorkoutPlanList.clear()
                value?.forEach {
                    val workout = it.toObject(WorkoutPlan.SubWorkOutPlan::class.java)
                    subWorkoutPlanList.add(workout)
                }
                setAdapter()
                binding.progressBar.visibility = View.GONE
            }
    }

    private fun setAdapter() {
        binding.itemRV.layoutManager = LinearLayoutManager(this)
        binding.itemRV.adapter = CoursesContentAdapter(this, subWorkoutPlanList, itemCallback = {
            binding.apply {
                initializePlayer(it.videoUri!!)
            }
        }, detailsCallback = {item->
               val intent = Intent(this@CourseDetailActivity, EpisodeDetailsActivity::class.java)
            intent.putExtra("item", item)
            startActivity(intent)
            overridePendingTransition(
                androidx.appcompat.R.anim.abc_fade_in,
                androidx.appcompat.R.anim.abc_fade_out
            )
        })
    }

    private fun setListener() {
        binding.backIV.setOnClickListener { onBackPressed() }

        binding.apply {
            titleTv.text = title
            typeTv.text = category
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(
            androidx.appcompat.R.anim.abc_fade_in,
            androidx.appcompat.R.anim.abc_fade_out
        )
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }
}