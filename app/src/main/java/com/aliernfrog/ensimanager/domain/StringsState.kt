package com.aliernfrog.ensimanager.domain

import android.content.Context
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.unit.Density
import io.github.aliernfrog.shared.ui.component.createSheetStateWithDensity

class StringsState(
    context: Context
) {
    @OptIn(ExperimentalMaterial3Api::class)
    val addStringSheetState = createSheetStateWithDensity(skipPartiallyExpanded = true, Density(context))
}