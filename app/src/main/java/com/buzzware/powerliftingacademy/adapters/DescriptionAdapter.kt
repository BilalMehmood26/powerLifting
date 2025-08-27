package com.buzzware.powerliftingacademy.adapters

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.buzzware.powerliftingacademy.databinding.ItemDescriptionBinding

class DescriptionAdapter(
    val context: Context,
    private val list: ArrayList<String>,
    private val closeClick: (Int) -> Unit
) : RecyclerView.Adapter<DescriptionAdapter.ViewHolder>(){

    inner class ViewHolder(val binding: ItemDescriptionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemDescriptionBinding.inflate(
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
        var item = list[position]

        holder.binding.apply {
            Log.d("Logger", "onBindViewHolder: ${item}")

            deleteBtn.setOnClickListener {
                closeClick.invoke(position)
            }
            holder.binding.descriptionEt.setText(list[position])
            descriptionEt.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    list[position] = s.toString()
                }

                override fun afterTextChanged(s: Editable?) {

                }
            })
        }
    }

}