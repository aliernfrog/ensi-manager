package com.aliernfrog.ensimanager.ui.viewmodel

import android.util.Log
import androidx.compose.foundation.ScrollState
import androidx.compose.material3.TopAppBarState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.aliernfrog.ensimanager.R
import com.aliernfrog.ensimanager.TAG
import com.aliernfrog.ensimanager.data.api.APIDashboard
import com.aliernfrog.ensimanager.data.api.APIDashboardAction
import com.aliernfrog.ensimanager.data.isSuccessful
import com.aliernfrog.ensimanager.data.summary
import com.aliernfrog.ensimanager.domain.APIState
import com.aliernfrog.ensimanager.domain.AppState
import com.aliernfrog.ensimanager.util.extension.showErrorToast
import com.aliernfrog.ensimanager.util.extension.showReportableErrorToast
import com.aliernfrog.toptoast.state.TopToastState
import com.google.gson.Gson
import io.github.aliernfrog.shared.data.MediaOverlayData
import kotlinx.coroutines.CancellationException

class DashboardViewModel(
    val topToastState: TopToastState,
    private val apiState: APIState,
    private val appState: AppState,
    private val gson: Gson
) : ViewModel() {
    val topAppBarState = TopAppBarState(0F, 0F, 0F)
    val scrollState = ScrollState(0)

    val chosenProfile get() = apiState.chosenProfile
    val isFetching get() = chosenProfile?.isFetching == true

    var dashboardData by mutableStateOf<APIDashboard?>(null)
        private set

    var pendingDestructiveAction by mutableStateOf<APIDashboardAction?>(null)

    init {
        apiState.onProfileSwitchListeners.add {
            dashboardData = null
        }
    }

    suspend fun fetchDashboardData() {
        try {
            val response = apiState.chosenProfile?.doRequest({ it.getDashboard })
            if (response == null || !response.isSuccessful) return topToastState.showErrorToast(response.summary)
            dashboardData = gson.fromJson(response.responseBody, APIDashboard::class.java)
        } catch (_: CancellationException) {
            // Ignore
        } catch (e: Exception) {
            Log.e(TAG, "fetchDashboardData: ", e)
            topToastState.showReportableErrorToast(R.string.dashboard_couldntFetch, e)
        }
    }

    fun showAvatarOverlay() {
        appState.mediaOverlayData = MediaOverlayData(
            model = dashboardData?.avatar
        )
    }
}