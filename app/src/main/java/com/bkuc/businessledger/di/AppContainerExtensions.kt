package com.bkuc.businessledger.di

import android.content.Context
import androidx.fragment.app.Fragment
import com.bkuc.businessledger.BusinessLedgerApp

val Context.appContainer: AppContainer
    get() = (applicationContext as BusinessLedgerApp).container

val Fragment.appContainer: AppContainer
    get() = requireContext().appContainer
