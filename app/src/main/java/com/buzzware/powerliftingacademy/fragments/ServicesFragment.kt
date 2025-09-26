package com.buzzware.powerliftingacademy.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import com.buzzware.powerliftingacademy.activities.UploadServiceActivity
import com.buzzware.powerliftingacademy.adapters.CoursesAdapter
import com.buzzware.powerliftingacademy.adapters.HomeAdapter
import com.buzzware.powerliftingacademy.adapters.ServicesAdapter
import com.buzzware.powerliftingacademy.databinding.FragmentServicesBinding
import com.buzzware.powerliftingacademy.model.Service
import com.buzzware.powerliftingacademy.model.WorkoutPlan
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class ServicesFragment : Fragment() {

    private val binding : FragmentServicesBinding by lazy {
        FragmentServicesBinding.inflate(layoutInflater)
    }

    private val serviceList : ArrayList<Service> = arrayListOf()
    private var myServicesAdapter: ServicesAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View {

        setListener()
        getServices()
        return binding.root
    }

    private fun getServices(){
        binding.progressBar.visibility = View.VISIBLE
        Firebase.firestore.collection("services").addSnapshotListener { value, error ->

            if (error != null) {
                Toast.makeText(fragmentContext, "${error.message}", Toast.LENGTH_SHORT).show()
                Log.d("getQuoteAlertList", "getQuoteAlertList: ${error.message}")
                binding.progressBar.visibility = View.GONE
                return@addSnapshotListener
            }


            serviceList.clear()
            value?.forEach {
                val service = it.toObject(Service::class.java)
                if(UserSession.user.userId == service.userId){
                    serviceList.add(service)
                }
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
            startActivity(Intent(fragmentContext, UploadServiceActivity::class.java))
        }

        binding.searchEt.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                myServicesAdapter?.filter(s.toString())
            }
        })
    }

    private fun setAdapter() {
        if(serviceList.isNotEmpty()){
            binding.placeHolderTv.visibility = View.GONE
        }else{
            binding.placeHolderTv.visibility = View.VISIBLE
        }
        binding.itemRV.layoutManager = LinearLayoutManager(fragmentContext)
        myServicesAdapter = ServicesAdapter(fragmentContext, serviceList)
        binding.itemRV.adapter = myServicesAdapter
    }


    private lateinit var fragmentContext : Context
    override fun onAttach(context: Context) {
        super.onAttach(context)
        fragmentContext = context
    }

}