package com.example.mywaktusolat.ui.main

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.mywaktusolat.R
import com.example.mywaktusolat.databinding.ActivityMainBinding
import com.example.mywaktusolat.ui.about.AboutFragment
import com.example.mywaktusolat.ui.settings.SettingsFragment

/**
 * MainActivity serves as the single Activity host for Bottom Navigation.
 * Manages HomeFragment, SettingsFragment, and AboutFragment.
 */
class MainActivity : AppCompatActivity() {

    // ViewBinding instance for activity_main.xml
    private lateinit var binding: ActivityMainBinding

    // Fragment instances
    private val homeFragment = HomeFragment()
    private val settingsFragment = SettingsFragment()
    private val aboutFragment = AboutFragment()
    private var activeFragment: Fragment = homeFragment

    // Runtime permission launcher for POST_NOTIFICATIONS (Android 13+ / API 33+)
    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) {
                Toast.makeText(this, R.string.permission_required, Toast.LENGTH_SHORT).show()
            }
        }

    /**
     * Entry point for Activity initialization.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFragments(savedInstanceState)
        setupBottomNavigation()
        checkNotificationPermission()
    }

    /**
     * Instantiates Fragment instances and adds them to FragmentManager, hiding inactive fragments.
     */
    private fun setupFragments(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, aboutFragment, "ABOUT").hide(aboutFragment)
                .add(R.id.fragmentContainer, settingsFragment, "SETTINGS").hide(settingsFragment)
                .add(R.id.fragmentContainer, homeFragment, "HOME")
                .commit()
        }
    }

    /**
     * Sets up BottomNavigationView item selection listener.
     */
    private fun setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    switchFragment(homeFragment)
                    true
                }
                R.id.nav_settings -> {
                    switchFragment(settingsFragment)
                    true
                }
                R.id.nav_about -> {
                    switchFragment(aboutFragment)
                    true
                }
                else -> false
            }
        }
    }

    /**
     * Helper method to switch selected tab programmatically (e.g., from HomeFragment Change Zone button).
     */
    fun navigateToTab(itemId: Int) {
        binding.bottomNav.selectedItemId = itemId
    }

    /**
     * Switches the active visible fragment without recreating views.
     */
    private fun switchFragment(target: Fragment) {
        if (activeFragment != target) {
            supportFragmentManager.beginTransaction()
                .hide(activeFragment)
                .show(target)
                .commit()
            activeFragment = target
        }
    }

    /**
     * Requests POST_NOTIFICATIONS runtime permission on Android 13+ (API 33+).
     */
    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
