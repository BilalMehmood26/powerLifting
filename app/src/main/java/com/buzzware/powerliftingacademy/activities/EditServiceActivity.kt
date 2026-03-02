package com.buzzware.powerliftingacademy.activities

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.adapters.DescriptionAdapter
import com.buzzware.powerliftingacademy.adapters.ServicesAdapter
import com.buzzware.powerliftingacademy.databinding.ActivityEditServiceBinding
import com.buzzware.powerliftingacademy.databinding.FragmentServicesBinding
import com.buzzware.powerliftingacademy.model.Service
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.util.UUID

class EditServiceActivity : BaseActivity() {

    private val binding: ActivityEditServiceBinding by lazy {
        ActivityEditServiceBinding.inflate(layoutInflater)
    }

    private var categoryList: ArrayList<String> = arrayListOf()
    private var subscriptionPlanList: ArrayList<String> =
        arrayListOf(getString(R.string.monthly), getString(R.string.annually))
    private val descriptionList: ArrayList<String> = arrayListOf()
    private lateinit var descriptionAdapter: DescriptionAdapter
    private var category = ""
    private var subscriptionPlan = ""
    private var serviceID = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        categoryList = arrayListOf(
            getString(R.string.starter),
            getString(R.string.intermediate),
            getString(R.string.expert)
        )
        serviceID = intent.getStringExtra("serviceId") ?: ""
        setListener()

        binding.apply {
            getService(serviceID)

            addBtn.setOnClickListener {
                descriptionList.add("")
                Log.d("LOGER", "list: $descriptionList")
                descriptionAdapter.notifyItemInserted(descriptionList.lastIndex)
            }

            categoryTv.setItems(categoryList)
            subscriptionTv.setItems(subscriptionPlanList)

            categoryTv.setOnSpinnerItemSelectedListener<String> { oldIndex, oldItem, newIndex, newText ->
                category = categoryList[newIndex]
            }

            binding.subscriptionTv.setOnSpinnerItemSelectedListener<String> { oldIndex, oldItem, newIndex, newText ->
                subscriptionPlan = subscriptionPlanList[newIndex]
            }
            saveBtn.setOnClickListener {
                val title = titleTv.text.toString()
                val price = priceTv.text.toString()

                when {
                    title.isEmpty() -> titleTv.error = "require"
                    price.isEmpty() -> priceTv.error = "require"
                    descriptionList.isEmpty() -> Toast.makeText(
                        this@EditServiceActivity,
                        "Please add description",
                        Toast.LENGTH_SHORT
                    ).show()

                    category.isEmpty() -> Toast.makeText(
                        this@EditServiceActivity,
                        "Please select category",
                        Toast.LENGTH_SHORT
                    ).show()

                    subscriptionPlan.isEmpty() -> Toast.makeText(
                        this@EditServiceActivity,
                        "Please select category",
                        Toast.LENGTH_SHORT
                    ).show()

                    else -> {
                        uploadService(
                            title,
                            price,
                            category,
                            subscriptionPlan,
                            descriptionList
                        )
                    }

                }
            }

        }
    }

    private fun updateAdapter(descriptionList: ArrayList<String>) {
        binding.apply {
            descriptionRv.apply {
                descriptionAdapter =
                    DescriptionAdapter(this@EditServiceActivity, descriptionList) {
                        descriptionList.removeAt(it)
                        descriptionAdapter.notifyDataSetChanged()
                    }
                adapter = descriptionAdapter
                layoutManager = LinearLayoutManager(
                    this@EditServiceActivity,
                    LinearLayoutManager.VERTICAL, false
                )
            }
        }
    }

    private fun getService(serviceID: String) {
        binding.progressBar.visibility = View.VISIBLE
        Firebase.firestore.collection("services").document(serviceID).get().addOnSuccessListener {
            if (it.exists()) {
                val service = it.toObject(Service::class.java)

                service!!.description?.let { it1 -> descriptionList.addAll(it1) }
                subscriptionPlan = service.subscriptionPlan.toString()
                category = service.category.toString()
                binding.subscriptionTv.setText(subscriptionPlan)
                binding.categoryTv.setText(category)
                binding.priceTv.setText(service.price.toString())
                binding.titleTv.setText(service.title)

                updateAdapter(descriptionList)
                binding.progressBar.visibility = View.GONE
            } else {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "not exist", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun uploadService(
        title: String,
        price: String,
        category: String,
        subscriptionPlan: String,
        description: ArrayList<String>
    ) {
        binding.progressBar.visibility = View.VISIBLE

        val coursePlan = hashMapOf(
            "serviceID" to serviceID,
            "userId" to UserSession.user.userId,
            "title" to title,
            "price" to price,
            "description" to description,
            "category" to category,
            "subscriptionPlan" to subscriptionPlan
        )
        Firebase.firestore.collection("services").document(serviceID)
            .update(coursePlan as Map<String, Any>)
            .addOnSuccessListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@EditServiceActivity, "Service updated.", Toast.LENGTH_SHORT)
                    .show()
                finish()
            }.addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "${it.message}", Toast.LENGTH_SHORT)
                    .show()
            }
    }

    private fun setListener() {
        binding.backIV.setOnClickListener { onBackPressed() }
    }
}