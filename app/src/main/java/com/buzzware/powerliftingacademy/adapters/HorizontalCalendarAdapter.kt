package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.ItemDesignServicesLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemHorizentalCalendarCellBinding
import java.time.LocalDate
import java.time.ZoneId

@RequiresApi(Build.VERSION_CODES.O)
class HorizontalCalendarAdapter(
    private val context: Context,
    private val daysOfMonth: List<String>,
    private val selectedDate: LocalDate,
    private val textCheck: String = "white",
    private val selectedDateMilliseconds: (Long) -> Unit,
    private val currentPosition: (Int) -> Unit
) : RecyclerView.Adapter<HorizontalCalendarAdapter.ViewHolder>() {

    private var selectedPosition = -1

    init {
        val dayOfMonth = selectedDate.dayOfMonth.toString()
        selectedPosition = daysOfMonth.indexOf(dayOfMonth)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HorizontalCalendarAdapter.ViewHolder {
        return ViewHolder(
            ItemHorizentalCalendarCellBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    inner class ViewHolder(val binding: ItemHorizentalCalendarCellBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun getItemCount(): Int = daysOfMonth.size

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dayText = daysOfMonth[position]
        holder.binding.dayText.visibility = View.GONE
        holder.binding.dateText.text = dayText

        currentPosition.invoke(position)
        holder.binding.dateText.setTextColor(
            if (textCheck == "black") {
                ContextCompat.getColor(context, R.color.white)
            } else {
                ContextCompat.getColor(context, R.color.white)
            }
        )

        if (dayText != "") {

            val selectedYear = selectedDate.year
            val selectedMonth = selectedDate.monthValue

            if (position == selectedPosition) {
                holder.binding.dateText.setBackgroundResource(R.drawable.rounded_tab_selector)
                holder.binding.dateText.setTextColor(
                    ContextCompat.getColor(
                        holder.itemView.context,
                        R.color.white
                    )
                )
            } else {
                holder.binding.dateText.setBackgroundResource(0)
                holder.binding.dateText.setTextColor(
                    if (textCheck == "black") {
                        ContextCompat.getColor(context, R.color.white)
                    } else {
                        ContextCompat.getColor(context, R.color.white)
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

    data class CalendarDate(
        val dayName: String,
        val dayNumber: String
    )

}
