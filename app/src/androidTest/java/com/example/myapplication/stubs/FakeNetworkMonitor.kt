package com.example.myapplication.stubs

import com.example.myapplication.NetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeNetworkMonitor : NetworkMonitor {
    private val _isConnectedFlow = MutableStateFlow(true)
    override val isConnected = _isConnectedFlow.asStateFlow()

    fun setConnected(isConnected: Boolean) {
        _isConnectedFlow.value = isConnected
    }
}
