package com.buzzware.powerliftingacademy.adapters

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.activities.CourseDetailActivity
import com.buzzware.powerliftingacademy.databinding.ItemDesignCoursesLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignHomeLayoutBinding
import com.buzzware.powerliftingacademy.model.WorkoutPlan
import kotlin.collections.ArrayList

class CoursesAdapter(private val context: Context, private val list: ArrayList<WorkoutPlan>) :
    RecyclerView.Adapter<CoursesAdapter.ViewHolder>() {

    private var filteredList: List<WorkoutPlan> = list

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemDesignCoursesLayoutBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = filteredList[position]

        holder.binding.apply {
            titleTv.text = item.title
            priceTv.text = "$${item.price}"
            typeTv.text = item.category
            if (item.thumbnail!!.isNotEmpty()) {
                Glide.with(context).load(item.thumbnail).into(profileIV)
            }

            root.setOnClickListener {
                val intent = Intent(context, CourseDetailActivity::class.java)
                intent.putExtra("itemId", item.courseID)
                intent.putExtra("type", item.category)
                intent.putExtra("title", item.title)
                context.startActivity(intent)
                (context as Activity).overridePendingTransition(
                    androidx.appcompat.R.anim.abc_fade_in,
                    androidx.appcompat.R.anim.abc_fade_out
                )
            }
        }
    }

    inner class ViewHolder(val binding: ItemDesignCoursesLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun filter(query: String) {
        filteredList = if (query.isEmpty()) {
            list
        } else {
            list.filter {
                it.title!!.contains(query, ignoreCase = true) ||
                        it!!.title!!.contains(query, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }
}
