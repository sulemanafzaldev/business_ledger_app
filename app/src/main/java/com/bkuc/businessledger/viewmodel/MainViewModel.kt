package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {

    private val _hasUnreadNotifications = MutableLiveData(true)
    val hasUnreadNotifications: LiveData<Boolean> = _hasUnreadNotifications

    fun onNotificationsOpened() {
        _hasUnreadNotifications.value = false
    }

    fun onFilterClicked() {
        // TODO: expose an event for the current screen to react to
    }
}