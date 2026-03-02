package com.buzzware.powerliftingacademy.activities

import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.ActivityDetailBinding
import com.buzzware.powerliftingacademy.databinding.ActivityEpisodeDetailsBinding
import com.buzzware.powerliftingacademy.model.WorkoutPlan
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem

class EpisodeDetailsActivity : BaseActivity() {

    private val binding : ActivityEpisodeDetailsBinding by lazy {
        ActivityEpisodeDetailsBinding.inflate(layoutInflater)
    }

    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        binding.apply {
            val episode = intent.getParcelableExtra<WorkoutPlan.SubWorkOutPlan>("item")
            episode?.let {
                daysTv.text = "${it.time} ${getString(R.string.days)}"
                timeTv.text = "${getString(R.string.total_time)} ${it.time}"
                caloryBurnTv.text = "${getString(R.string.about_description)}: ${it.aboutDescription}"
                titleTv.text = it.title
                setsTv.text =  "${getString(R.string.sets)} ${it.sets}\t\t\t${getString(R.string.reps)} ${it.reps}"
                goalsTv.text =  "${getString(R.string.goals)}: ${it.goals}"
                lengthTv.text =  "${getString(R.string.length)}: ${it.length} ${getString(R.string.days_a_week)}"
                initializePlayer(it.videoUri!!)
            }
        }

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

    private fun setListener() {

        binding.backIV.setOnClickListener { onBackPressed() }


    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }
}