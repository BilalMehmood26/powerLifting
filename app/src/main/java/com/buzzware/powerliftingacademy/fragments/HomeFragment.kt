package com.buzzware.powerliftingacademy.fragments

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.NotificationActivity
import com.buzzware.powerliftingacademy.adapters.CalendarAdapter
import com.buzzware.powerliftingacademy.adapters.HomeAdapter
import com.buzzware.powerliftingacademy.databinding.FragmentHomeBinding
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
class HomeFragment : Fragment() {

    private val binding : FragmentHomeBinding by lazy {
        FragmentHomeBinding.inflate(layoutInflater)
    }

    private lateinit var selectedDate: LocalDate

    private var listener: OnFragmentItemClickListener? = null
    interface OnFragmentItemClickListener {
        fun onFragmentProfileClicked(message: String)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View {

        setCalendar()
        setListener()
        setAdapter()

        return binding.root
    }

    private fun setAdapter() {
        binding.itemRV.layoutManager = LinearLayoutManager(fragmentContext)
        binding.itemRV.adapter = HomeAdapter(fragmentContext, arrayListOf())
    }

    private fun setListener() {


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

        val calendarAdapter = CalendarAdapter(fragmentContext, daysInMonth,selectedDate)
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
}