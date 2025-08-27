package com.buzzware.powerliftingacademy.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.ItemDesignServicesLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemHorizentalCalendarCellBinding

class HorizontalCalendarAdapter(private var items: List<CalendarDate>) :
    RecyclerView.Adapter<HorizontalCalendarAdapter.ViewHolder>() {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HorizontalCalendarAdapter.ViewHolder {
        return ViewHolder(ItemHorizentalCalendarCellBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    inner class ViewHolder(val binding : ItemHorizentalCalendarCellBinding) : RecyclerView.ViewHolder(binding.root)

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.dayText.text = item.dayName
        holder.binding.dateText.text = item.dayNumber

        if (position == selectedPosition) {
            holder.binding.dateText.setBackgroundResource(R.drawable.rounded_tab_selector)
        }else{
            holder.binding.dateText.setBackgroundResource(0)
        }

        holder.itemView.setOnClickListener {
            if (item.dayNumber != ""){
                val previousPosition = selectedPosition
                selectedPosition = position

                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)
            }
        }
    }

    fun updateList(newItems: List<CalendarDate>) {
        items = newItems
        notifyDataSetChanged()
    }
}

data class CalendarDate(
    val dayName: String,
    val dayNumber: String
)
