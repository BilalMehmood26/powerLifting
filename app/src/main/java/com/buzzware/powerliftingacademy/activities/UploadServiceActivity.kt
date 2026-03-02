package com.buzzware.powerliftingacademy.activities

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.adapters.DescriptionAdapter
import com.buzzware.powerliftingacademy.adapters.ServiceWorkoutPlanAdapter
import com.buzzware.powerliftingacademy.databinding.ActivityUploadServiceBinding
import com.buzzware.powerliftingacademy.model.TrainingSession
import com.buzzware.powerliftingacademy.utils.UserSession
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.util.UUID

class UploadServiceActivity : BaseActivity() {

    private val binding: ActivityUploadServiceBinding by lazy {
        ActivityUploadServiceBinding.inflate(layoutInflater)
    }

    private var categoryList: ArrayList<String> = arrayListOf()
    private var subscriptionPlanList: ArrayList<String> = arrayListOf()
    private val descriptionList: ArrayList<String> = arrayListOf()
    private lateinit var descriptionAdapter: DescriptionAdapter
    private var category = ""
    private var subscriptionPlan = ""
    private var outerList: HashMap<String, Any> = hashMapOf()

    private val workoutLengthList = ArrayList<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setListener()

        subscriptionPlanList  = arrayListOf(
        getString(R.string.monthly),
        getString(R.string.annually)
        )
        categoryList  = arrayListOf(
            getString(R.string.starter),
            getString(R.string.intermediate),
            getString(R.string.expert)
        )
        descriptionList.add("")
        binding.apply {
            descriptionRv.apply {
                descriptionAdapter =
                    DescriptionAdapter(this@UploadServiceActivity, descriptionList) {
                        descriptionList.removeAt(it)
                        descriptionAdapter.notifyDataSetChanged()
                    }
                adapter = descriptionAdapter
                layoutManager = LinearLayoutManager(
                    this@UploadServiceActivity,
                    LinearLayoutManager.VERTICAL, false
                )
            }

            addBtn.setOnClickListener {
                descriptionList.add("")
                Log.d("LOGER", "list: $descriptionList")
                descriptionAdapter.notifyItemInserted(descriptionList.lastIndex)
            }

            categoryTv.setItems(categoryList)
            subscriptionTv.setItems(subscriptionPlanList)

            subscriptionTv.setOnSpinnerItemSelectedListener<String> { oldIndex, oldItem, newIndex, newText ->
                subscriptionPlan = subscriptionPlanList[newIndex]
            }

            categoryTv.setOnSpinnerItemSelectedListener<String> { oldIndex, oldItem, newIndex, newText ->
                category = categoryList[newIndex]
            }

            saveBtn.setOnClickListener {

                val title = titleTv.text.toString()
                val price = priceTv.text.toString()

                when {
                    title.isEmpty() -> titleTv.error = "require"
                    price.isEmpty() -> priceTv.error = "require"

                    descriptionList.isEmpty() -> Toast.makeText(
                        this@UploadServiceActivity,
                        "Please add description",
                        Toast.LENGTH_SHORT
                    ).show()

                    category.isEmpty() -> Toast.makeText(
                        this@UploadServiceActivity,
                        "Please select category",
                        Toast.LENGTH_SHORT
                    ).show()

                    subscriptionPlan.isEmpty() -> Toast.makeText(
                        this@UploadServiceActivity,
                        "Please select category",
                        Toast.LENGTH_SHORT
                    ).show()

                    else -> {
                        uploadService(
                            title,
                            price,
                            category,
                            subscriptionPlan,
                            descriptionList,
                            outerList
                        )
                    }

                }
            }

        }

    }

    private fun showAlert(message: String?) {
        val builder: AlertDialog.Builder = AlertDialog.Builder(this)
            .setTitle("Alert")
            .setMessage(message)
            .setPositiveButton("Ok") { dialog, _ -> dialog.dismiss() }

        builder.show()
    }

    private fun uploadService(
        title: String,
        price: String,
        category: String,
        subscriptionPlan: String,
        description: ArrayList<String>,
        outerList: HashMap<String, Any>
    ) {
        binding.progressBar.visibility = View.VISIBLE
        val serviceID = UUID.randomUUID().toString()

        val coursePlan = hashMapOf(
            "serviceID" to serviceID,
            "userId" to UserSession.user.userId,
            "title" to title,
            "price" to price,
            "description" to description,
            "category" to category,
            "subscriptionPlan" to subscriptionPlan,
            "ExercisePlan" to outerList
        )
        Firebase.firestore.collection("services").document(serviceID).set(coursePlan)
            .addOnSuccessListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@UploadServiceActivity, "Service created.", Toast.LENGTH_SHORT)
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

        binding.apply {

            lengthEt.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    workoutLengthList.clear()
                    val text = s.toString()
                    if (text.isNotEmpty()) {
                        try {
                            val number = text.toInt()
                            if (number in 1..7) {
                                repeat(number) {
                                    workoutLengthList.add(number)
                                }
                            }
                        } catch (e: NumberFormatException) {
                            e.printStackTrace()
                        }
                    }
                    updateAdapter(workoutLengthList)
                }
            })
        }
    }

    private fun updateAdapter(workoutLengthList: ArrayList<Int>) {
        binding.apply {
            serviceWorkoutPlanRv.layoutManager = LinearLayoutManager(this@UploadServiceActivity)
            serviceWorkoutPlanRv.adapter =
                ServiceWorkoutPlanAdapter(this@UploadServiceActivity, workoutLengthList) {
                    Log.d("Logger", "updateAdapter: $it")
                    outerList.putAll(it)
                    Log.d("Logger", "updateAdapter: outerList $outerList")
                }
        }
    }
}