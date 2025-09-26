package com.buzzware.powerliftingacademy.activities

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.adapters.HomeAdapter
import com.buzzware.powerliftingacademy.adapters.TrainingSessionOverviewAdapter
import com.buzzware.powerliftingacademy.databinding.ActivityDetailBinding
import com.buzzware.powerliftingacademy.model.TrainingSession
import com.buzzware.powerliftingacademy.model.User
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private val binding: ActivityDetailBinding by lazy {
        ActivityDetailBinding.inflate(layoutInflater)
    }

    private lateinit var player: ExoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        player = ExoPlayer.Builder(this@DetailActivity).build()
        binding.playerView.player = player

        val trainingSession = intent.getParcelableExtra<TrainingSession>("trainingSession")

        if (trainingSession!!.videoURL!!.isNotEmpty()) {
            playVideo(trainingSession.videoURL!!)
        }

        Log.d("Logger", "onCreate: $trainingSession")

        Firebase.firestore.collection("Users").document(trainingSession!!.userId.toString())
            .get().addOnSuccessListener { task ->
                if (task.exists()) {
                    val user = task.toObject(User::class.java)
                    if (user!!.image!!.isNotEmpty()) {
                        Glide.with(this@DetailActivity).load(user.image).into(binding.profileIV)
                    }
                    binding.nameTv.text = "${user.firstName} ${user.lastName}"
                }
            }

        binding.apply {
            dateTimeTv.text = convertMillisToDate(trainingSession!!.date)
            setAdapter(trainingSession.trainingList,trainingSession.Id.toString())
        }

        setListener()

    }

    private fun setListener() {

        binding.backIV.setOnClickListener { onBackPressed() }

    }

    private fun playVideo(url: String) {
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.playWhenReady = true
    }

    private fun setAdapter(trainingSession: ArrayList<TrainingSession.ExercisePlan>, id: String) {
        binding.workoutRv.layoutManager = LinearLayoutManager(this@DetailActivity)
        binding.workoutRv.adapter = TrainingSessionOverviewAdapter(id,trainingSession)
    }

    private fun convertMillisToDate(millis: Long): String {
        val sdf = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    override fun onDestroy() {
        super.onDestroy()
        player.release()
    }
}