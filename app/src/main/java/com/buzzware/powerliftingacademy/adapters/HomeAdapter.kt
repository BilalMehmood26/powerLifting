package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.activities.DashboardActivity
import com.buzzware.powerliftingacademy.activities.DetailActivity
import com.buzzware.powerliftingacademy.databinding.ItemDesignHomeLayoutBinding
import com.buzzware.powerliftingacademy.model.TrainingSession
import com.buzzware.powerliftingacademy.model.User
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.collections.ArrayList

class HomeAdapter(private val context: Context, private val list: ArrayList<TrainingSession>) :
    RecyclerView.Adapter<HomeAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemDesignHomeLayoutBinding.inflate(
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

            Firebase.firestore.collection("Users").document(item.userId.toString())
                .get().addOnSuccessListener { task ->
                    if (task.exists()) {
                        val user = task.toObject(User::class.java)
                        if (user!!.image!!.isNotEmpty()) {
                            Glide.with(context).load(user.image).into(profileIV)
                        }
                        nameTv.text = "${user.firstName} ${user.lastName}"
                        dateTv.text = "Starting Date ${formatMillisToCustomDate(item.date)}"
                    }
                }

            root.setOnClickListener {
                val intent = Intent(context, DetailActivity::class.java)
                intent.putExtra("trainingSession",item)
                Log.d("Logger", "onBindViewHolder: $item")
                context.startActivity(intent)
            }
        }

    }

    inner class ViewHolder(val binding: ItemDesignHomeLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

    private fun formatMillisToCustomDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
        return sdf.format(Date(millis))
    }

}
