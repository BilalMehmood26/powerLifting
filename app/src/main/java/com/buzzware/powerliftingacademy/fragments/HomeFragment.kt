package com.buzzware.powerliftingacademy.fragments

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.lifecycle.withStateAtLeast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.NotificationActivity
import com.buzzware.powerliftingacademy.adapters.CalendarAdapter
import com.buzzware.powerliftingacademy.adapters.HomeAdapter
import com.buzzware.powerliftingacademy.databinding.FragmentHomeBinding
import com.buzzware.powerliftingacademy.model.TrainingSession
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
class HomeFragment : Fragment() {

    private val binding : FragmentHomeBinding by lazy {
        FragmentHomeBinding.inflate(layoutInflater)
    }

    private val filteredSessionList : ArrayList<TrainingSession> = arrayListOf()
    private val sessionList : ArrayList<TrainingSession> = arrayListOf()
    private lateinit var selectedDate: LocalDate

    private lateinit var homeAdapter: HomeAdapter

    private var listener: OnFragmentItemClickListener? = null

    interface OnFragmentItemClickListener {
        fun onFragmentProfileClicked(message: String)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View {

        setCalendar()
        setListener()
        getTrainingSessions()

        return binding.root
    }

    private fun setAdapter(sessionList : ArrayList<TrainingSession>) {
        if(sessionList.isNotEmpty()){
            binding.placeHolderTv.visibility = View.GONE
        }else{
            binding.placeHolderTv.visibility = View.VISIBLE
        }
        binding.itemRV.layoutManager = LinearLayoutManager(fragmentContext)
        homeAdapter = HomeAdapter(fragmentContext, sessionList)
        binding.itemRV.adapter = homeAdapter
    }

    private fun getTrainingSessions(){
        val traineeIds: Set<String> = UserSession.user.allowedServiceTrainees.keys

        Firebase.firestore.collection("TrainingSessions").addSnapshotListener { snapshot, error ->

            if(error !=null){
                Toast.makeText(fragmentContext, "$error", Toast.LENGTH_SHORT).show()
                return@addSnapshotListener
            }

            sessionList.clear()
            if (snapshot != null && !snapshot.isEmpty) {
                val sessions: List<TrainingSession> = snapshot.toObjects(TrainingSession::class.java)

                val filtered = sessions.filter { session ->
                    val uid = session.userId
                    uid != null && traineeIds.contains(uid)
                }

                sessionList.addAll(filtered)
            }
            selectedDateData(System.currentTimeMillis())
        }
    }

    private fun selectedDateData(selectedMillisSeconds: Long){
        filteredSessionList.clear()
        sessionList.forEach {
            if(isSameDate(selectedMillisSeconds,it.date)){
                filteredSessionList.add(it)
            }
        }
        setAdapter(filteredSessionList)
        homeAdapter.notifyDataSetChanged()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun isSameDate(selectedMillisSeconds: Long, dbMillisSeconds: Long): Boolean {
        val date1 = Instant.ofEpochMilli(selectedMillisSeconds)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        val date2 = Instant.ofEpochMilli(dbMillisSeconds)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        return date1.isEqual(date2)
    }


    private fun setListener() {

        binding.nameTv.text = UserSession.user.firstName
        if(UserSession.user.image!!.isNotEmpty()){
            Glide.with(fragmentContext).load(UserSession.user.image).into(binding.profileIV)
        }else{
            Glide.with(fragmentContext).load(R.drawable.place_holder).into(binding.profileIV)
        }
        binding.scheduleTv.text = "${getString(R.string.schedule_on)} ${formatMillisToCustomDate(System.currentTimeMillis())}"
        binding.prevIV.setOnClickListener {
            selectedDate = selectedDate.minusMonths(1)
            setMonthView()
        }

        binding.nextIV.setOnClickListener {
            selectedDate = selectedDate.plusMonths(1)
            setMonthView()
        }

        binding.profileLayout.setOnClickListener {
            listener?.onFragmentProfileClicked("Hello from Fragment!")
        }

        binding.notificationIV.setOnClickListener {
            startActivity(Intent(fragmentContext, NotificationActivity::class.java))
        }
    }

    private fun setCalendar() {
        selectedDate = LocalDate.now()
        setMonthView()
    }


    private fun setMonthView() {
        binding.monthYearTV.text = monthYearFromDate(selectedDate)
        val daysInMonth = daysInMonthArray(selectedDate)
        val calendarAdapter = CalendarAdapter(fragmentContext, daysInMonth,selectedDate){
            Log.d("selectedDate", "setMonthView: $it")
            binding.scheduleTv.text = "${getString(R.string.schedule_on)} ${formatMillisToCustomDate(it)}"
            selectedDateData(it)
        }
        val layoutManager = GridLayoutManager(requireActivity(), 7)
        binding.calendarRecyclerView.layoutManager = layoutManager
        binding.calendarRecyclerView.adapter = calendarAdapter
    }

    private fun daysInMonthArray(date: LocalDate): ArrayList<String> {
        val daysInMonthArray = ArrayList<String>()
        val yearMonth = YearMonth.from(date)
        val daysInMonth = yearMonth.lengthOfMonth()
        val firstOfMonth = selectedDate.withDayOfMonth(1)
        val dayOfWeek = firstOfMonth.dayOfWeek.value

        for (i in 1..42) {
            if (i <= dayOfWeek || i > daysInMonth + dayOfWeek) {
                daysInMonthArray.add("")
            } else {
                daysInMonthArray.add((i - dayOfWeek).toString())
            }
        }

        return daysInMonthArray
    }

    private fun monthYearFromDate(date: LocalDate): String {
        val formatter = DateTimeFormatter.ofPattern("MMMM yyyy")
        return date.format(formatter)
    }

    private lateinit var fragmentContext : Context

    override fun onAttach(context: Context) {
        super.onAttach(context)
        fragmentContext = context

        if (context is OnFragmentItemClickListener) {
            listener = context
        } else {
            throw RuntimeException("$context must implement OnFragmentButtonClickListener")
        }
    }

    private fun formatMillisToCustomDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMMM", Locale.getDefault())
        return sdf.format(Date(millis))
    }
}