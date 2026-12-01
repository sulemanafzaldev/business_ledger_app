package com.bkuc.businessledger.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bkuc.businessledger.R
import com.bkuc.businessledger.databinding.ActivitySplashBinding
import com.bkuc.businessledger.repo.AuthRepository
import com.bkuc.businessledger.ui.activity.MainActivity
import com.bkuc.businessledger.ui.auth.AuthActivity
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.jvm.java

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private var opened = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setupFeatures()
        playAnimations()

        // Splash ke dauran hi check kar lo ke login hai ya nahi
        val loggedIn = lifecycleScope.async {
            runCatching { AuthRepository().isLoggedIn() }.getOrDefault(false)
        }

        binding.btnOpen.setOnClickListener { proceed(loggedIn) }
        lifecycleScope.launch {
            delay(22200)
            proceed(loggedIn)
        }
    }

    private fun setupFeatures() {
        binding.fProducts.ivIcon.setImageResource(R.drawable.ic_products)
        binding.fProducts.tvLabel.text = "Products"
        binding.fSales.ivIcon.setImageResource(R.drawable.ic_sales)
        binding.fSales.tvLabel.text = "Sales"
        binding.fProfit.ivIcon.setImageResource(R.drawable.ic_dollar)
        binding.fProfit.tvLabel.text = "Gross profit"
    }

    private fun playAnimations() {
        with(binding) {
            logoGroup.alpha = 0f
            logoGroup.scaleX = 0.8f
            logoGroup.scaleY = 0.8f
            logoGroup.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(600).start()

            listOf<View>(tvCompany, featureRow, btnOpen, tvFooter).forEachIndexed { i, v ->
                v.alpha = 0f
                v.translationY = 24f
                v.animate().alpha(1f).translationY(0f)
                    .setStartDelay(250L + i * 120L).setDuration(500).start()
            }

            progressFill.pivotX = 0f
            progressFill.scaleX = 0f
            progressFill.animate().scaleX(1f).setDuration(2000).start()
        }
    }

    private fun proceed(loggedIn: Deferred<Boolean>) {
        if (opened) return
        opened = true
        lifecycleScope.launch {
            val target = if (loggedIn.await()) MainActivity::class.java else AuthActivity::class.java
            startActivity(Intent(this@SplashActivity, target))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }
}