package com.bkuc.businessledger.ui.activity

import android.content.res.Configuration
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import com.bkuc.businessledger.databinding.ItemDrawerRowBinding
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.bkuc.businessledger.R
import com.bkuc.businessledger.databinding.ActivityMainBinding
import com.bkuc.businessledger.utils.AppSettings

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    private val drawerRows = mutableMapOf<Int, ItemDrawerRowBinding>()
    private val bottomDestinations = setOf(
        R.id.homeFragment, R.id.productsFragment, R.id.purchasesFragment, R.id.salesFragment
    )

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
        // Drawer ke upar aur neeche system bars ki jagah
        ViewCompat.setOnApplyWindowInsetsListener(binding.drawerPanel) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        setupNavigation()
        setupDrawer()
        setupTopBar()
    }

    private fun setupNavigation() {
        val navHost = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        navController = navHost.navController
        binding.bottomNav.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, dest, _ ->
            val isPrivacyPolicy = dest.id == R.id.privacyPolicyFragment
            binding.bottomNav.isVisible = !isPrivacyPolicy
            binding.btnSettings.isVisible = !isPrivacyPolicy
            binding.btnMenu.setImageResource(
                if (isPrivacyPolicy) R.drawable.ic_arrow_back else R.drawable.ic_menu
            )
            binding.btnMenu.contentDescription =
                if (isPrivacyPolicy) "Back" else "Open navigation drawer"
            binding.tvTitle.text =
                if (isPrivacyPolicy) "Privacy policy" else getString(R.string.app_name)
            binding.drawerLayout.setDrawerLockMode(
                if (isPrivacyPolicy) DrawerLayout.LOCK_MODE_LOCKED_CLOSED
                else DrawerLayout.LOCK_MODE_UNLOCKED
            )
            if (dest.id == R.id.categoriesFragment ||
                dest.id == R.id.expensesFragment ||
                dest.id == R.id.reportsFragment ||
                dest.id == R.id.settingsFragment ||
                isPrivacyPolicy
            ) {
                binding.bottomNav.menu.findItem(R.id.moreFragment).isChecked = true
            }
            updateDrawerSelection(dest.id)
        }
    }

    // ---------- Side drawer ----------

    private fun setupDrawer() {
        binding.btnMenu.setOnClickListener {
            if (navController.currentDestination?.id == R.id.privacyPolicyFragment) {
                navController.navigateUp()
            } else {
                openDrawer()
            }
        }
        binding.btnDrawerClose.setOnClickListener { closeDrawer() }

        addDrawerRow(binding.llWorkspace, "Home", R.drawable.ic_home, R.id.homeFragment)
        addDrawerRow(binding.llWorkspace, "Products", R.drawable.ic_products, R.id.productsFragment)
        addDrawerRow(binding.llWorkspace, "Purchases", R.drawable.ic_purchases, R.id.purchasesFragment)
        addDrawerRow(binding.llWorkspace, "Sales", R.drawable.ic_sales, R.id.salesFragment)
        addDrawerRow(binding.llWorkspace, "Reports", R.drawable.ic_reports, R.id.reportsFragment)

        addDrawerRow(binding.llManage, "Expenses", R.drawable.ic_wallet, R.id.expensesFragment)
        addDrawerRow(binding.llManage, "Categories", R.drawable.ic_tag, R.id.categoriesFragment)
        addDrawerRow(binding.llManage, "Settings", R.drawable.ic_filter, R.id.settingsFragment)

        // Business ka naam har baar drawer khulte waqt taaza karein
        binding.drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerStateChanged(newState: Int) = refreshDrawerHeader()
        })
        refreshDrawerHeader()
        updateDrawerSelection(navController.currentDestination?.id)

        // Back dabane par pehle drawer band ho
        onBackPressedDispatcher.addCallback(this) {
            if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                closeDrawer()
            } else {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
                isEnabled = true
            }
        }
    }

    private fun addDrawerRow(
        parent: ViewGroup, title: String, @DrawableRes icon: Int,
        destId: Int?, onClick: (() -> Unit)? = null
    ) {
        val row = ItemDrawerRowBinding.inflate(layoutInflater, parent, false)
        row.tvTitle.text = title
        row.ivIcon.setImageResource(icon)
        row.root.setOnClickListener {
            if (destId != null) {
                goTo(destId)
            } else {
                closeDrawer()
                onClick?.invoke()
            }
        }
        if (destId != null) drawerRows[destId] = row
        parent.addView(row.root)
    }

    private fun goTo(destId: Int) {
        closeDrawer()
        if (navController.currentDestination?.id == destId) return
        if (destId in bottomDestinations) {
            binding.bottomNav.selectedItemId = destId      // bottom bar ke saath sync rehta hai
        } else {
            navController.navigate(destId)
        }
    }

    private fun updateDrawerSelection(destId: Int?) {
        drawerRows.forEach { (id, row) -> row.root.isSelected = (id == destId) }
    }

    private fun refreshDrawerHeader() {
        binding.tvDrawerBusiness.text = AppSettings.businessName(this)
    }

    private fun openDrawer() {
        refreshDrawerHeader()
        binding.drawerLayout.openDrawer(GravityCompat.START)
    }

    private fun closeDrawer() {
        binding.drawerLayout.closeDrawer(GravityCompat.START)
    }

    // ---------- Top bar ----------

    private fun setupTopBar() {
        updateThemeIcon()
        binding.btnTheme.setOnClickListener { toggleTheme() }
        binding.btnSettings.setOnClickListener { goTo(R.id.settingsFragment) }
    }

    private fun isDark() =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES

    private fun updateThemeIcon() {
        binding.btnTheme.setImageResource(if (isDark()) R.drawable.ic_sun else R.drawable.ic_moon)
    }

    private fun toggleTheme() {
        val dark = !AppSettings.isDark(this)
        AppSettings.setDark(this, dark)
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

}
