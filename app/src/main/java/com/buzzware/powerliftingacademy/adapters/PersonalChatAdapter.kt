package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.activities.PersonalChatActivity
import com.buzzware.powerliftingacademy.databinding.ItemDesignChatLayoutBinding
import com.buzzware.powerliftingacademy.model.ChatsModel
import com.buzzware.powerliftingacademy.model.User
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class PersonalChatAdapter(private val context: Context, private val list: List<ChatsModel>) :
    RecyclerView.Adapter<PersonalChatAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemDesignChatLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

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
                Firebase.firestore.collection("Users").document(UserSession.user.userId.toString()).get()
                    .addOnSuccessListener {
                        val user = it.toObject(User::class.java)
                        chatTitleTv.text = "${user!!.firstName} ${user!!.lastName}"
                        if(user.image!!.isNotEmpty()){
                            Glide.with(context).load(user.image).into(profileIV)
                        }
                    }

                totalMembersTv.text = item.lastMessage!!.content
            }
            root.setOnClickListener {
                item.participants.keys.forEach{
                    if(UserSession.user.userId != it){
                        val intent = Intent(context, PersonalChatActivity::class.java)
                        intent.putExtra("chatId",item.chatID)
                        intent.putExtra("senderID",it)
                        context.startActivity(intent)
                    }
                }
            }
        }
    }
}