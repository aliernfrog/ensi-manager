package com.aliernfrog.ensimanager.domain

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aliernfrog.ensimanager.util.NavController
import io.github.aliernfrog.shared.data.MediaOverlayData

class AppState {
    val navController = NavController()
    var showUpdateNotification by mutableStateOf(false)
    var mediaOverlayData by mutableStateOf<MediaOverlayData?>(null)
}