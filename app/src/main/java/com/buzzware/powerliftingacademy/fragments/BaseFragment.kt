package com.buzzware.powerliftingacademy.fragments

import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

open class BaseFragment: Fragment() {

    lateinit var mAuth: FirebaseAuth
    lateinit var db: FirebaseFirestore
    lateinit var mDialog: ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        FirebaseApp.initializeApp(requireContext())
        mDialog = ProgressDialog(requireActivity())
        mDialog.setMessage("Please wait...")
        mDialog.setCancelable(false)

        db = FirebaseFirestore.getInstance()
        mAuth = FirebaseAuth.getInstance()
    }


    fun showAlert(message: String?, onSuccess: () -> Unit) {
        val builder: AlertDialog.Builder = AlertDialog.Builder(requireActivity())
            .setTitle("Alert")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Ok") { dialog, _ ->
                onSuccess.invoke()
                dialog.dismiss()
            }

        builder.show()
    }

    fun showAlert(message: String?) {
        val builder: AlertDialog.Builder = AlertDialog.Builder(requireActivity())
            .setTitle("Alert")
            .setMessage(message)
            .setPositiveButton("Ok") { dialog, _ ->
                dialog.dismiss()
            }

        builder.show()
    }

    fun showToast(msg: String) {
        Toast.makeText(requireActivity(), msg, Toast.LENGTH_SHORT).show()
    }
}
