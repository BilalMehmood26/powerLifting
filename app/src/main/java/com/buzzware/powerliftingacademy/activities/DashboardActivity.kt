package com.buzzware.powerliftingacademy.activities

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import com.buzzware.powerliftingacademy.R
import com.buzzware.powerliftingacademy.adapters.ServicesAdapter
import com.buzzware.powerliftingacademy.databinding.ActivityDashboardBinding
import com.buzzware.powerliftingacademy.fragments.ChatFragment
import com.buzzware.powerliftingacademy.fragments.CoursesFragment
import com.buzzware.powerliftingacademy.fragments.HomeFragment
import com.buzzware.powerliftingacademy.fragments.ProfileFragment
import com.buzzware.powerliftingacademy.fragments.ScheduleFragment
import com.buzzware.powerliftingacademy.fragments.ServicesFragment
import com.buzzware.powerliftingacademy.utils.FragmentListener

class DashboardActivity : BaseActivity(), HomeFragment.OnFragmentItemClickListener,
    FragmentListener {

    private val binding: ActivityDashboardBinding by lazy {
        ActivityDashboardBinding.inflate(layoutInflater)
    }

    @SuppressLint("NewApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        homeLayout()
        setListener()

        supportFragmentManager.addOnBackStackChangedListener {
            val currentFragment = supportFragmentManager.findFragmentById(binding.container.id)

            if (currentFragment is ServicesFragment || currentFragment is CoursesFragment) {
                binding.bottomNavigation.visibility = View.GONE
            } else {
                binding.bottomNavigation.visibility = View.VISIBLE
            }
        }

    }

    @SuppressLint("NewApi")
    private fun setListener() {

        binding.homeLL.setOnClickListener { homeLayout() }

        binding.programLL.setOnClickListener { programLayout() }

        binding.chatLL.setOnClickListener { chatLayout() }

        binding.profileLL.setOnClickListener { profileLayout() }


    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun homeLayout() {
        binding.homeBar.visibility = View.VISIBLE
        binding.serviceBar.visibility = View.INVISIBLE
        binding.siteBar.visibility = View.INVISIBLE
        binding.addBar.visibility = View.INVISIBLE
        binding.chatBar.visibility = View.INVISIBLE
        binding.profileBar.visibility = View.INVISIBLE

        binding.homeIV.setImageResource(R.drawable.bottom_home_selected)
        binding.courseIV.setImageResource(R.drawable.bottom_courses_null)
        binding.serviceIV.setImageResource(R.drawable.bottom_services_null)
        binding.programIV.setImageResource(R.drawable.bottom_program_null)
        binding.chatIV.setImageResource(R.drawable.bottom_chat_null)
        binding.profileIV.setImageResource(R.drawable.bottom_profile_null)

        loadFragment(HomeFragment())

    }

    private fun courseLayout() {
        binding.homeBar.visibility = View.INVISIBLE
        binding.serviceBar.visibility = View.VISIBLE
        binding.siteBar.visibility = View.INVISIBLE
        binding.addBar.visibility = View.INVISIBLE
        binding.chatBar.visibility = View.INVISIBLE
        binding.profileBar.visibility = View.INVISIBLE

        binding.homeIV.setImageResource(R.drawable.bottom_home_null)
        binding.courseIV.setImageResource(R.drawable.bottom_courses_selected)
        binding.serviceIV.setImageResource(R.drawable.bottom_services_null)
        binding.programIV.setImageResource(R.drawable.bottom_program_null)
        binding.chatIV.setImageResource(R.drawable.bottom_chat_null)
        binding.profileIV.setImageResource(R.drawable.bottom_profile_null)

        loadFragment(CoursesFragment())

    }

    private fun serviceLayout() {
        binding.homeBar.visibility = View.INVISIBLE
        binding.serviceBar.visibility = View.INVISIBLE
        binding.siteBar.visibility = View.VISIBLE
        binding.addBar.visibility = View.INVISIBLE
        binding.chatBar.visibility = View.INVISIBLE
        binding.profileBar.visibility = View.INVISIBLE

        binding.homeIV.setImageResource(R.drawable.bottom_home_null)
        binding.courseIV.setImageResource(R.drawable.bottom_courses_null)
        binding.serviceIV.setImageResource(R.drawable.bottom_service_selected)
        binding.programIV.setImageResource(R.drawable.bottom_program_null)
        binding.chatIV.setImageResource(R.drawable.bottom_chat_null)
        binding.profileIV.setImageResource(R.drawable.bottom_profile_null)

        loadFragment(ServicesFragment())

    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun programLayout() {
        binding.homeBar.visibility = View.INVISIBLE
        binding.serviceBar.visibility = View.INVISIBLE
        binding.siteBar.visibility = View.INVISIBLE
        binding.addBar.visibility = View.VISIBLE
        binding.chatBar.visibility = View.INVISIBLE
        binding.profileBar.visibility = View.INVISIBLE

        binding.homeIV.setImageResource(R.drawable.bottom_home_null)
        binding.courseIV.setImageResource(R.drawable.bottom_courses_null)
        binding.serviceIV.setImageResource(R.drawable.bottom_services_null)
        binding.programIV.setImageResource(R.drawable.bottom_program_selected)
        binding.chatIV.setImageResource(R.drawable.bottom_chat_null)
        binding.profileIV.setImageResource(R.drawable.bottom_profile_null)

        loadFragment(ScheduleFragment())

    }

    private fun chatLayout() {
        binding.homeBar.visibility = View.INVISIBLE
        binding.serviceBar.visibility = View.INVISIBLE
        binding.siteBar.visibility = View.INVISIBLE
        binding.addBar.visibility = View.INVISIBLE
        binding.chatBar.visibility = View.VISIBLE
        binding.profileBar.visibility = View.INVISIBLE

        binding.homeIV.setImageResource(R.drawable.bottom_home_null)
        binding.courseIV.setImageResource(R.drawable.bottom_courses_null)
        binding.serviceIV.setImageResource(R.drawable.bottom_services_null)
        binding.programIV.setImageResource(R.drawable.bottom_program_null)
        binding.chatIV.setImageResource(R.drawable.bottom_chat_selected)
        binding.profileIV.setImageResource(R.drawable.bottom_profile_null)

        loadFragment(ChatFragment())

    }

    private fun profileLayout() {
        binding.homeBar.visibility = View.INVISIBLE
        binding.serviceBar.visibility = View.INVISIBLE
        binding.siteBar.visibility = View.INVISIBLE
        binding.addBar.visibility = View.INVISIBLE
        binding.chatBar.visibility = View.INVISIBLE
        binding.profileBar.visibility = View.VISIBLE

        binding.homeIV.setImageResource(R.drawable.bottom_home_null)
        binding.courseIV.setImageResource(R.drawable.bottom_courses_null)
        binding.serviceIV.setImageResource(R.drawable.bottom_services_null)
        binding.programIV.setImageResource(R.drawable.bottom_program_null)
        binding.chatIV.setImageResource(R.drawable.bottom_chat_null)
        binding.profileIV.setImageResource(R.drawable.bottom_profile_selected)

        loadFragment(ProfileFragment())

    }


    private fun loadFragment(fragment: Fragment) {
        val transaction: FragmentTransaction = supportFragmentManager.beginTransaction()
        transaction.replace(binding.container.id, fragment)
        transaction.addToBackStack(null)
        transaction.commit()
    }

    override fun onFragmentProfileClicked(message: String) {
        profileLayout()
    }

    override fun loadFragment(value: String) {
        when (value) {
            "services" -> loadFragment(ServicesFragment())
            "courses" -> loadFragment(CoursesFragment())
        }
    }

}