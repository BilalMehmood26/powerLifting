package com.buzzware.powerliftingacademy.adapters

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.CalendarCellBinding
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Calendar
import kotlin.collections.ArrayList

@RequiresApi(Build.VERSION_CODES.O)
class CalendarAdapter(
    private val context: Context,
    private val daysOfMonth: ArrayList<String>,
    private val selectedDate: LocalDate,
    private val textCheck: String = "white",
    private val selectedDateMilliseconds:(Long) ->Unit
) : RecyclerView.Adapter<CalendarAdapter.ViewHolder>() {

    private var selectedPosition = -1

    init {
        val dayOfMonth = selectedDate.dayOfMonth.toString()
        selectedPosition = daysOfMonth.indexOf(dayOfMonth)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            CalendarCellBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val dayText = daysOfMonth[position]
        holder.binding.cellDayText.text = dayText

        holder.binding.cellDayText.setTextColor(
            if (textCheck == "black") {
                ContextCompat.getColor(context, R.color.white)
            } else {
                ContextCompat.getColor(context, R.color.black)
            }
        )

        if (dayText != "") {

            val selectedYear = selectedDate.year
            val selectedMonth = selectedDate.monthValue

            if (position == selectedPosition) {
                holder.binding.cellDayText.setBackgroundResource(R.drawable.rounded_tab_selector)
                holder.binding.cellDayText.setTextColor(
                    ContextCompat.getColor(
                        holder.itemView.context,
                        R.color.white
                    )
                )
            } else {
                holder.binding.cellDayText.setBackgroundResource(0)
                holder.binding.cellDayText.setTextColor(
                    if (textCheck == "black") {
                        ContextCompat.getColor(context, R.color.white)
                    } else {
                        ContextCompat.getColor(context, R.color.black)
                    }
                )
            }

            holder.itemView.setOnClickListener {
                if (dayText != "") {
                    val previousPosition = selectedPosition
                    selectedPosition = position
                    selectedDateMilliseconds.invoke(getSelectedDateInMillis()!!)
                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return daysOfMonth.size
    }

    inner class ViewHolder(val binding: CalendarCellBinding) : RecyclerView.ViewHolder(binding.root)

    @RequiresApi(Build.VERSION_CODES.O)
    private fun getSelectedDateInMillis(): Long? {
        if (selectedPosition == -1 || daysOfMonth[selectedPosition].isEmpty()) {
            return null
        }

        val day = daysOfMonth[selectedPosition].toIntOrNull() ?: return null

        val selectedLocalDate = LocalDate.of(
            selectedDate.year,
            selectedDate.monthValue,
            day
        )

        return selectedLocalDate
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

}
