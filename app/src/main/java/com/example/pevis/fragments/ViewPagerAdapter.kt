package com.example.pevis.fragments

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import android.util.Log

class ViewPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    // 返回 Fragment 的数量
    override fun getItemCount(): Int {
        return 2
    }

    // 根据位置返回对应的 Fragment
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> {
                HomeFragment()
            }
            1 -> {
                RemindersFragment()
            }
            else -> throw IllegalStateException("Invalid position $position")
        }
    }
}
