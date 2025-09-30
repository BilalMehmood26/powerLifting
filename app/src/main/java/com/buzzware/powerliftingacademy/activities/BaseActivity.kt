package com.buzzware.powerliftingacademy.activities

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.buzzware.powerliftingacademy.utils.LocaleHelper

open class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.loadLocale(newBase))
    }
}