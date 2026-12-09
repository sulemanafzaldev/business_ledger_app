package com.bkuc.businessledger

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.bkuc.businessledger.di.AppContainer
import com.bkuc.businessledger.utils.AppSettings

class BusinessLedgerApp : Application() {
    val container by lazy(LazyThreadSafetyMode.NONE) { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        AppSettings.applyTheme(this)
        val dark = getSharedPreferences("setting", MODE_PRIVATE).getBoolean("dark", false)
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}
