package com.ip312.labs

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class MainPagerAdapter(
    activity: FragmentActivity
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 8

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> Game()
            1 -> Registration()
            2 -> Players()
            3 -> Shop()
            4 -> Records()
            5 -> Rules()
            6 -> Author()
            7 -> Settings()
            else -> Game()
        }
    }
}
