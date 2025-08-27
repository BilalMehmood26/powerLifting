package com.buzzware.powerliftingacademy.adapters

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.databinding.ItemDesignCoursesLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignHomeLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignServicesLayoutBinding
import com.buzzware.powerliftingacademy.model.Service
import kotlin.collections.ArrayList

class ServicesAdapter(private val context: Context, private val list: ArrayList<Service>) :
    RecyclerView.Adapter<ServicesAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemDesignServicesLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item =  list[position]

        holder.binding.apply {
            titleTv.text = item.title
            categoryTv.text = item.category
            subscriptionTv.text = "/${item.subscriptionPlan}"
            priceTv.text = "$${item.price}"
            descriptionRv.layoutManager = LinearLayoutManager(context)
            descriptionRv.adapter = PlanDescriptionAdapter(context, item.description!!)
        }
    }

    inner class ViewHolder(val binding : ItemDesignServicesLayoutBinding) : RecyclerView.ViewHolder(binding.root)

}
