package com.buzzware.powerliftingacademy.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.databinding.ActivityAccountBinding
import com.buzzware.powerliftingacademy.databinding.ActivityLanguageBinding
import com.buzzware.powerliftingacademy.utils.LocaleHelper
import com.buzzware.powerliftingacademy.utils.UserSession

class LanguageActivity : BaseActivity() {

    private val binding: ActivityLanguageBinding by lazy {
        ActivityLanguageBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setViews()
        binding.apply {
            icelandic.setOnClickListener {

                val blue = ContextCompat.getColor(this@LanguageActivity, R.color.blue)
                val blueCircle = ContextCompat.getDrawable(this@LanguageActivity, R.drawable.blue_circle)
                binding.icelandic.setTextColor(blue)
                binding.icelandic.setCompoundDrawablesWithIntrinsicBounds(null, null, blueCircle, null)
                binding.icelandic.compoundDrawablePadding = 8
                val gray = ContextCompat.getColor(this@LanguageActivity, R.color.grey)
                binding.english.setTextColor(gray)
                binding.english.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null)

                LocaleHelper.setLocale(this@LanguageActivity, "is")
                recreate()
                val intent = Intent(this@LanguageActivity,DashboardActivity::class.java)
                finishAffinity()
                startActivity(intent)
            }

            english.setOnClickListener {

                val blue = ContextCompat.getColor(this@LanguageActivity, R.color.blue)
                val blueCircle = ContextCompat.getDrawable(this@LanguageActivity, R.drawable.blue_circle)
                binding.english.setTextColor(blue)
                binding.english.setCompoundDrawablesWithIntrinsicBounds(null, null, blueCircle, null)
                binding.english.compoundDrawablePadding = 8
                val gray = ContextCompat.getColor(this@LanguageActivity, R.color.grey)
                binding.icelandic.setTextColor(gray)
                binding.icelandic.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null)

                LocaleHelper.setLocale(this@LanguageActivity, "en")
                recreate()
                val intent = Intent(this@LanguageActivity,DashboardActivity::class.java)
                finishAffinity()
                startActivity(intent)
            }
        }
    }

    private fun setViews() {
        if (UserSession.userLanguage == "en") {

            val blue = ContextCompat.getColor(this@LanguageActivity, R.color.blue)
            val blueCircle = ContextCompat.getDrawable(this@LanguageActivity, R.drawable.blue_circle)

            binding.english.setTextColor(blue)
            binding.english.setCompoundDrawablesWithIntrinsicBounds(null, null, blueCircle, null)
            binding.english.compoundDrawablePadding = 8

            val gray = ContextCompat.getColor(this@LanguageActivity, R.color.grey)
            binding.icelandic.setTextColor(gray)
            binding.icelandic.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null)
        } else if (UserSession.userLanguage == "is") {

            val blue = ContextCompat.getColor(this@LanguageActivity, R.color.blue)
            val blueCircle = ContextCompat.getDrawable(this@LanguageActivity, R.drawable.blue_circle)


            binding.icelandic.setTextColor(blue)
            binding.icelandic.setCompoundDrawablesWithIntrinsicBounds(null, null, blueCircle, null)
            binding.icelandic.compoundDrawablePadding = 8
            val gray = ContextCompat.getColor(this@LanguageActivity, R.color.grey)
            binding.english.setTextColor(gray)
            binding.english.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null)

        }
    }

}