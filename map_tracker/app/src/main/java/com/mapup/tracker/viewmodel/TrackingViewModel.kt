package com.mapup.tracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import com.mapup.tracker.data.local.AppDatabase

class TrackingViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.get(application).trackingDao()

    val sessions = dao.getSessions().asLiveData()
}
