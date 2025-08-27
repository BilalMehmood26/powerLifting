package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.databinding.ItemDesignConversationLayoutBinding
import kotlin.collections.ArrayList

class ConversationAdapter(val context: Context, private val list: ArrayList<String>) :
    RecyclerView.Adapter<ConversationAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemDesignConversationLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
       return 3
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        if (position == 1){
            holder.binding.myLayout.root.visibility = View.VISIBLE
            holder.binding.reciverLayout.root.visibility = View.GONE
        }else{
            holder.binding.myLayout.root.visibility = View.GONE
            holder.binding.reciverLayout.root.visibility = View.VISIBLE
        }
    }

    inner class ViewHolder(val binding : ItemDesignConversationLayoutBinding) : RecyclerView.ViewHolder(binding.root)

}
