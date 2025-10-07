package com.buzzware.powerliftingacademy.adapters

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.CourseDetailActivity
import com.buzzware.powerliftingacademy.databinding.ItemDesignCourseContentLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignCoursesLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignHomeLayoutBinding
import com.buzzware.powerliftingacademy.model.WorkoutPlan
import kotlin.collections.ArrayList

class CoursesContentAdapter(
    private val context: Context,
    private val list: ArrayList<WorkoutPlan.SubWorkOutPlan>,
    private val itemCallback: (WorkoutPlan.SubWorkOutPlan) -> Unit,
    private val detailsCallback: (WorkoutPlan.SubWorkOutPlan) -> Unit,
) :
    RecyclerView.Adapter<CoursesContentAdapter.ViewHolder>() {
    private var selectedPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemDesignCourseContentLayoutBinding.inflate(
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

            titleTv.text = item.title

            if (item.videoUri!!.toString().isNotEmpty()) {
                Glide.with(context).load(item.videoUri).into(thumbnailIv)
            }

            if (position == selectedPosition) {
                holder.binding.pauseLayout.visibility = View.VISIBLE
                holder.binding.playingLayout.visibility = View.GONE
                holder.binding.durationTV.visibility = View.GONE
                itemCallback.invoke(item)
            } else {
                holder.binding.pauseLayout.visibility = View.GONE
                holder.binding.durationTV.visibility = View.VISIBLE
                holder.binding.playingLayout.visibility = View.VISIBLE
            }

            holder.binding.thumbnailIv.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = holder.absoluteAdapterPosition

                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)
            }

            holder.binding.root.setOnClickListener {
                detailsCallback.invoke(item)
            }
        }
    }

    inner class ViewHolder(val binding: ItemDesignCourseContentLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

}
