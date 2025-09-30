package com.buzzware.powerliftingacademy.adapters

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.ConversationActivity
import com.buzzware.powerliftingacademy.databinding.ItemDesignChatLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignCoursesLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignHomeLayoutBinding
import com.buzzware.powerliftingacademy.model.ChatsModel
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlin.collections.ArrayList

class ChatAdapter(private val context: Context, private val list: List<ChatsModel>) :
    RecyclerView.Adapter<ChatAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemDesignChatLayoutBinding.inflate(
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

        holder.binding.apply {
            val item = list[position]

            holder.binding.apply {
                Firebase.firestore.collection("courses").document(item.chatID).get()
                    .addOnSuccessListener {
                        val courseThumbnail = it.getString("thumbnail")
                        if(courseThumbnail!!.isNotEmpty()){
                            Glide.with(context).load(courseThumbnail).into(profileIV)
                        }
                    }

                chatTitleTv.text = item.chatName
                val totalSize = item.participants.size
                totalMembersTv.text = "$totalSize ${context.getString(R.string.members_in_group)}"
            }
            root.setOnClickListener {
                val intent = Intent(context, ConversationActivity::class.java)
                intent.putExtra("chatId",item.chatID)
                intent.putExtra("title",item.chatName)
                context.startActivity(intent)
            }
        }
    }

    inner class ViewHolder(val binding: ItemDesignChatLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

}
