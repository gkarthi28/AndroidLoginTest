package com.example.myapplication

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.spyk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.shadows.ShadowConnectivityManager
import org.robolectric.shadows.ShadowNetworkCapabilities

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class NetWorkMonitorTest {

    private lateinit var networkMonitor: NetworkMonitor
    private lateinit var context: Context
    private lateinit var connectivityManager: ConnectivityManager
    private lateinit var shadowConnectivityManager: ShadowConnectivityManager

    private fun internetCaps(): NetworkCapabilities {
        val caps = ShadowNetworkCapabilities.newInstance()
        Shadows.shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        return caps
    }

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        shadowConnectivityManager = Shadows.shadowOf(connectivityManager)
        shadowConnectivityManager.setNetworkCapabilities(
            connectivityManager.activeNetwork,
            internetCaps()
        )
        networkMonitor = NetworkMonitorImpl(context)
    }

    @Test
    fun `initial state is connected when network is available`() = runTest {
        networkMonitor.isConnected.test {
            assertTrue("Initial state should be connected", awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `initial state is disconnected when network is not available`() = runTest {
        shadowConnectivityManager.setActiveNetworkInfo(null) // Disconnect
        val monitor = NetworkMonitorImpl(context)

        monitor.isConnected.test {
            assertFalse("Initial state should be disconnected", awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
        @Test
        fun `isConnected emits false when network is lost`() = runTest {
            val cmSpy = spyk(connectivityManager)

            val cbSlot = slot<ConnectivityManager.NetworkCallback>()
            every { cmSpy.registerNetworkCallback(any<NetworkRequest>(), capture(cbSlot)) } just Runs
            every { cmSpy.unregisterNetworkCallback(any<ConnectivityManager.NetworkCallback>()) } just Runs
            every { cmSpy.activeNetwork } returns mockk<Network>(relaxed = true)
            every { cmSpy.getNetworkCapabilities(any()) } returns mockk {
                every { hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) } returns true
            }

            val monitor = NetworkMonitorImpl(context, cmSpy)

            monitor.isConnected.test {
                assertTrue("Should start as connected", awaitItem())

                // Simulate callback from system
                cbSlot.captured.onLost(mockk(relaxed = true))

                assertFalse("Should emit false when network is lost", awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

        @Test
        fun `isConnected emits true when network becomes available`() = runTest {
            val cmSpy = spyk(connectivityManager)

            val cbSlot = slot<ConnectivityManager.NetworkCallback>()
            every { cmSpy.registerNetworkCallback(any<NetworkRequest>(), capture(cbSlot)) } just Runs
            every { cmSpy.unregisterNetworkCallback(any<ConnectivityManager.NetworkCallback>()) } just Runs
            every { cmSpy.activeNetwork } returns null

            val monitor = NetworkMonitorImpl(context, cmSpy)

            monitor.isConnected.test {
                assertFalse("Should start as disconnected", awaitItem())
                cbSlot.captured.onAvailable(mockk(relaxed = true))
                assertTrue("Should emit true when network becomes available", awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }
    }


