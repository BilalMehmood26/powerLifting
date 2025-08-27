package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.databinding.ItemDesignDescriptionBinding

class PlanDescriptionAdapter(
    val context: Context,
    private val list: ArrayList<String>
) : RecyclerView.Adapter<PlanDescriptionAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemDesignDescriptionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemDesignDescriptionBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.binding.apply {
            descriptionTv.text = item.toString()
        }
    }
}