package com.buzzware.powerliftingacademy.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.NotificationActivity
import com.buzzware.powerliftingacademy.activities.UploadCourseActivity
import com.buzzware.powerliftingacademy.adapters.CoursesAdapter
import com.buzzware.powerliftingacademy.adapters.HomeAdapter
import com.buzzware.powerliftingacademy.databinding.FragmentCoursesBinding
import com.buzzware.powerliftingacademy.model.WorkoutPlan
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class CoursesFragment : Fragment() {

    private val binding: FragmentCoursesBinding by lazy {
        FragmentCoursesBinding.inflate(layoutInflater)
    }

    private val workoutPlanList: ArrayList<WorkoutPlan> = arrayListOf()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        getWorkoutPlan()
        setListener()

        return binding.root
    }

    private fun setAdapter() {

        binding.itemRV.layoutManager = LinearLayoutManager(fragmentContext)
        binding.itemRV.adapter = CoursesAdapter(fragmentContext,workoutPlanList)

    }

    private fun getWorkoutPlan() {
        binding.progressBar.visibility = View.VISIBLE
        Firebase.firestore.collection("courses")
            .addSnapshotListener { value, error ->

                if (error != null) {
                    Toast.makeText(fragmentContext, "${error.message}", Toast.LENGTH_SHORT).show()
                    Log.d("getQuoteAlertList", "getQuoteAlertList: ${error.message}")
                    binding.progressBar.visibility = View.GONE
                    return@addSnapshotListener
                }

                workoutPlanList.clear()
                value?.forEach {
                    val workout = it.toObject(WorkoutPlan::class.java)
                    workoutPlanList.add(workout)
                }
                setAdapter()
                binding.progressBar.visibility = View.GONE
            }
    }

    private fun setListener() {

        binding.notificationIV.setOnClickListener {
            startActivity(Intent(fragmentContext, NotificationActivity::class.java))
        }

        binding.uploadBtn.setOnClickListener {
            startActivity(Intent(fragmentContext, UploadCourseActivity::class.java))
        }

    }

    private lateinit var fragmentContext: Context
    override fun onAttach(context: Context) {
        super.onAttach(context)
        fragmentContext = context
    }

}