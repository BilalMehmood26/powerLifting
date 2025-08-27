package com.buzzware.powerliftingacademy.fragments

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.NotificationActivity
import com.buzzware.powerliftingacademy.adapters.CalendarDate
import com.buzzware.powerliftingacademy.adapters.HomeAdapter
import com.buzzware.powerliftingacademy.adapters.HorizontalCalendarAdapter
import com.buzzware.powerliftingacademy.databinding.FragmentScheduleBinding
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
class ScheduleFragment : Fragment() {

    private val binding : FragmentScheduleBinding by lazy {
        FragmentScheduleBinding.inflate(layoutInflater)
    }

    private lateinit var calendarAdapter: HorizontalCalendarAdapter

    private var currentMonth = LocalDate.now().monthValue
    private var currentYear = LocalDate.now().year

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
            val date = LocalDate.of(currentYear, currentMonth, 1).minusMonths(1)
            currentMonth = date.monthValue
            currentYear = date.year
            updateCalendar()
        }

        binding.nextIV.setOnClickListener {
            val date = LocalDate.of(currentYear, currentMonth, 1).plusMonths(1)
            currentMonth = date.monthValue
            currentYear = date.year
            updateCalendar()
        }

        binding.notificationIV.setOnClickListener {
            startActivity(Intent(fragmentContext, NotificationActivity::class.java))
        }
    }

    private fun setCalendar() {
        calendarAdapter = HorizontalCalendarAdapter(getDaysForMonth(currentMonth, currentYear))
        binding.calendarRecyclerView.adapter = calendarAdapter
        binding.calendarRecyclerView.layoutManager = LinearLayoutManager(fragmentContext, LinearLayoutManager.HORIZONTAL, false)

        updateMonthText()
    }

    private fun updateCalendar() {
        calendarAdapter.updateList(getDaysForMonth(currentMonth, currentYear))
        updateMonthText()
    }

    private fun updateMonthText() {
        val monthYear = YearMonth.of(currentYear, currentMonth)
        val formatter = DateTimeFormatter.ofPattern("MMMM yyyy")
        binding.monthYearTV.text = formatter.format(monthYear.atDay(1))
    }

    private fun getDaysForMonth(month: Int, year: Int): List<CalendarDate> {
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
    }

    private lateinit var fragmentContext : Context
    override fun onAttach(context: Context) {
        super.onAttach(context)
        fragmentContext = context
    }
}