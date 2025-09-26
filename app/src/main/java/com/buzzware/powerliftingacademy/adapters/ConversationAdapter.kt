package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.databinding.ItemDesignConversationLayoutBinding
import com.buzzware.powerliftingacademy.model.LastMessageModel
import com.buzzware.powerliftingacademy.model.User
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.collections.ArrayList

class ConversationAdapter(val context: Context, private val list: ArrayList<LastMessageModel>) :
    RecyclerView.Adapter<ConversationAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemDesignConversationLayoutBinding.inflate(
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

        val list = list[position]

        if (list.fromID == UserSession.user.userId) {

            holder.binding.myLayout.root.visibility = View.VISIBLE
            holder.binding.reciverLayout.root.visibility = View.GONE

            holder.binding.myLayout.contentTV.text = list.content
            holder.binding.myLayout.timeTV.text = formatTimestamp(list.timestamp!!)

            holder.binding.myLayout.contentTV.visibility = View.VISIBLE


        } else {

            holder.binding.myLayout.root.visibility = View.GONE
            holder.binding.reciverLayout.root.visibility = View.VISIBLE

            holder.binding.reciverLayout.contentTV.text = list.content
            holder.binding.reciverLayout.timeTV.text = formatTimestamp(list.timestamp!!)
            Firebase.firestore.collection("Users").document(list.fromID.toString()).get().addOnSuccessListener {
                if(it.exists()){
                    val user = it.toObject(User::class.java)
                    holder.binding.reciverLayout.nameTv.text = "${user!!.firstName} ${user.lastName}"
                    if(user.image!!.isNotEmpty()){
                        Glide.with(context).load(user.image).into(holder.binding.reciverLayout.roundedImageView)
                    }
                }
            }

            holder.binding.reciverLayout.root.visibility = View.VISIBLE


        }
    }

    inner class ViewHolder(val binding: ItemDesignConversationLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val date = Date(timestamp)
        return sdf.format(date)
    }
}
