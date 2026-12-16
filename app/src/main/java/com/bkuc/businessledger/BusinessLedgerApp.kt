package com.bkuc.businessledger

import android.app.Application
import com.bkuc.businessledger.di.AppContainer
import com.bkuc.businessledger.utils.AppSettings

class BusinessLedgerApp : Application() {
    val container by lazy(LazyThreadSafetyMode.NONE) { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        AppSettings.applyEnglishOnly()
        AppSettings.applyTheme(this)
    }
}
