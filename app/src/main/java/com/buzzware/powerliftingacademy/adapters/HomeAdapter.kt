package com.buzzware.powerliftingacademy.adapters

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.activities.DetailActivity
import com.buzzware.powerliftingacademy.databinding.ItemDesignHomeLayoutBinding
import kotlin.collections.ArrayList

class HomeAdapter(private val context: Context, private val list: ArrayList<String>) :
    RecyclerView.Adapter<HomeAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemDesignHomeLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return 3
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.binding.apply {

            root.setOnClickListener {
                context.startActivity(Intent(context, DetailActivity::class.java))
            }
        }

    }

    inner class ViewHolder(val binding : ItemDesignHomeLayoutBinding) : RecyclerView.ViewHolder(binding.root)

}
