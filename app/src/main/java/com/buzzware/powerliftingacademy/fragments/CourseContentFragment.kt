package com.buzzware.powerliftingacademy.fragments

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.adapters.ChatAdapter
import com.buzzware.powerliftingacademy.adapters.EpisodeAdapter
import com.buzzware.powerliftingacademy.databinding.FragmentChatBinding
import com.buzzware.powerliftingacademy.databinding.FragmentCourseContentBinding
import com.buzzware.powerliftingacademy.model.WorkoutPlan
import com.github.dhaval2404.imagepicker.ImagePicker

class CourseContentFragment(val callbackList: (ArrayList<WorkoutPlan.SubWorkOutPlan>) -> Unit) :
    DialogFragment() {

    private val binding: FragmentCourseContentBinding by lazy {
        FragmentCourseContentBinding.inflate(layoutInflater)
    }
    private lateinit var fragmentContext: Context

    private val episodeList: ArrayList<WorkoutPlan.SubWorkOutPlan> =
        arrayListOf(WorkoutPlan.SubWorkOutPlan())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Material_Light_NoActionBar_Fullscreen)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        setAdapter()

        binding.apply {
            addEpisodeBtn.setOnClickListener {
                addNewEpisode()
            }

            saveBtn.setOnClickListener {
                callbackList.invoke(episodeList)
                dismiss()
            }
        }
        return binding.root
    }

    private fun setAdapter() {
        binding.courseContentRv.layoutManager = LinearLayoutManager(fragmentContext)
       val adapter = EpisodeAdapter(episodeList, deleteItem = { index ->
            if (index >= 0 && index < episodeList.size) {
                episodeList.removeAt(index)
                binding.courseContentRv.adapter?.notifyItemRemoved(index)
                binding.courseContentRv.adapter?.notifyItemRangeChanged(index, episodeList.size)
            }
        }, onVideoPickRequested = { position ->
            selectedVideoPosition = position
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
            intent.type = "video/*"
            videoPickerLauncher.launch(intent)
        }, selectedList = {
            Log.d("CallBack", "setAdapter: $it")
        })

        binding.courseContentRv.adapter = adapter

    }

    private var selectedVideoPosition = -1

    private val videoPickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri = result.data?.data
                uri?.let {
                    episodeList[selectedVideoPosition].videoUri = it.toString()
                    binding.courseContentRv.adapter?.notifyItemChanged(selectedVideoPosition)
                }
            }
        }

    private fun addNewEpisode() {
        val newEpisode = WorkoutPlan.SubWorkOutPlan()
        episodeList.add(newEpisode)
        binding.courseContentRv.adapter?.notifyItemInserted(episodeList.size - 1)
        binding.courseContentRv.scrollToPosition(episodeList.size - 1)
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        fragmentContext = context
    }
}