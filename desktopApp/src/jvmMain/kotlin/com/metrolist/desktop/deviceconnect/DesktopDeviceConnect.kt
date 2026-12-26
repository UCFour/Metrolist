package com.metrolist.desktop.deviceconnect

import com.metrolist.desktop.state.playback.ListenTogetherState
import com.metrolist.shared.deviceconnect.DeviceConnectDeviceType
import com.metrolist.shared.deviceconnect.DeviceConnectManager

object DesktopDeviceConnect {
    private val managerDelegate =
        lazy {
            DeviceConnectManager(localDeviceType = DeviceConnectDeviceType.DESKTOP).also {
                it.remote.transferBlocked = { ListenTogetherState.listenTogetherManager.hasActiveOrPendingRoom }
            }
        }

    val manager: DeviceConnectManager by managerDelegate

    suspend fun releaseIfInitialized() {
        if (managerDelegate.isInitialized()) managerDelegate.value.release()
    }
}
