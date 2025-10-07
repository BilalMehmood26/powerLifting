package com.buzzware.powerliftingacademy.adapters

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.activities.EditServiceActivity
import com.buzzware.powerliftingacademy.activities.ServiceDetailActivity
import com.buzzware.powerliftingacademy.databinding.ItemDesignCoursesLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignHomeLayoutBinding
import com.buzzware.powerliftingacademy.databinding.ItemDesignServicesLayoutBinding
import com.buzzware.powerliftingacademy.model.Service
import com.buzzware.powerliftingacademy.model.WorkoutPlan
import kotlin.collections.ArrayList

class ServicesAdapter(private val context: Context, private val list: ArrayList<Service>) :
    RecyclerView.Adapter<ServicesAdapter.ViewHolder>() {


    private var filteredList: List<Service> = list

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemDesignServicesLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item =  filteredList[position]

        holder.binding.apply {
            titleTv.text = item.title
            categoryTv.text = item.category
            subscriptionTv.text = "/${item.subscriptionPlan}"
            priceTv.text = "$${item.price}"
            descriptionRv.layoutManager = LinearLayoutManager(context)
            descriptionRv.adapter = PlanDescriptionAdapter(context, item.description!!)

            root.setOnClickListener {
                val intent = Intent(context,ServiceDetailActivity::class.java)
                intent.putExtra("service",item)
                context.startActivity(intent)
            }

            editIV.setOnClickListener {
                val intent = Intent(context,EditServiceActivity::class.java)
                intent.putExtra("serviceId",item.serviceID)
                context.startActivity(intent)
            }
        }
    }

    inner class ViewHolder(val binding : ItemDesignServicesLayoutBinding) : RecyclerView.ViewHolder(binding.root)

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
