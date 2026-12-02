package com.bkuc.businessledger.ui.activity

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.bkuc.businessledger.repo.AuthRepository
import com.bkuc.businessledger.R
import com.bkuc.businessledger.databinding.ActivityMainBinding
import com.bkuc.businessledger.ui.auth.AuthActivity
import com.bkuc.businessledger.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupNavigation()
        setupTopBar()
        lifecycleScope.launch {
            if (!AuthRepository().isLoggedIn()) goToAuth()
        }
        observeViewModel()
    }

    /*   private fun setupNavigation() {
           val navHost = supportFragmentManager
               .findFragmentById(R.id.navHostFragment) as NavHostFragment
           binding.bottomNav.setupWithNavController(navHost.navController)
       }
   */
    private fun setupNavigation() {
        val navHost = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHost.navController
        binding.bottomNav.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, dest, _ ->
            if (dest.id == R.id.categoriesFragment ||
                dest.id == R.id.reportsFragment ||
                dest.id == R.id.settingsFragment) {
                binding.bottomNav.menu.findItem(R.id.moreFragment).isChecked = true
            }
        }
    }

    private fun setupTopBar() {
        updateThemeIcon()
        binding.btnTheme.setOnClickListener { toggleTheme() }
        binding.btnLanguage.setOnClickListener { showLanguageMenu(it) }
        binding.btnNotification.setOnClickListener { viewModel.onNotificationsOpened() }
        //  binding.btnFilter.setOnClickListener { viewModel.onFilterClicked() }
        binding.btnFilter.setOnClickListener { view ->
            val menu = PopupMenu(this, view)
            menu.menu.add(AuthRepository().currentEmail() ?: "Account").isEnabled = false
            menu.menu.add("Log out")
            menu.setOnMenuItemClickListener { item ->
                if (item.title == "Log out") {
                    lifecycleScope.launch { AuthRepository().logout(); goToAuth() }
                }
                true
            }
            menu.show()
        }
    }

    private fun goToAuth() {
        startActivity(
            Intent(this, AuthActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    private fun isDark() =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES

    private fun updateThemeIcon() {
        binding.btnTheme.setImageResource(if (isDark()) R.drawable.ic_sun else R.drawable.ic_moon)
    }

    private fun toggleTheme() {
        val dark = !isDark()
        getSharedPreferences("settings", MODE_PRIVATE).edit().putBoolean("dark", dark).apply()
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    private fun showLanguageMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add("English")
        menu.menu.add("اردو")
        menu.setOnMenuItemClickListener { item ->
            val tag = if (item.title == "English") "en" else "ur"
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
            true
        }
        menu.show()
    }

    private fun observeViewModel() {
        viewModel.hasUnreadNotifications.observe(this) { hasUnread ->
            binding.notificationBadge.isVisible = hasUnread
        }
    }
}