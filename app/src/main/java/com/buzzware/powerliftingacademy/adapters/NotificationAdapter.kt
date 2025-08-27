package com.buzzware.powerliftingacademy.adapters

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.activities.ConversationActivity
import com.buzzware.powerliftingacademy.databinding.ItemDesignChatLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignCoursesLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignHomeLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignNotificationLayoutBinding
import kotlin.collections.ArrayList

class NotificationAdapter(private val context: Context, private val list: ArrayList<String>) :
    RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemDesignNotificationLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return 4
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.binding.apply {

            root.setOnClickListener {
                context.startActivity(Intent(context, ConversationActivity::class.java))
            }
        }
    }

    inner class ViewHolder(val binding : ItemDesignNotificationLayoutBinding) : RecyclerView.ViewHolder(binding.root)

}
