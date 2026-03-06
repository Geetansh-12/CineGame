package com.example.cinegame

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.cinegame.GameFragment
import com.example.cinegame.ui.HomeFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Enable Edge-to-Edge
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val fragmentContainer = findViewById<View>(R.id.fragment_container)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        // 2. The Magic Fix: Split the Padding
        // Give the top padding (status bar) to the fragment container
        ViewCompat.setOnApplyWindowInsetsListener(fragmentContainer) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // Give the bottom padding (gesture bar) to the Bottom Navigation Bar
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, 0, 0, systemBars.bottom)
            insets
        }

        // 3. Load default fragment on first launch
        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
        }

        // 4. Handle Footer Clicks to swap screens
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_movies -> {
                    replaceFragment(HomeFragment())
                    true // Return true to show the item is selected
                }
                R.id.nav_games -> {
                    replaceFragment(GameFragment())
                    true
                }
                else -> false
            }
        }
    }

    // Helper function to keep the code clean and reusable
    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}