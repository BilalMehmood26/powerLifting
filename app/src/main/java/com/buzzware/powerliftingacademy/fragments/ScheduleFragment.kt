package com.buzzware.powerliftingacademy.fragments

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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSmoothScroller
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.NotificationActivity
import com.buzzware.powerliftingacademy.adapters.CalendarAdapter
import com.buzzware.powerliftingacademy.adapters.HomeAdapter
import com.buzzware.powerliftingacademy.adapters.HorizontalCalendarAdapter
import com.buzzware.powerliftingacademy.databinding.FragmentScheduleBinding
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
class ScheduleFragment : Fragment() {

    private val binding: FragmentScheduleBinding by lazy {
        FragmentScheduleBinding.inflate(layoutInflater)
    }

    private val sessionList: ArrayList<TrainingSession> = arrayListOf()
    private val filteredSessionList: ArrayList<TrainingSession> = arrayListOf()

    private lateinit var calendarAdapter: CalendarAdapter
    private lateinit var homeAdapter: HomeAdapter
    private lateinit var selectedDate: LocalDate

    private var currentMonth = LocalDate.now().monthValue
    private var currentYear = LocalDate.now().year

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        setCalendar()
        setListener()
        getTrainingSessions()

        return binding.root
    }

    private fun setCalendar() {
        selectedDate = LocalDate.now()
        setMonthView()
    }

 /*   private fun setMonthView() {
        binding.monthYearTV.text = monthYearFromDate(selectedDate)
        val daysInMonth = daysInMonthArray(selectedDate)
        val cleanedList = daysInMonth.filter { it.isNotEmpty() }
        val calendarAdapter = HorizontalCalendarAdapter(
            fragmentContext,
            cleanedList,
            selectedDate, selectedDateMilliseconds = { miliseconds ->
                Log.d("selectedDate", "setMonthView: $daysInMonth")
                selectedDateData(miliseconds)
                binding.scheduleTv.text = "Schedule on ${formatMillisToCustomDate(miliseconds)}"
            }, currentPosition = {
                val layoutManager =
                    binding.calendarRecyclerView.layoutManager as LinearLayoutManager
                val smoothScroller =
                    object : LinearSmoothScroller(binding.calendarRecyclerView.context) {
                        override fun getVerticalSnapPreference(): Int {
                            return SNAP_TO_START
                        }
                    }
                smoothScroller.targetPosition = it
                layoutManager.startSmoothScroll(smoothScroller)
            })

        val layoutManager =
            LinearLayoutManager(fragmentContext, LinearLayoutManager.HORIZONTAL, false)
        binding.calendarRecyclerView.layoutManager = layoutManager
        binding.calendarRecyclerView.adapter = calendarAdapter
    }*/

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

    private fun monthYearFromDate(date: LocalDate): String {
        val formatter = DateTimeFormatter.ofPattern("MMMM yyyy")
        return date.format(formatter)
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

    private fun setAdapter(sessionList: ArrayList<TrainingSession>) {
        if (sessionList.isNotEmpty()) {
            binding.placeHolderTv.visibility = View.GONE
        } else {
            binding.placeHolderTv.visibility = View.VISIBLE
        }
        binding.itemRV.layoutManager = LinearLayoutManager(fragmentContext)
        homeAdapter = HomeAdapter(fragmentContext, sessionList)
        binding.itemRV.adapter = homeAdapter
    }

    private fun getTrainingSessions() {
        val traineeIds: Set<String> = UserSession.user.allowedServiceTrainees.keys

        Firebase.firestore.collection("TrainingSessions").addSnapshotListener { snapshot, error ->

            if (error != null) {
                Toast.makeText(fragmentContext, "$error", Toast.LENGTH_SHORT).show()
                return@addSnapshotListener
            }

            sessionList.clear()
            if (snapshot != null && !snapshot.isEmpty) {
                val sessions: List<TrainingSession> =
                    snapshot.toObjects(TrainingSession::class.java)

                val filtered = sessions.filter { session ->
                    val uid = session.userId
                    uid != null && traineeIds.contains(uid)
                }

                sessionList.addAll(filtered)
            }
            selectedDateData(System.currentTimeMillis())
        }
    }

    private fun setListener() {
        binding.scheduleTv.text =
            "Schedule on ${formatMillisToCustomDate(System.currentTimeMillis())}"
      /*  binding.prevIV.setOnClickListener {
            val date = LocalDate.of(currentYear, currentMonth, 1).minusMonths(1)
            currentMonth = date.monthValue
            currentYear = date.year
            setMonthView()
        }

        binding.nextIV.setOnClickListener {
            val date = LocalDate.of(currentYear, currentMonth, 1).plusMonths(1)
            currentMonth = date.monthValue
            currentYear = date.year
            setMonthView()
        }*/

        binding.prevIV.setOnClickListener {
            selectedDate = selectedDate.minusMonths(1)
            setMonthView()
        }

        binding.nextIV.setOnClickListener {
            selectedDate = selectedDate.plusMonths(1)
            setMonthView()
        }

        binding.notificationIV.setOnClickListener {
            startActivity(Intent(fragmentContext, NotificationActivity::class.java))
        }
    }

    private fun selectedDateData(selectedMillisSeconds: Long) {
        filteredSessionList.clear()
        sessionList.forEach {
            if (isSameDate(selectedMillisSeconds, it.date)) {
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

    /*   private fun setCalendar() {
           calendarAdapter = CalendarAdapter(getDaysForMonth(currentMonth, currentYear)){

           }
           binding.calendarRecyclerView.adapter = calendarAdapter
           binding.calendarRecyclerView.layoutManager = LinearLayoutManager(fragmentContext, LinearLayoutManager.HORIZONTAL, false)

           updateMonthText()
       }*/

    /* private fun updateCalendar() {
         calendarAdapter.updateList(getDaysForMonth(currentMonth, currentYear))
         updateMonthText()
     }*/

    private fun updateMonthText() {
        val monthYear = YearMonth.of(currentYear, currentMonth)
        val formatter = DateTimeFormatter.ofPattern("MMMM yyyy")
        binding.monthYearTV.text = formatter.format(monthYear.atDay(1))
    }


    /*    private fun getDaysForMonth(month: Int, year: Int): List<CalendarDate> {
            val days = mutableListOf<CalendarDate>()
            val yearMonth = YearMonth.of(year, month)
            val formatterDay = DateTimeFormatter.ofPattern("EEE")
            val formatterDate = DateTimeFormatter.ofPattern("dd")

            for (day in 1..yearMonth.lengthOfMonth()) {
                val date = LocalDate.of(year, month, day)
                days.add(
                    CalendarDate(
                        dayName = date.format(formatterDay),
                        dayNumber = date.format(formatterDate)
                    )
                )
            }

            return days
        }*/

    private fun formatMillisToCustomDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMMM", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    private lateinit var fragmentContext: Context
    override fun onAttach(context: Context) {
        super.onAttach(context)
        fragmentContext = context
    }
}